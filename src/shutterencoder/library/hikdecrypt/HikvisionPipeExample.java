// SPDX-License-Identifier: Apache-2.0

package shutterencoder.library.hikdecrypt;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import shutterencoder.library.hikdecrypt.core.HikFile;
import shutterencoder.library.hikdecrypt.core.Report;

/**
 * Feeds another program from a pipe: the clean stream goes straight into the standard input of
 * ffmpeg or ffprobe, and nothing decrypted is written to disk.
 *
 *   java HikvisionPipeExample <export.mp4> <stream key, or - for none> <program> [its arguments]
 *
 *   java HikvisionPipeExample export.mp4 KEY ffprobe -hide_banner -f mpeg -i pipe:0
 *   java HikvisionPipeExample export.mp4 KEY ffmpeg -hide_banner -f mpeg -i pipe:0 -c copy clean.mkv
 *
 * What was measured on this route is in README.md, "Feeding ffmpeg from a pipe".
 * The key is taken from the command line here only to keep the example short. A real program
 * should not do that, because other programs on the PC can read command lines.
 */
public final class HikvisionPipeExample {

    private HikvisionPipeExample() {
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length < 3) {
            System.err.println("Usage: HikvisionPipeExample <export.mp4> <stream key or -> <program> [arguments]");
            System.exit(2);
        }
        String key = args[1].equals("-") ? null : args[1];  // null: the file is not encrypted
        System.exit(feed(Paths.get(args[0]), key, Arrays.asList(args).subList(2, args.length)));
    }

    /**
     * Runs the command and writes the clean stream into its standard input.
     *
     * @return the exit code of the command, or 1 when the export cannot be read or the key is wrong
     */
    static int feed(Path export, String key, List<String> command) throws IOException, InterruptedException {
        try (HikFile file = new HikFile(export, key)) {
            // 1. Read the whole export once: key check, frame order, joins, audio timing.
            //    Nothing is written yet, so a wrong key never starts the other program.
            Report report = file.scan((phase, fraction) -> true);
            if (!report.ok()) {
                System.err.println(report.error);
                return 1;
            }

            // 2. Start the reader. Its output goes where ours goes; only its input is ours.
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectOutput(ProcessBuilder.Redirect.INHERIT);
            builder.redirectError(ProcessBuilder.Redirect.INHERIT);
            final Process reader = builder.start();

            // 3. Write until the stream ends or the reader stops reading. To cancel, return false
            //    from the callback: the engine stops, the pipe is closed, and ffmpeg finishes its
            //    output file properly with what it has.
            HikFile.Progress whileItReads = (phase, fraction) -> reader.isAlive();
            try (OutputStream pipe = new BufferedOutputStream(reader.getOutputStream(), 1 << 16)) {
                file.write(pipe, whileItReads, false);      // false: without the private analytics packets
            } catch (IOException e) {
                // A reader that needs only the start of the stream (ffprobe) ends early and the
                // pipe breaks under the writer. That is its normal end, not an error.
                if (!reader.waitFor(5, TimeUnit.SECONDS)) {
                    reader.destroy();
                    throw e;                                // it is still running: a real write error
                }
            }
            return reader.waitFor();
        }
    }
}
