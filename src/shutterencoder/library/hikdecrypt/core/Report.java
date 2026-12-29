// SPDX-License-Identifier: Apache-2.0

package shutterencoder.library.hikdecrypt.core;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** What was found in one file and what was done to it. Plain data plus a text summary. */
public final class Report {

    /** A stretch of footage that is not in the source file. */
    public static final class Gap {
        public final double atSeconds;      // position in the output where the gap sits
        public final double seconds;        // how much time is missing
        public final long frames;           // frames missing, or -1 if unknown

        public Gap(double atSeconds, double seconds, long frames) {
            this.atSeconds = atSeconds;
            this.seconds = seconds;
            this.frames = frames;
        }
    }

    /** What is known about the stream key for this file. */
    public enum Key {
        NOT_NEEDED,     // the file is not encrypted
        NOT_GIVEN,      // encrypted, and no key was given
        FITS,
        WRONG,
        UNVERIFIED      // encrypted, a key was given, but the file has nothing to check it against
    }

    public String fileName = "";
    public long fileSize;
    public boolean quick;                   // from a quick look at the start of the file: no gap or damage facts
    public boolean encrypted;
    public Key key = Key.NOT_NEEDED;
    public String videoCodec = "unknown";
    public String audioCodec = "none";
    public int width;                       // picture size as stated in the file; 0 if unknown
    public int height;
    public double fps;                      // measured from the frame timestamps; 0 if unknown
    public long videoBitrate;               // bits per second, measured; 0 if unknown
    public long audioBitrate;
    public int audioSampleRate;             // 0 if unknown
    public int audioChannels;               // 0 if unknown
    public boolean metadata;                // Hikvision private data (analytics, text overlay) is present
    public LocalDateTime start;             // clock of the recording device at the first frame, if present
    public double durationSeconds;
    public long framesInFile;
    public long framesWritten;
    public long brokenFrames;               // cut short in the file
    public long corruptFrames;              // overwritten with other data
    public long duplicateFrames;
    public int audioLabelsFixed;
    public long audioPacketsRetimed;
    public int audioReanchors;
    public boolean audioOnVideoClock;       // the camera's audio timestamps share the video clock
    public double audioMissingSeconds;      // sound missing where the picture is complete (known after writing)
    public int segments = 1;                // recording segments joined in this export
    public boolean endsMidFrame;            // the file stops inside its last frame (a normal end, not damage)
    public boolean frameNumbersShifted;     // counters that read as start codes were moved (see HikFile)
    public boolean keptFileOrder;
    public final List<Gap> gaps = new ArrayList<>();
    public final List<String> warnings = new ArrayList<>();
    public String error;                    // null when the file was processed

    // HikFile leaves the next five alone. They are for the program around it, which knows how many
    // keys it tried, where it wrote the result and whether the user stopped it.
    public int keyCount;                    // how many keys were tried on this file; 0 or 1 when only one was given
    public int keyNumber;                   // which of them fits, counted from 1; 0 if none
    public boolean metadataKept;            // the private data was written to the output
    public boolean cancelled;               // the user stopped it; error is set too
    public String output;                   // path of the file written, if any

    public boolean ok() {
        return error == null;
    }

    public double missingSeconds() {
        double s = 0;
        for (Gap g : gaps) {
            s += g.seconds;
        }
        return s;
    }

    /** True when the source file itself is incomplete or damaged. */
    public boolean sourceDamaged() {
        return !gaps.isEmpty() || cutInside() > 0 || corruptFrames > 0 || duplicateFrames > 0;
    }

    /** Frames cut short inside the file. A file that merely stops in its last frame has none. */
    private long cutInside() {
        return brokenFrames - (endsMidFrame && brokenFrames > 0 ? 1 : 0);
    }

    /**
     * A length the way a player shows it: "2:32", or "1:02:32" when there are hours. Rounded to
     * whole seconds, because a clock with tenths ("2:32.0") is easily misread.
     */
    public static String clock(double seconds) {
        long t = Math.round(seconds);
        long h = t / 3600;
        long m = (t / 60) % 60;
        long s = t % 60;
        return h > 0 ? String.format(Locale.ROOT, "%d:%02d:%02d", h, m, s)
                : String.format(Locale.ROOT, "%d:%02d", m, s);
    }

    private static String number(double v) {
        String s = String.format(Locale.ROOT, "%.2f", v);
        return s.contains(".") ? s.replaceAll("0+$", "").replaceAll("\\.$", "") : s;
    }

    private static String rate(long bitsPerSecond) {
        return bitsPerSecond >= 1_000_000 ? number(Math.round(bitsPerSecond / 10_000.0) / 100.0) + " Mbit/s"
                : Math.round(bitsPerSecond / 1000.0) + " kbit/s";
    }

    /** "H.265, 2688x1520, 30 fps, about 5.84 Mbit/s": what is known about the picture. */
    public String videoText() {
        StringBuilder sb = new StringBuilder(videoCodec);
        if (width > 0 && height > 0) {
            sb.append(", ").append(width).append('x').append(height);
        }
        if (fps > 0) {
            // camera clocks jitter: a measured 25.06 is a 25 fps camera
            boolean whole = Math.rint(fps) >= 1 && Math.abs(fps - Math.rint(fps)) / Math.rint(fps) < 0.005;
            sb.append(", ").append(number(whole ? Math.rint(fps) : fps)).append(" fps");
        }
        if (videoBitrate > 0) {
            sb.append(", about ").append(rate(videoBitrate));
        }
        return sb.toString();
    }

    /** "AAC, 48 kHz mono, about 64 kbit/s": what is known about the sound. */
    public String audioText() {
        if ("none".equals(audioCodec)) {
            return "none";
        }
        StringBuilder sb = new StringBuilder(audioCodec);
        if (audioSampleRate > 0) {
            sb.append(", ").append(number(audioSampleRate / 1000.0)).append(" kHz");
            if (audioChannels > 0) {
                sb.append(audioChannels == 1 ? " mono" : audioChannels == 2 ? " stereo" : " " + audioChannels + " channels");
            }
        }
        if (audioBitrate > 0) {
            sb.append(", about ").append(rate(audioBitrate));
        }
        return sb.toString();
    }

    public String keyText() {
        switch (key) {
            case NOT_NEEDED: return "no";
            case NOT_GIVEN: return "yes";
            case FITS: return keyCount > 1 ? "yes, key " + keyNumber + " of " + keyCount + " fits" : "yes, the key fits";
            case WRONG: return keyCount > 1 ? "yes, NONE OF THE " + keyCount + " KEYS FITS" : "yes, WRONG KEY";
            default: return "yes, the key could not be checked on this file";
        }
    }

    /** The facts of the original file, a few lines, for a details view. */
    public String detailsText() {
        if (error != null) {
            return error + "\n";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Video: ").append(videoText()).append('\n');
        sb.append("Audio: ").append(audioText()).append('\n');
        sb.append("Encrypted: ").append(keyText()).append('\n');
        if (start != null) {
            sb.append("Recording starts ").append(start.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                    .append(" (device clock)");
        }
        if (durationSeconds > 0) {
            sb.append(start != null ? ", length " : "Length ").append(quick ? "about " : "").append(clock(durationSeconds));
        }
        if (start != null || durationSeconds > 0) {
            sb.append('\n');
        }
        sb.append("Analytics metadata (motion, smart events, text): ")
                .append(metadata ? "present; kept only in the stream format" : "none found").append('\n');
        return sb.toString();
    }

    /** One line of the report. A program can show it with colors; {@link #toText} shows it as plain text. */
    public static final class Line {
        public enum Kind {
            FILE,       // the file name: the heading of one file's report
            SAVED,      // where the result was written
            FAILED,     // why nothing was written
            STOPPED,    // the user stopped it
            FACT,       // a neutral fact about the file
            GOOD,       // good news: the source file is complete
            DAMAGED,    // the source file itself is damaged
            DETAIL,     // a line that belongs to the line above it
            FIXED,      // something the program repaired
            NOTE        // something the user should know
        }

        public final Kind kind;
        public final String label;          // short word for a label column; "" for a DETAIL line
        public final String text;
        public final int indent;            // DETAIL lines: 0 or 1 extra steps

        Line(Kind kind, String label, String text, int indent) {
            this.kind = kind;
            this.label = label;
            this.text = text;
            this.indent = indent;
        }
    }

    private static String plural(long n, String one, String many) {
        return n + " " + (n == 1 ? one : many);
    }

    /** The report of this file as a list of lines, most important first. */
    public List<Line> lines() {
        List<Line> out = new ArrayList<>();
        out.add(new Line(Line.Kind.FILE, "", fileName, 0));
        if (error != null) {
            out.add(cancelled ? new Line(Line.Kind.STOPPED, "Stopped", error, 0)
                    : new Line(Line.Kind.FAILED, "Failed", error, 0));
            for (String w : warnings) {
                out.add(new Line(Line.Kind.NOTE, "Note", w, 0));
            }
            return out;
        }
        if (output != null) {
            out.add(new Line(Line.Kind.SAVED, "Saved", output, 0));
        }
        out.add(new Line(Line.Kind.FACT, "Video", videoText(), 0));
        out.add(new Line(Line.Kind.FACT, "Audio", audioText(), 0));
        StringBuilder src = new StringBuilder(!encrypted ? "not encrypted"
                : keyCount > 1 && keyNumber > 0 ? "encrypted (key " + keyNumber + " of " + keyCount + ")" : "encrypted");
        if (start != null) {
            src.append(", recording starts ").append(start.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                    .append(" (device clock)");
        }
        src.append(", length ").append(clock(durationSeconds)).append(", ").append(framesWritten).append(" frames");
        out.add(new Line(Line.Kind.FACT, "Source", src.toString(), 0));
        if (!sourceDamaged()) {
            out.add(new Line(Line.Kind.GOOD, "Check", "complete, no gaps, no damaged frames", 0));
        } else {
            out.add(new Line(Line.Kind.DAMAGED, "Check",
                    "SOURCE FILE IS DAMAGED (this is in the export, not caused by decryption)", 0));
            if (!gaps.isEmpty()) {
                out.add(new Line(Line.Kind.DETAIL, "",
                        String.format(Locale.ROOT, "%.1f s of footage missing in total", missingSeconds()), 0));
                int shown = 0;
                int small = 0;
                int hidden = 0;
                for (Gap g : gaps) {
                    if (g.seconds < 0.5) {
                        small++;                     // a few frames: summarized below
                        continue;
                    }
                    if (shown == 20) {
                        hidden++;
                        continue;
                    }
                    shown++;
                    // The start time has milliseconds but is printed in whole seconds, and so is the
                    // device clock of the gap. The place is counted between those two printed
                    // times, so that start time plus place is exactly the device clock beside it.
                    // It is then less than a second away from the true place in the file.
                    double place = g.atSeconds;
                    String deviceClock = "";
                    if (start != null) {
                        LocalDateTime when = start.plusNanos((long) (g.atSeconds * 1e9));
                        place = Duration.between(start.truncatedTo(ChronoUnit.SECONDS),
                                when.truncatedTo(ChronoUnit.SECONDS)).getSeconds();
                        deviceClock = " (device clock " + when.format(DateTimeFormatter.ofPattern("HH:mm:ss")) + ")";
                    }
                    String at = String.format(Locale.ROOT, "%.1f s missing at %s", g.seconds, clock(place))
                            + deviceClock;
                    out.add(new Line(Line.Kind.DETAIL, "", at, 1));
                }
                if (hidden > 0) {
                    out.add(new Line(Line.Kind.DETAIL, "", "... and " + hidden + " more gaps of half a second or longer", 1));
                }
                if (small > 0) {
                    out.add(new Line(Line.Kind.DETAIL, "", plural(small, "short dropout", "short dropouts")
                            + " of a few frames", 1));
                }
            }
            if (duplicateFrames > 0) {
                out.add(new Line(Line.Kind.DETAIL, "", plural(duplicateFrames, "duplicated frame", "duplicated frames")
                        + " removed", 0));
            }
            if (cutInside() > 0) {
                out.add(new Line(Line.Kind.DETAIL, "", plural(cutInside(), "cut-off frame", "cut-off frames")
                        + " removed", 0));
            }
            if (corruptFrames > 0) {
                out.add(new Line(Line.Kind.DETAIL, "", plural(corruptFrames, "overwritten frame", "overwritten frames")
                        + " removed", 0));
            }
        }
        if (endsMidFrame) {
            out.add(new Line(Line.Kind.FACT, "End", "the file stops in the middle of its last frame (a recording was"
                    + " stopped or a download ended there); that frame was left out", 0));
        }
        if (segments > 1) {
            out.add(new Line(Line.Kind.FACT, "Segments", "the export holds " + segments
                    + " recording segments; they were joined into one", 0));
        }
        if (audioLabelsFixed > 0) {
            out.add(new Line(Line.Kind.FIXED, "Fixed", "wrong audio type label in the file", 0));
        }
        if (frameNumbersShifted && output != null) {
            out.add(new Line(Line.Kind.FIXED, "Fixed", "frame numbers that ffmpeg takes for start codes"
                    + " (all frames renumbered, no frame changed)", 0));
        }
        if (audioPacketsRetimed > 0) {
            out.add(new Line(Line.Kind.FIXED, "Fixed", audioOnVideoClock
                    ? "uneven audio timing (it now follows the camera's audio clock smoothly)"
                    : "audio timing rebuilt on the video clock", 0));
        }
        if (audioMissingSeconds >= 0.05) {
            out.add(new Line(Line.Kind.NOTE, "Sound", String.format(Locale.ROOT,
                    "about %.1f s is missing in the file, in small pieces. The timing keeps it with the picture.",
                    audioMissingSeconds), 0));
        }
        if (metadata && output != null) {
            out.add(new Line(Line.Kind.FACT, "Metadata", metadataKept ? "analytics kept"
                    : "analytics left out (only the stream format keeps them)", 0));
        }
        for (String w : warnings) {
            out.add(new Line(Line.Kind.NOTE, "Note", w, 0));
        }
        return out;
    }

    /** The report of this file as plain text, one fact per line. */
    public String toText() {
        StringBuilder sb = new StringBuilder();
        for (Line l : lines()) {
            switch (l.kind) {
                case FILE:
                    sb.append(l.text);
                    break;
                case DETAIL:
                    sb.append(l.indent == 0 ? "      " : "        ").append(l.text);
                    break;
                case FAILED:
                    sb.append("  FAILED: ").append(l.text);
                    break;
                default:
                    sb.append("  ").append(l.label).append(": ").append(l.text);
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    /**
     * The facts of the original file as label and value pairs, for a compact details view:
     * {"Video", "..."}, {"Audio", "..."}, {"Encrypted", "..."}, {"Recorded", "..."}, {"Analytics", "..."}.
     */
    public List<String[]> detailPairs() {
        List<String[]> out = new ArrayList<>();
        if (error != null) {
            out.add(new String[] {"Problem", error});
            return out;
        }
        out.add(new String[] {"Video", videoText()});
        out.add(new String[] {"Audio", audioText()});
        out.add(new String[] {"Encrypted", keyText()});
        StringBuilder when = new StringBuilder();
        if (start != null) {
            when.append("starts ").append(start.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                    .append(" (device clock)");
        }
        if (durationSeconds > 0) {
            when.append(when.length() > 0 ? ", " : "").append(quick ? "about " : "").append(clock(durationSeconds))
                    .append(" long");
        }
        if (when.length() > 0) {
            out.add(new String[] {"Recorded", when.toString()});
        }
        out.add(new String[] {"Analytics", metadata ? "present" : "none found"});
        return out;
    }
}
