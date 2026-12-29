// SPDX-License-Identifier: Apache-2.0

package shutterencoder.library.hikdecrypt;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import shutterencoder.library.hikdecrypt.core.HikFile;
import shutterencoder.library.hikdecrypt.core.Report;

/**
 * The whole use of the engine in one small program: it turns a Hikvision export, encrypted or
 * not, into a clean MPEG program stream in a file, which ffmpeg reads like any other input.
 *
 *   java HikvisionExample <export.mp4> <clean.mpg> [stream key]
 *
 * In a host program this is the body of a "decrypt first" step. The key would come from a
 * dialog, and the progress callback would move the host's progress bar and watch its Cancel.
 * The key is taken from the command line here only to keep the example short. A real program
 * should not do that, because other programs on the PC can read command lines.
 */
public final class HikvisionExample {

    private HikvisionExample() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 2) {
            System.err.println("Usage: HikvisionExample <export.mp4> <clean.mpg> [stream key]");
            System.exit(2);
        }
        Path in = Paths.get(args[0]);
        Path out = Paths.get(args[1]);
        String key = args.length > 2 ? args[2] : null;      // null: the file is not encrypted

        // 1. A quick look (reads a few megabytes): is it a Hikvision file, is it encrypted, does the key fit?
        try (HikFile probe = new HikFile(in, key)) {
            Report facts = probe.look();
            if (!facts.ok()) {
                System.err.println(facts.error);            // for example: not a Hikvision video stream
                System.exit(1);
            }
            System.out.println("Video: " + facts.videoText());
            System.out.println("Audio: " + facts.audioText());
            System.out.println("Encrypted: " + facts.keyText());
            if (facts.key == Report.Key.NOT_GIVEN || facts.key == Report.Key.WRONG) {
                System.exit(1);                             // ask the user for the (right) key
            }
        }

        // 2. Check the whole file, then write the clean stream. Nothing is re-encoded.
        HikFile.Progress progress = (phase, fraction) -> {
            System.out.printf("\r%s %3d%%", phase, Math.round(fraction * 100));
            return true;                                    // return false to cancel
        };
        try (HikFile file = new HikFile(in, key)) {
            Report report = file.scan(progress);
            if (!report.ok()) {
                System.err.println("\n" + report.error);
                System.exit(1);
            }
            try (OutputStream stream = new BufferedOutputStream(Files.newOutputStream(out), 1 << 20)) {
                // false: leave out Hikvision's private analytics packets, which ffmpeg cannot use
                file.write(stream, progress, false);
            }
            System.out.println("\n" + report.toText());
        }
        // 3. From here on the result is an ordinary input:  ffmpeg -f mpeg -i clean.mpg ...
    }
}
