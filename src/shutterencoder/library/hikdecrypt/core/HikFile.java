// SPDX-License-Identifier: Apache-2.0

package shutterencoder.library.hikdecrypt.core;

import java.io.Closeable;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/**
 * Reads a Hikvision export (an MPEG program stream behind an "IMKH" header, usually named
 * .mp4), removes the stream encryption and repairs what stops standard tools from reading it.
 *
 * Use: {@link #scan} reads the whole file and checks the key without writing anything. Then
 * {@link #write} sends the clean stream to any OutputStream: a file, or the standard input of
 * ffmpeg. {@link #look} is a quick scan of the first seconds. One object does one scan or one
 * look.
 *
 * What this class takes for granted about the format. All of it was measured on real exports
 * (H.264 and H.265 video with G.711, MP2 and AAC audio); FORMAT.md has the measurements.
 * - One pack (00 00 01 BA ...) holds one video frame and the audio that goes with it. The last
 *   four stuffing bytes of the pack header are a frame counter.
 * - A NAL unit starts at the beginning of a PES packet and may run on over the next ones.
 * - An encrypted PES packet has PES_scrambling_control set.
 * - Video: AES-128-ECB over the first 4096 bytes of each NAL unit, whole 16-byte blocks only.
 *   H.265 counts them from the byte after its two NAL header bytes, which stay readable.
 *   H.264 counts them from the byte after the start code, so its NAL header byte is encrypted.
 * - Audio: AES-128-ECB over every whole 16-byte block of a packet. AAC keeps its 7-byte ADTS
 *   header readable and counts the blocks from the byte after it.
 * - Key: the stream key as text, filled up with zero bytes to 16 bytes.
 * - An export can hold several recording segments. In an iVMS-4200 export a second IMKH
 *   header sits at each join and the frame at the join is stored twice; the second copy is kept.
 * - Audio timestamps cannot be used as they are: on some cameras they run on another clock
 *   than the video, on others they jitter. They are rebuilt from the length of each packet.
 *
 * Needs nothing outside the JDK and holds no user interface code.
 */
public final class HikFile implements Closeable {

    /** Called now and then with a phase name and a 0..1 fraction. Return false to cancel. */
    public interface Progress {
        boolean update(String phase, double fraction);
    }

    /** How {@link #scan} and {@link #write} end when the progress callback returns false. */
    public static final class Cancelled extends IOException {
        private static final long serialVersionUID = 1L;

        public Cancelled() {
            super("Cancelled");
        }
    }

    private static final class WrongKey extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private static final class Pack {
        long offset;
        int length;
        long counter;
        boolean hasCounter;
        long videoPts = -1;
        boolean corrupt;
        boolean videoUnfinished;                               // its last video packet is not marked "end of the frame"
        boolean afterGap;                                      // footage is missing just before this pack
    }

    public static final int TYPE_H264 = 0x1B;
    public static final int TYPE_H265 = 0x24;
    private static final int FILE_HEADER = 40;                 // "IMKH" header
    private static final int ADTS_HEADER = 7;                  // AAC frame header, never encrypted
    private static final int MAX_PACK = 64 << 20;
    private static final int ENC_BLOCKS = 256;                 // 4096 bytes
    private static final long PTS_MASK = (1L << 33) - 1;
    private static final long REANCHOR_TICKS = 45000;          // 0.5 s
    private static final long FOLLOW_TICKS = 7200;             // 80 ms
    private static final long SAME_CLOCK_TICKS = 90000;        // 1 s
    private static final long LOOK_BYTES = 8L << 20;           // a quick look reads this much
    private static final int LOOK_PACKS = 300;                 // or this many frames
    private static final long TAIL_BYTES = 4L << 20;
    private static final String NOT_HIKVISION = "Not a Hikvision video stream (no frames found).";

    private final Path path;
    private final RandomAccessFile raf;
    private final long size;
    private final Cipher cipher;                               // null when no key was given
    public final Report report = new Report();

    private int head;                                          // 40 when the IMKH header is present
    private int headerAudioRate;
    private int headerAudioChannels;
    private boolean begun;
    private final List<Pack> packs = new ArrayList<>();
    private List<Pack> order = new ArrayList<>();
    private long counterShift;                                 // added to every frame counter that is written
    private int h264KeySlices;                                 // decrypted H.264 key frame slices that looked right
    private int vtype = -1;
    private int atype = -1;
    private boolean scanned;

    // read window
    private final byte[] win = new byte[1 << 20];
    private long winPos = -1;
    private int winLen;

    // state while scanning
    private final Map<Integer, Integer> videoVotes = new HashMap<>();
    private final Map<Integer, Integer> audioVotes = new HashMap<>();
    private int currentVideoType = -1;
    private boolean scrambledSeen;
    private boolean scrambledOther;
    private int keyState;                                      // 0 unknown, 1 good
    private int audioHead = -1;                                // first two bytes of the first decrypted audio packet
    private long audioPacks;                                   // packs that hold audio and a video timestamp
    private long audioPacksNear;                               // ... whose audio timestamp is within 1 s of the video's
    private boolean audioOnVideoClock;
    private final Map<Integer, Integer> audioRates = new HashMap<>();   // stream type -> sample rate, from the maps
    private int mapWidth;
    private int mapHeight;
    private long videoBytes;
    private long audioBytes;
    private boolean privateSeen;                               // Hikvision private data: analytics, text overlay

    // state of the NAL unit being assembled inside one pack
    private int[] segPos = new int[16];
    private int[] segLen = new int[16];
    private int segCount;
    private boolean nalScrambled;
    private int nalStartCode;
    private byte[] gather = new byte[ENC_BLOCKS * 16 + 8];

    // state while writing
    private double nextAudioPts = -1;
    private long lastVideoPts = -1;
    private boolean audioRetimeOff;
    private boolean audioGapPending;                           // footage was missing since the last audio packet
    private double audioMissingTicks;

    /**
     * @param key the stream key as typed by the user, or null/empty for files that are not encrypted
     */
    public HikFile(Path path, String key) throws IOException {
        this.path = path;
        this.raf = new RandomAccessFile(path.toFile(), "r");
        this.size = raf.length();
        Cipher c = null;
        if (key != null && !key.isEmpty()) {
            byte[] raw = key.getBytes(StandardCharsets.UTF_8);
            if (raw.length > 16) {
                raf.close();
                throw new IOException("A stream key has 16 characters at most. This one is longer.");
            }
            try {
                c = Cipher.getInstance("AES/ECB/NoPadding");
                c.init(Cipher.DECRYPT_MODE, new SecretKeySpec(Arrays.copyOf(raw, 16), "AES"));
            } catch (GeneralSecurityException e) {
                raf.close();
                throw new IOException("AES is not available in this Java runtime", e);
            }
        }
        this.cipher = c;
    }

    @Override
    public void close() throws IOException {
        raf.close();
    }

    public int videoType() {
        return vtype;
    }

    public int audioType() {
        return atype;
    }

    /** Sample rate of the audio as stated in the file header (0 if unknown). */
    public int headerAudioRate() {
        return headerAudioRate;
    }

    // ------------------------------------------------------------------ reading

    private int at(long pos) throws IOException {
        if (pos < 0 || pos >= size) {
            return -1;
        }
        if (pos < winPos || pos >= winPos + winLen) {
            raf.seek(pos);
            int n = 0;
            while (n < win.length) {
                int r = raf.read(win, n, win.length - n);
                if (r < 0) {
                    break;
                }
                n += r;
            }
            winPos = pos;
            winLen = n;
        }
        return win[(int) (pos - winPos)] & 0xFF;
    }

    private void readFully(long pos, byte[] dst, int len) throws IOException {
        raf.seek(pos);
        raf.readFully(dst, 0, len);
    }

    /** Length of the pack header at pos, or 0 if there is no believable pack header there. */
    private int validPack(long pos) throws IOException {
        if (pos + 20 > size || at(pos) != 0 || at(pos + 1) != 0 || at(pos + 2) != 1 || at(pos + 3) != 0xBA) {
            return 0;
        }
        if ((at(pos + 4) & 0xC4) != 0x44 || (at(pos + 13) & 0xF8) != 0xF8) {
            return 0;
        }
        int ln = 14 + (at(pos + 13) & 7);
        if (at(pos + ln) != 0 || at(pos + ln + 1) != 0 || at(pos + ln + 2) != 1) {
            return 0;
        }
        return ln;
    }

    /** First believable pack header at or after pos, looking no further than limit. -1 if none. */
    private long nextPack(long pos, long limit) throws IOException {
        int zeros = 0;
        long stop = Math.min(size, limit);
        for (long i = Math.max(pos, 0); i < stop; i++) {
            int b = at(i);
            if (b == 0) {
                zeros++;
            } else {
                if (b == 1 && zeros >= 2 && at(i + 1) == 0xBA && validPack(i - 2) > 0) {
                    return i - 2;
                }
                zeros = 0;
            }
        }
        return -1;
    }

    /** True when a file header followed by a pack sits at pos: the next recording segment starts there. */
    private boolean fileHeaderAt(long pos) throws IOException {
        return pos + FILE_HEADER + 20 <= size && at(pos) == 'I' && at(pos + 1) == 'M' && at(pos + 2) == 'K'
                && at(pos + 3) == 'H' && validPack(pos + FILE_HEADER) > 0;
    }

    private static int u16(byte[] b, int o) {
        return (b[o] & 0xFF) << 8 | (b[o + 1] & 0xFF);
    }

    private static long u32(byte[] b, int o) {
        return (long) (b[o] & 0xFF) << 24 | (b[o + 1] & 0xFF) << 16 | (b[o + 2] & 0xFF) << 8 | (b[o + 3] & 0xFF);
    }

    private static long getPts(byte[] b, int o) {
        return ((long) ((b[o] >> 1) & 7) << 30) | ((long) (b[o + 1] & 0xFF) << 22)
                | ((long) ((b[o + 2] & 0xFF) >> 1) << 15) | ((long) (b[o + 3] & 0xFF) << 7)
                | ((b[o + 4] & 0xFF) >> 1);
    }

    private static void putPts(byte[] b, int o, long v) {
        v &= PTS_MASK;
        b[o] = (byte) ((b[o] & 0xF0) | (int) ((v >> 30) & 7) << 1 | 1);
        b[o + 1] = (byte) (v >> 22);
        b[o + 2] = (byte) ((int) ((v >> 15) & 0x7F) << 1 | 1);
        b[o + 3] = (byte) (v >> 7);
        b[o + 4] = (byte) ((int) (v & 0x7F) << 1 | 1);
    }

    /** a - b on the 33-bit timestamp circle. */
    private static long ptsDiff(long a, long b) {
        long d = (a - b) & PTS_MASK;
        return d > (PTS_MASK >> 1) ? d - PTS_MASK - 1 : d;
    }

    // ------------------------------------------------------------------ pass 1: scan

    /** Checks the whole file and the key. Fills {@link #report}; nothing is written. */
    public Report scan(Progress progress) throws IOException {
        begin();
        try {
            walk(Long.MAX_VALUE, Integer.MAX_VALUE, progress);
        } catch (WrongKey e) {
            settleTypes();
            report.key = Report.Key.WRONG;
            report.error = "Wrong stream key for this file.";
            return report;
        }
        finishScan();
        scanned = true;
        return report;
    }

    /**
     * A quick look at the first seconds of the file: is it encrypted, does the key fit, codecs,
     * picture size, frame rate, bitrates, length. Reads a few megabytes and writes nothing.
     * The report has quick = true and says nothing about gaps or damage. A wrong key is not an
     * error here: see {@code report.key}. A video type other than H.264 and H.265 is one.
     */
    public Report look() throws IOException {
        begin();
        report.quick = true;
        boolean wrongKey = false;
        try {
            walk(LOOK_BYTES, LOOK_PACKS, null);
        } catch (WrongKey e) {
            wrongKey = true;
        }
        if (packs.isEmpty() && !wrongKey) {
            report.error = NOT_HIKVISION;
            return report;
        }
        settleTypes();
        String problem = videoProblem(false);
        if (problem != null) {
            report.error = problem;
            return report;
        }
        report.key = settleKey(wrongKey);
        fillFacts();
        long first = packs.isEmpty() ? -1 : packs.get(0).videoPts;
        long last = lastVideoPts();
        if (first >= 0 && last >= 0 && report.fps > 0) {
            double seconds = ptsDiff(last, first) / 90000.0 + 1 / report.fps;
            if (seconds > 0 && seconds < 48 * 3600) {
                report.durationSeconds = seconds;
            }
        }
        return report;
    }

    private void begin() throws IOException {
        if (begun) {
            throw new IllegalStateException("scan() or look() can be called once per HikFile");
        }
        begun = true;
        report.fileName = path.getFileName().toString();
        report.fileSize = size;
        if (size >= FILE_HEADER) {
            byte[] h = new byte[FILE_HEADER];
            readFully(0, h, FILE_HEADER);
            if (h[0] == 'I' && h[1] == 'M' && h[2] == 'K' && h[3] == 'H') {
                head = FILE_HEADER;
                headerAudioChannels = h[14] & 0xFF;
                headerAudioRate = (h[16] & 0xFF) | (h[17] & 0xFF) << 8 | (h[18] & 0xFF) << 16 | (h[19] & 0xFF) << 24;
            }
        }
    }

    /** Walks the packs from the start of the file and collects facts, to the end or to a limit. */
    private void walk(long maxBytes, int maxPacks, Progress progress) throws IOException {
        byte[] buf = new byte[1 << 20];
        long pos = nextPack(head, head + (4L << 20));      // a real export starts with a pack
        long lastTick = 0;
        boolean afterJoin = false;
        while (pos >= 0 && pos - head < maxBytes && packs.size() < maxPacks) {
            int ln = validPack(pos);
            long p = pos + ln;
            boolean ok = true;
            boolean join = false;
            while (p < size) {
                if (at(p) != 0 || at(p + 1) != 0 || at(p + 2) != 1) {
                    join = fileHeaderAt(p);            // not damage: the next recording segment
                    ok = join;
                    break;
                }
                int sid = at(p + 3);
                if (sid == 0xBA) {
                    break;
                }
                if (sid == 0xB9) {
                    p += 4;
                    continue;
                }
                if (sid < 0xBB || p + 6 > size) {
                    ok = false;
                    break;
                }
                int plen = at(p + 4) << 8 | at(p + 5);
                if (p + 6 + plen > size || p + 6 + plen - pos > MAX_PACK) {
                    ok = false;
                    break;
                }
                p += 6 + plen;
            }
            if (ok) {
                int len = (int) (p - pos);
                if (buf.length < len) {
                    buf = new byte[Math.max(len, buf.length * 2)];
                }
                readFully(pos, buf, len);
                Pack pk = new Pack();
                pk.offset = pos;
                pk.length = len;
                if (ln >= 18) {
                    pk.counter = u32(buf, ln - 4);
                    pk.hasCounter = true;
                }
                process(buf, len, ln, true, pk);
                if (afterJoin && !packs.isEmpty()) {
                    // the frame at a join is stored twice; this second copy is the complete one
                    Pack prev = packs.get(packs.size() - 1);
                    if (prev.hasCounter && pk.hasCounter && prev.counter == pk.counter
                            && prev.videoPts == pk.videoPts) {
                        packs.remove(packs.size() - 1);
                    }
                }
                afterJoin = join;
                // Every packet of this pack is whole, but if the last video packet does not carry
                // the mark "end of the frame", the packets after it are missing: the file was cut
                // between two packets. Such a frame is as unusable as one cut inside a packet.
                // (Not judged in front of a join, where the frame is repeated after the header.)
                boolean cutBetweenPackets = pk.videoUnfinished && !join;
                if (cutBetweenPackets) {
                    report.brokenFrames++;
                } else {
                    packs.add(pk);
                }
                if (join) {
                    report.segments++;
                    pos = p + FILE_HEADER;
                } else {
                    pos = (p < size && validPack(p) > 0) ? p : nextPack(p, size);
                }
                if (cutBetweenPackets && pos < 0 && maxBytes == Long.MAX_VALUE) {
                    report.endsMidFrame = true;         // the last frame of the file: a normal end
                }
            } else {
                report.brokenFrames++;
                pos = nextPack(p, size);
                if (pos < 0 && maxBytes == Long.MAX_VALUE) {
                    // nothing follows: the file simply ends inside its last frame, as it does where
                    // a recording was stopped or a download ended. That is not damage.
                    report.endsMidFrame = true;
                }
            }
            if (progress != null && pos - lastTick > (4 << 20)) {
                lastTick = pos;
                if (!progress.update("Checking", (double) pos / size)) {
                    throw new Cancelled();
                }
            }
        }
    }

    /** Timestamp of the last video frame, found by reading only the end of the file. -1 if none. */
    private long lastVideoPts() throws IOException {
        long pos = nextPack(Math.max(head, size - TAIL_BYTES), size);
        long last = -1;
        while (pos >= 0) {
            long p = pos + validPack(pos);
            boolean ok = true;
            long v = -1;
            while (p + 6 <= size) {
                if (at(p) != 0 || at(p + 1) != 0 || at(p + 2) != 1) {
                    ok = false;
                    break;
                }
                int sid = at(p + 3);
                if (sid == 0xBA) {
                    break;
                }
                if (sid == 0xB9) {
                    p += 4;
                    continue;
                }
                if (sid < 0xBB) {
                    ok = false;
                    break;
                }
                int plen = at(p + 4) << 8 | at(p + 5);
                if (v < 0 && sid >= 0xE0 && sid <= 0xEF && plen >= 8 && p + 14 <= size
                        && (at(p + 6) & 0xC0) == 0x80 && (at(p + 7) & 0x80) != 0 && at(p + 8) >= 5) {
                    v = ((long) ((at(p + 9) >> 1) & 7) << 30) | ((long) at(p + 10) << 22)
                            | ((long) (at(p + 11) >> 1) << 15) | ((long) at(p + 12) << 7) | (at(p + 13) >> 1);
                }
                p += 6 + plen;
            }
            if (v >= 0) {
                last = v;
            }
            pos = ok && p < size && validPack(p) > 0 ? p : nextPack(Math.max(p, pos + 4), size);
        }
        return last;
    }

    private void finishScan() {
        if (packs.isEmpty()) {
            report.error = NOT_HIKVISION;
            return;
        }
        settleTypes();
        report.key = settleKey(false);
        // asked before the key: for a codec this class does not know, no key would help
        String problem = videoProblem(true);
        if (problem != null) {
            report.error = problem;
            return;
        }
        if (report.key == Report.Key.NOT_GIVEN) {
            report.error = "This file is encrypted. Enter the stream key.";
            return;
        }
        if (report.key == Report.Key.WRONG) {
            report.error = "Wrong stream key for this file.";
            return;
        }
        if (report.key == Report.Key.UNVERIFIED) {
            report.warnings.add("The key could not be verified on this file. Check the picture.");
        }
        if (atype >= 0) {
            if (atype != 0x90 && atype != 0x91 && atype != 0x03 && atype != 0x04 && atype != 0x0F) {
                report.warnings.add("This audio type is not supported; the output may have no sound.");
            }
            int total = 0;
            for (int n : audioVotes.values()) {
                total += n;
            }
            report.audioLabelsFixed = total - audioVotes.get(atype);
        }
        if (scrambledOther) {
            report.warnings.add("An encrypted data stream other than video and audio was left as it is.");
        }
        // the camera's audio timestamps can be trusted when nearly all sit close to the video's
        audioOnVideoClock = audioPacks > 0 && audioPacksNear * 20 >= audioPacks * 19;
        report.audioOnVideoClock = audioOnVideoClock;
        decideOrder();
        // A damaged export loses a few frames in a hundred. When a large part of the frames is
        // left out, the likelier reason is a layout this class does not know, for example a
        // frame spread over several packs: every piece then looks like a cut-off frame.
        long leftOut = report.brokenFrames + report.corruptFrames + report.duplicateFrames;
        if (leftOut >= 10 && leftOut * 4 > report.framesInFile) {
            report.warnings.add(leftOut + " of " + report.framesInFile + " frames were left out as cut off, overwritten"
                    + " or doubled, which is more than a damaged export usually has. If Hikvision's own player shows"
                    + " this file without faults, this program does not read this kind of file correctly yet.");
        }
        fillFacts();
    }

    /**
     * Why the video of this file cannot be handled, or null when it can.
     *
     * @param wholeFile false after a quick look, which may simply not have reached any video yet
     */
    private String videoProblem(boolean wholeFile) {
        if (vtype == TYPE_H264 || vtype == TYPE_H265) {
            return null;
        }
        if (vtype < 0) {
            return wholeFile ? "No video was found in this file." : null;
        }
        return String.format("Video type 0x%02X is not supported yet.", vtype);
    }

    /** Fills the report with what the stream maps and the file header say. */
    private void settleTypes() {
        vtype = majority(videoVotes);
        atype = majority(audioVotes);
        if (vtype < 0) {
            vtype = currentVideoType;
        }
        report.encrypted = scrambledSeen;
        report.metadata = privateSeen;
        report.videoCodec = vtype == TYPE_H265 ? "H.265" : vtype == TYPE_H264 ? "H.264"
                : vtype < 0 ? "unknown" : String.format("type 0x%02X", vtype);
        switch (atype) {
            case -1: report.audioCodec = "none"; break;
            case 0x90: report.audioCodec = "G.711 A-law"; break;
            case 0x91: report.audioCodec = "G.711 u-law"; break;
            case 0x03: case 0x04: report.audioCodec = "MP2"; break;
            case 0x0F: report.audioCodec = "AAC"; break;
            default: report.audioCodec = String.format("type 0x%02X", atype);
        }
        report.width = mapWidth;
        report.height = mapHeight;
        if (atype >= 0) {
            Integer rate = audioRates.get(atype);
            report.audioSampleRate = rate != null ? rate
                    : headerAudioRate >= 4000 && headerAudioRate <= 192000 ? headerAudioRate : 0;
            report.audioChannels = headerAudioChannels >= 1 && headerAudioChannels <= 8 ? headerAudioChannels : 0;
        }
    }

    /** What is known about the key after walking the file (or its start). */
    private Report.Key settleKey(boolean wrongSeen) {
        if (wrongSeen) {
            return Report.Key.WRONG;
        }
        if (!scrambledSeen) {
            return Report.Key.NOT_NEEDED;
        }
        if (cipher == null) {
            return Report.Key.NOT_GIVEN;
        }
        if (keyState == 1) {
            return Report.Key.FITS;
        }
        // no encrypted video parameter set was seen: a decrypted audio packet starts with a sync word
        boolean mpa = atype == 0x03 || atype == 0x04;
        boolean aac = atype == 0x0F;
        if ((mpa || aac) && audioHead >= 0) {
            int b0 = audioHead >> 8;
            int b1 = audioHead & 0xFF;
            boolean good = b0 == 0xFF && (mpa ? (b1 & 0xE0) == 0xE0 : (b1 & 0xF6) == 0xF0);
            return good ? Report.Key.FITS : Report.Key.WRONG;
        }
        return Report.Key.UNVERIFIED;
    }

    /** Frame rate and bitrates, measured on the packs that were walked. */
    private void fillFacts() {
        // frame time over the longest run of frames without a gap
        int bestStart = 0;
        int bestLen = 0;
        int runStart = 0;
        for (int i = 1; i <= packs.size(); i++) {
            if (i == packs.size() || !follows(packs.get(i - 1), packs.get(i))) {
                if (i - 1 - runStart > bestLen) {
                    bestLen = i - 1 - runStart;
                    bestStart = runStart;
                }
                runStart = i;
            }
        }
        if (bestLen == 0) {
            return;
        }
        double frameTicks = (double) ptsDiff(packs.get(bestStart + bestLen).videoPts, packs.get(bestStart).videoPts)
                / bestLen;
        report.fps = 90000.0 / frameTicks;
        double seconds = packs.size() * frameTicks / 90000.0;          // footage that is present
        report.videoBitrate = Math.round(videoBytes * 8 / seconds);
        report.audioBitrate = Math.round(audioBytes * 8 / seconds);
    }

    /** True when b is the frame right after a. */
    private static boolean follows(Pack a, Pack b) {
        if (a.videoPts < 0 || b.videoPts < 0) {
            return false;
        }
        long step = ptsDiff(b.videoPts, a.videoPts);
        return step > 0 && step < 90000 && (!a.hasCounter || !b.hasCounter || b.counter == a.counter + 1);
    }

    private static int majority(Map<Integer, Integer> votes) {
        int best = -1;
        int bestN = 0;
        for (Map.Entry<Integer, Integer> e : votes.entrySet()) {
            if (e.getValue() > bestN) {
                best = e.getKey();
                bestN = e.getValue();
            }
        }
        return best;
    }

    /**
     * True when a frame counter, as it stands in the pack header, reads as a start code. The four
     * counter bytes are followed at once by the 00 00 01 of the next packet. So the counter
     * 00 00 01 xx is a start code by itself (the values 256 to 511), and xx 00 00 01 makes one
     * together with the zero that follows it, which then is missing from the real start code.
     * Hikvision's players do not look there. ffmpeg's reader of program streams does, and loses
     * the frame and with it the rest of its group of pictures.
     */
    static boolean readsAsStartCode(long counter) {
        int b0 = (int) (counter >>> 24) & 0xFF;
        int b1 = (int) (counter >>> 16) & 0xFF;
        int b2 = (int) (counter >>> 8) & 0xFF;
        int b3 = (int) counter & 0xFF;
        return (b0 == 0 && b1 == 0 && b2 == 1) || (b1 == 0 && b2 == 0 && b3 == 1);
    }

    /**
     * Decides by how much the frame counters are moved when the stream is written. Zero when no
     * counter of this file reads as a start code: then the output keeps Hikvision's numbers.
     * Otherwise the smallest step of 0x01010000 after which none does. All counters move by the
     * same amount, so they still count up by one from frame to frame.
     */
    private void chooseCounterShift() {
        counterShift = 0;
        for (long shift = 0; shift < 0x100000000L; shift += 0x01010000L) {
            boolean clean = true;
            for (Pack pk : order) {
                if (pk.hasCounter && readsAsStartCode((pk.counter + shift) & 0xFFFFFFFFL)) {
                    clean = false;
                    break;
                }
            }
            if (clean) {
                counterShift = shift;
                break;
            }
        }
        report.frameNumbersShifted = counterShift != 0;
    }

    /** Drops unusable packs, removes duplicates, restores frame order, and lists the gaps. */
    private void decideOrder() {
        List<Pack> keep = new ArrayList<>();
        boolean counters = true;
        for (Pack pk : packs) {
            if (pk.corrupt) {
                report.corruptFrames++;
            } else {
                keep.add(pk);
                counters &= pk.hasCounter;
            }
        }
        report.framesInFile = packs.size() + report.brokenFrames;
        if (keep.isEmpty()) {
            report.error = "No usable frames in this file.";
            return;
        }
        boolean inOrder = true;
        for (int i = 1; counters && i < keep.size(); i++) {
            if (keep.get(i).counter <= keep.get(i - 1).counter) {
                inOrder = false;
                break;
            }
        }
        order = keep;
        if (counters && !inOrder) {
            List<Pack> sorted = new ArrayList<>(keep);
            sorted.sort((a, b) -> Long.compare(a.counter, b.counter));        // stable
            List<Pack> unique = new ArrayList<>();
            boolean regular = true;
            long dups = 0;
            for (Pack pk : sorted) {
                Pack last = unique.isEmpty() ? null : unique.get(unique.size() - 1);
                if (last != null && last.counter == pk.counter) {
                    if (last.videoPts != pk.videoPts) {
                        regular = false;                                      // same number, different frame
                        break;
                    }
                    dups++;
                } else {
                    unique.add(pk);
                }
            }
            // The numbers may only decide the order if the timestamps agree with them. Where the
            // numbering starts again inside a file, sorting by it would put later footage first.
            for (int i = 1; regular && i < unique.size(); i++) {
                Pack a = unique.get(i - 1);
                Pack b = unique.get(i);
                if (a.videoPts >= 0 && b.videoPts >= 0 && ptsDiff(b.videoPts, a.videoPts) <= 0) {
                    regular = false;
                }
            }
            long span = sorted.get(sorted.size() - 1).counter - sorted.get(0).counter + 1;
            if (regular && span <= 2L * keep.size() + 1000) {
                order = unique;
                report.duplicateFrames = dups;
            } else {
                report.keptFileOrder = true;
                report.warnings.add("Frame numbering in this file is irregular; the original frame order was kept.");
            }
        }
        report.framesWritten = order.size();
        chooseCounterShift();

        // nominal frame time = median of the first timestamp steps
        long[] steps = new long[Math.min(500, order.size() - 1)];
        int ns = 0;
        for (int i = 1; i < order.size() && ns < steps.length; i++) {
            Pack a = order.get(i - 1);
            Pack b = order.get(i);
            if (a.videoPts >= 0 && b.videoPts >= 0) {
                steps[ns++] = ptsDiff(b.videoPts, a.videoPts);
            }
        }
        long frameTicks = 3600;
        if (ns > 0) {
            Arrays.sort(steps, 0, ns);
            frameTicks = Math.max(1, steps[ns / 2]);
        }
        Pack first = order.get(0);
        boolean byCounter = counters && !report.keptFileOrder;
        for (int i = 1; i < order.size(); i++) {
            Pack a = order.get(i - 1);
            Pack b = order.get(i);
            boolean havePts = a.videoPts >= 0 && b.videoPts >= 0;
            long step = havePts ? ptsDiff(b.videoPts, a.videoPts) : frameTicks;
            long missing = byCounter ? b.counter - a.counter - 1 : -1;
            boolean gap = byCounter ? missing > 0 : step > 90000 || step < 0;
            if (gap) {
                double secs = havePts ? Math.max(0, (step - frameTicks) / 90000.0) : missing * frameTicks / 90000.0;
                double at = first.videoPts >= 0 && a.videoPts >= 0 ? ptsDiff(a.videoPts, first.videoPts) / 90000.0 : 0;
                report.gaps.add(new Report.Gap(at, secs, missing));
                b.afterGap = true;
            }
        }
        Pack last = order.get(order.size() - 1);
        if (first.videoPts >= 0 && last.videoPts >= 0) {
            report.durationSeconds = (ptsDiff(last.videoPts, first.videoPts) + frameTicks) / 90000.0;
        } else {
            report.durationSeconds = order.size() * frameTicks / 90000.0;
        }
    }

    // ------------------------------------------------------------------ one pack

    /**
     * Works on one pack held in b[0..len). In scan mode it collects facts and checks the key
     * (b is scratch). In write mode it turns b into the clean bytes to output.
     */
    private void process(byte[] b, int len, int hdr, boolean scan, Pack pk) {
        segCount = 0;
        long firstAudioPts = -1;
        int p = hdr;
        while (p + 6 <= len) {
            int sid = b[p + 3] & 0xFF;
            if (sid == 0xB9) {
                p += 4;
                continue;
            }
            int plen = u16(b, p + 4);
            int body = p + 6;
            int next = body + plen;
            if (sid == 0xBD || sid == 0xBF) {
                privateSeen = true;
            }
            if (sid == 0xBC) {
                streamMap(b, p, plen, scan);
            } else if (sid != 0xBB && sid != 0xBE && sid != 0xBF && plen >= 3) {
                int f1 = b[body] & 0xFF;
                int hlen = b[body + 2] & 0xFF;
                if ((f1 & 0xC0) != 0x80 || hlen > plen - 3) {
                    pk.corrupt = true;                     // not a valid PES header
                } else {
                    int pay = body + 3 + hlen;
                    int paylen = plen - 3 - hlen;
                    boolean scr = (f1 & 0x30) != 0;
                    boolean hasPts = (b[body + 1] & 0x80) != 0 && hlen >= 5;
                    if (scr) {
                        scrambledSeen = true;
                        if (!scan) {
                            b[body] = (byte) (f1 & 0xCF);
                        }
                    }
                    if (sid >= 0xE0 && sid <= 0xEF) {
                        if (scan) {
                            videoBytes += paylen;
                        }
                        if (hasPts && pk.videoPts < 0) {
                            pk.videoPts = getPts(b, body + 3);
                        }
                        int sc = startCode(b, pay, paylen);
                        int ptsLen = (b[body + 1] & 0xC0) == 0xC0 ? 10 : (b[body + 1] & 0x80) != 0 ? 5 : 0;
                        boolean contFlag = hlen > ptsLen && (b[body + 2 + hlen] & 0xF8) == 0xF8
                                && (b[body + 2 + hlen] & 0x02) != 0;
                        if (scan) {
                            // Hikvision's mark in the last stuffing byte of the PES header: bit 0 "more
                            // of this unit follows", bit 2 "not the end of the frame". The last video
                            // packet of a complete frame has neither (counted in FORMAT.md).
                            pk.videoUnfinished = hlen > ptsLen && (b[body + 2 + hlen] & 0xF8) == 0xF8
                                    && (b[body + 2 + hlen] & 0x05) != 0;
                        }
                        if (sc > 0 && !contFlag) {
                            finishNal(b, scan, pk);
                            nalScrambled = scr;
                            nalStartCode = sc;
                            addSegment(pay, paylen);
                        } else if (segCount > 0) {
                            addSegment(pay, paylen);
                        } else if (scan) {
                            scanForeign(b, pay, paylen, pk);
                        }
                    } else if (sid >= 0xC0 && sid <= 0xDF) {
                        if (scan) {
                            audioBytes += paylen;
                        }
                        if (scan && hasPts && firstAudioPts < 0) {
                            firstAudioPts = getPts(b, body + 3);
                        }
                        if (scr && cipher != null) {
                            // AAC keeps its frame header readable; the encrypted blocks start after it
                            int clear = adtsFrame(b, pay, paylen) ? ADTS_HEADER : 0;
                            int n = (paylen - clear) / 16 * 16;
                            if (n > 0) {
                                decrypt(b, pay + clear, n);
                                if (scan && clear == 0 && audioHead < 0) {
                                    audioHead = (b[pay] & 0xFF) << 8 | (b[pay + 1] & 0xFF);
                                }
                            }
                        }
                    } else if (scr) {
                        scrambledOther = true;
                    }
                }
            }
            p = next;
        }
        finishNal(b, scan, pk);
        if (scan && firstAudioPts >= 0 && pk.videoPts >= 0) {
            audioPacks++;
            if (Math.abs(ptsDiff(firstAudioPts, pk.videoPts)) <= SAME_CLOCK_TICKS) {
                audioPacksNear++;
            }
        }
    }

    /** True when the packet is exactly one AAC frame whose 7-byte ADTS header is readable. */
    private static boolean adtsFrame(byte[] b, int pay, int paylen) {
        if (paylen <= ADTS_HEADER || (b[pay] & 0xFF) != 0xFF || (b[pay + 1] & 0xF6) != 0xF0) {
            return false;
        }
        int rate = (b[pay + 2] >> 2) & 0xF;
        int frame = (b[pay + 3] & 3) << 11 | (b[pay + 4] & 0xFF) << 3 | (b[pay + 5] & 0xFF) >> 5;
        return rate < ADTS_RATES.length && frame == paylen;
    }

    private static int startCode(byte[] b, int pay, int paylen) {
        if (paylen >= 4 && b[pay] == 0 && b[pay + 1] == 0 && b[pay + 2] == 0 && b[pay + 3] == 1) {
            return 4;
        }
        if (paylen >= 3 && b[pay] == 0 && b[pay + 1] == 0 && b[pay + 2] == 1) {
            return 3;
        }
        return 0;
    }

    private void addSegment(int pos, int len) {
        if (segCount == segPos.length) {
            segPos = Arrays.copyOf(segPos, segCount * 2);
            segLen = Arrays.copyOf(segLen, segCount * 2);
        }
        segPos[segCount] = pos;
        segLen[segCount++] = len;
    }

    private void decrypt(byte[] b, int off, int n) {
        try {
            cipher.doFinal(b, off, n, b, off);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Decrypts the NAL unit collected in the segment list and, in scan mode, inspects it. */
    private void finishNal(byte[] b, boolean scan, Pack pk) {
        if (segCount == 0) {
            return;
        }
        int first = segPos[0];
        int total = 0;
        for (int i = 0; i < segCount; i++) {
            total += segLen[i];
        }
        int b0 = total > nalStartCode ? b[first + nalStartCode] & 0xFF : 0;
        int b1 = total > nalStartCode + 1 ? b[first + nalStartCode + 1] & 0xFF : 0;
        int type = vtype >= 0 ? vtype : currentVideoType;
        if (type < 0) {
            type = (b1 == 0x01 && (b0 & 0x81) == 0) ? TYPE_H265 : TYPE_H264;     // no stream map seen yet: guess
            currentVideoType = type;
        }
        boolean hevc = type == TYPE_H265;
        // H.265 leaves its two NAL header bytes readable. H.264 does not: there the encrypted
        // blocks begin right after the start code, with the NAL header byte inside the first one.
        int off = nalStartCode + (hevc ? 2 : 0);
        if (nalScrambled && cipher != null) {
            int n = Math.min(ENC_BLOCKS, Math.max(0, (total - off) / 16)) * 16;
            if (n > 0) {
                if (segLen[0] >= off + n) {
                    decrypt(b, first + off, n);
                } else {
                    // the encrypted part runs across PES packets: collect, decrypt, put back
                    int need = off + n;
                    int got = 0;
                    for (int i = 0; i < segCount && got < need; i++) {
                        int c = Math.min(segLen[i], need - got);
                        System.arraycopy(b, segPos[i], gather, got, c);
                        got += c;
                    }
                    decrypt(gather, off, n);
                    got = 0;
                    for (int i = 0; i < segCount && got < need; i++) {
                        int c = Math.min(segLen[i], need - got);
                        System.arraycopy(gather, got, b, segPos[i], c);
                        got += c;
                    }
                }
                // Only for the two codecs whose layout is known. On any other one a right key
                // would look wrong, and finishScan() gives the true reason: not supported.
                if (scan && keyState == 0 && segLen[0] >= off + 16 && (hevc || type == TYPE_H264)) {
                    checkKey(b, first + off, hevc, (b0 >> 1) & 0x3F);
                }
            }
        }
        // An H.264 unit that is still encrypted (no key given) starts with a byte that can be
        // anything, so it cannot be told from an overwritten one: leave it unjudged.
        boolean unreadable = nalScrambled && cipher == null && !hevc;
        if (scan && !unreadable) {
            for (int i = 0; i < segCount && !pk.corrupt; i++) {
                scanForeign(b, segPos[i], segLen[i], pk);
            }
        }
        segCount = 0;
    }

    /**
     * Looks at the start of a decrypted NAL unit: fields with fixed values tell a right key from
     * a wrong one. p is the first decrypted byte.
     *
     * H.265: the NAL header is readable without the key, so the unit is known to be a VPS, and
     * its first bytes have fixed bits. H.264: the header byte is itself encrypted. A wrong key
     * turns it into any value, and most values cannot begin an H.264 unit; a unit that claims to
     * be an SPS must also have a known profile and level.
     */
    private void checkKey(byte[] b, int p, boolean hevc, int hevcNalType) {
        if (hevc) {
            if (hevcNalType != 32) {
                return;                                                // only a VPS is checked
            }
            if ((b[p] & 0x0C) != 0x0C || (b[p + 2] & 0xFF) != 0xFF || (b[p + 3] & 0xFF) != 0xFF) {
                throw new WrongKey();
            }
            keyState = 1;
            return;
        }
        int header = b[p] & 0xFF;
        int nalType = header & 0x1F;
        if ((header & 0x80) != 0 || nalType == 0 || nalType > 23) {
            throw new WrongKey();                                      // no H.264 unit starts like this
        }
        if (nalType == 7) {                                            // SPS
            int profile = b[p + 1] & 0xFF;
            int level = b[p + 3] & 0xFF;
            if (Arrays.binarySearch(H264_PROFILES, profile) < 0 || (b[p + 2] & 0x03) != 0
                    || Arrays.binarySearch(H264_LEVELS, level) < 0) {
                throw new WrongKey();
            }
            keyState = 1;
        } else if (nalType == 5) {                                     // slice of a key frame: always a reference
            if ((header & 0x60) == 0) {
                throw new WrongKey();
            }
            if (++h264KeySlices >= 3) {
                keyState = 1;                                          // a stream without an encrypted SPS
            }
        }
    }

    private static final int[] H264_PROFILES = {44, 66, 77, 83, 86, 88, 100, 110, 118, 122, 128, 134, 138, 139, 244};
    private static final int[] H264_LEVELS = {9, 10, 11, 12, 13, 20, 21, 22, 30, 31, 32, 40, 41, 42, 50, 51, 52, 60, 61, 62};

    /**
     * Video data never contains 00 00 01 followed by a byte with the top bit set. If it does,
     * part of this frame was overwritten with other stream data and the frame is unusable.
     */
    private static void scanForeign(byte[] b, int from, int len, Pack pk) {
        int end = from + len - 1;
        int i = from + 2;
        while (i < end) {
            byte v = b[i];
            if (v == 0) {
                i++;
            } else if (v == 1) {
                if (b[i - 1] == 0 && b[i - 2] == 0 && b[i + 1] < 0) {
                    pk.corrupt = true;
                    return;
                }
                i += 3;
            } else {
                i += 3;
            }
        }
    }

    /** Stream map (PSM): which codec each stream uses, plus the clock of the recording device. */
    private void streamMap(byte[] b, int p, int plen, boolean scan) {
        int body = p + 6;
        int end = body + plen - 4;                                     // before the CRC
        if (plen < 10) {
            return;
        }
        int infoLen = u16(b, body + 2);
        int i = body + 4;
        int infoEnd = i + infoLen;
        if (infoEnd + 2 > end) {
            return;
        }
        if (scan && report.start == null) {
            while (i + 2 <= infoEnd) {
                int tag = b[i] & 0xFF;
                int dl = b[i + 1] & 0xFF;
                if (tag == 0x40 && dl >= 10 && i + 12 <= infoEnd && b[i + 2] == 'H' && b[i + 3] == 'K') {
                    int t = i + 6;
                    int b1 = b[t + 1] & 0xFF, b2 = b[t + 2] & 0xFF, b3 = b[t + 3] & 0xFF, b4 = b[t + 4] & 0xFF,
                            b5 = b[t + 5] & 0xFF;
                    try {
                        report.start = LocalDateTime.of(2000 + (b[t] & 0xFF), b1 >> 4, (b1 & 0x0F) << 1 | b2 >> 7,
                                (b2 >> 2) & 0x1F, (b2 & 3) << 4 | b3 >> 4, (b3 & 0x0F) << 2 | b4 >> 6,
                                ((b4 & 0x3F) << 4 | b5 >> 4) * 1_000_000);
                    } catch (DateTimeException e) {
                        // not a believable date: leave it unknown
                    }
                    break;
                }
                i += 2 + dl;
            }
        }
        i = infoEnd + 2;
        boolean patched = false;
        while (i + 4 <= end) {
            int st = b[i] & 0xFF;
            int id = b[i + 1] & 0xFF;
            if (scan) {
                // Hikvision descriptors: 0x42 holds the picture size, 0x43 the audio sample rate
                int d = i + 4;
                int dEnd = Math.min(end, d + u16(b, i + 2));
                while (d + 2 <= dEnd && d + 2 + (b[d + 1] & 0xFF) <= dEnd) {
                    int tag = b[d] & 0xFF;
                    int dl = b[d + 1] & 0xFF;
                    if (tag == 0x42 && dl >= 8 && id >= 0xE0 && id <= 0xEF) {
                        int w = u16(b, d + 6);
                        int h = u16(b, d + 8);
                        if (w >= 16 && w <= 16384 && h >= 16 && h <= 16384) {
                            mapWidth = w;
                            mapHeight = h;
                        }
                    } else if (tag == 0x43 && dl >= 6 && id >= 0xC0 && id <= 0xDF) {
                        int rate = ((b[d + 5] & 0xFF) << 16 | (b[d + 6] & 0xFF) << 8 | (b[d + 7] & 0xFF)) >> 2;
                        if (rate >= 4000 && rate <= 192000) {
                            audioRates.put(st, rate);
                        }
                    }
                    d += 2 + dl;
                }
            }
            if (id >= 0xE0 && id <= 0xEF) {
                if (scan) {
                    videoVotes.merge(st, 1, Integer::sum);
                    currentVideoType = st;
                }
            } else if (id >= 0xC0 && id <= 0xDF) {
                if (scan) {
                    audioVotes.merge(st, 1, Integer::sum);
                } else if (atype >= 0 && st != atype) {
                    b[i] = (byte) atype;
                    patched = true;
                }
            }
            i += 4 + u16(b, i + 2);
        }
        if (patched) {
            // Hikvision stores CRC-32/MPEG-2 of the map with the bytes reversed
            int crc = 0xFFFFFFFF;
            for (int k = p; k < end; k++) {
                crc ^= (b[k] & 0xFF) << 24;
                for (int bit = 0; bit < 8; bit++) {
                    crc = (crc & 0x80000000) != 0 ? (crc << 1) ^ 0x04C11DB7 : crc << 1;
                }
            }
            b[end] = (byte) crc;
            b[end + 1] = (byte) (crc >> 8);
            b[end + 2] = (byte) (crc >> 16);
            b[end + 3] = (byte) (crc >> 24);
        }
    }

    // ------------------------------------------------------------------ pass 2: write

    /** Writes the clean stream, private data included. Call after a successful {@link #scan}. */
    public void write(OutputStream out, Progress progress) throws IOException {
        write(out, progress, true);
    }

    /**
     * Writes the clean stream. Call after a successful {@link #scan}.
     *
     * @param keepPrivate false leaves out Hikvision's private data packets (analytics, text
     *                    overlay). Standard tools cannot use them and may misread them.
     */
    public void write(OutputStream out, Progress progress, boolean keepPrivate) throws IOException {
        if (!scanned || report.error != null) {
            throw new IllegalStateException("scan() must succeed first");
        }
        if (head > 0) {
            byte[] h = new byte[head];
            readFully(0, h, head);
            out.write(h);
        }
        byte[] buf = new byte[1 << 20];
        nextAudioPts = -1;
        lastVideoPts = -1;
        audioRetimeOff = false;
        audioGapPending = false;
        audioMissingTicks = 0;
        report.audioPacketsRetimed = 0;
        report.audioReanchors = 0;
        long done = 0;
        long total = 0;
        for (Pack pk : order) {
            total += pk.length;
        }
        long lastTick = 0;
        for (Pack pk : order) {
            if (buf.length < pk.length) {
                buf = new byte[Math.max(pk.length, buf.length * 2)];
            }
            readFully(pk.offset, buf, pk.length);
            int hdr = 14 + (buf[13] & 7);
            process(buf, pk.length, hdr, false, pk);
            retimeAudio(buf, pk.length, hdr, pk);
            if (counterShift != 0 && pk.hasCounter && hdr >= 18) {
                long moved = (pk.counter + counterShift) & 0xFFFFFFFFL;
                buf[hdr - 4] = (byte) (moved >>> 24);
                buf[hdr - 3] = (byte) (moved >>> 16);
                buf[hdr - 2] = (byte) (moved >>> 8);
                buf[hdr - 1] = (byte) moved;
            }
            if (keepPrivate) {
                out.write(buf, 0, pk.length);
            } else {
                writeWithoutPrivate(out, buf, pk.length, hdr);
            }
            done += pk.length;
            if (progress != null && done - lastTick > (4 << 20)) {
                lastTick = done;
                if (!progress.update("Writing", (double) done / total)) {
                    throw new Cancelled();
                }
            }
        }
        out.flush();
        report.audioMissingSeconds = audioMissingTicks / 90000.0;
    }

    private static void writeWithoutPrivate(OutputStream out, byte[] b, int len, int hdr) throws IOException {
        int from = 0;
        int p = hdr;
        while (p + 6 <= len) {
            int sid = b[p + 3] & 0xFF;
            if (sid == 0xB9) {
                p += 4;
                continue;
            }
            int next = Math.min(len, p + 6 + u16(b, p + 4));
            if (sid == 0xBD || sid == 0xBF) {
                out.write(b, from, p - from);
                from = next;
            }
            p = next;
        }
        out.write(b, from, len - from);
    }

    /**
     * Gives the audio packets of one pack new timestamps: each packet starts where the one
     * before it ended, measured by its real content.
     *
     * How the chain is tied to the picture depends on the camera. If its audio timestamps run
     * on the video clock, the chain follows them (see {@link #followAudioClock}). If not, the
     * audio in a pack is assumed to have been recorded just before that pack's video frame;
     * the chain is tied to that again when it is more than 0.5 s away, and (forward only)
     * right after footage is missing in the file.
     */
    private void retimeAudio(byte[] b, int len, int hdr, Pack pk) {
        if (audioRetimeOff) {
            return;
        }
        if (pk.afterGap) {
            audioGapPending = true;
        }
        if (audioOnVideoClock) {
            followAudioClock(b, len, hdr);
            return;
        }
        long v = -1;
        double packTicks = 0;
        int count = 0;
        for (int round = 0; round < 2; round++) {
            if (round == 1) {
                if (count == 0) {
                    return;
                }
                if (v < 0) {
                    v = lastVideoPts;
                }
                if (v < 0) {
                    return;                                             // audio before any video: leave it
                }
                lastVideoPts = v;
                double target = v - packTicks;
                double off = nextAudioPts < 0 ? 0 : ptsDiffD(target, nextAudioPts);
                if (nextAudioPts < 0 || Math.abs(off) > REANCHOR_TICKS || (audioGapPending && off > 0)) {
                    if (nextAudioPts >= 0) {
                        report.audioReanchors++;
                    }
                    nextAudioPts = target;
                }
                audioGapPending = false;
            }
            int p = hdr;
            while (p + 6 <= len) {
                int sid = b[p + 3] & 0xFF;
                if (sid == 0xB9) {
                    p += 4;
                    continue;
                }
                int plen = u16(b, p + 4);
                int body = p + 6;
                if (sid != 0xBC && sid != 0xBB && sid != 0xBE && sid != 0xBF && plen >= 3
                        && (b[body] & 0xC0) == 0x80) {
                    int hlen = b[body + 2] & 0xFF;
                    boolean hasPts = (b[body + 1] & 0x80) != 0 && hlen >= 5;
                    if (sid >= 0xE0 && sid <= 0xEF) {
                        if (round == 0 && hasPts && v < 0) {
                            v = getPts(b, body + 3);
                        }
                    } else if (sid >= 0xC0 && sid <= 0xDF && hlen <= plen - 3) {
                        double ticks = audioTicks(b, body + 3 + hlen, plen - 3 - hlen);
                        if (ticks <= 0) {
                            audioRetimeOff = true;
                            String note = "Audio timing could not be rebuilt for this audio type; sync may be off.";
                            if (!report.warnings.contains(note)) {              // write() can run more than once
                                report.warnings.add(note);
                            }
                            return;
                        }
                        if (round == 0) {
                            packTicks += ticks;
                            count++;
                        } else {
                            if (hasPts) {
                                long t = Math.round(nextAudioPts);
                                putPts(b, body + 3, t < 0 ? t + PTS_MASK + 1 : t);
                                report.audioPacketsRetimed++;
                            }
                            nextAudioPts += ticks;
                        }
                    }
                }
                p = body + plen;
            }
        }
    }

    /**
     * For cameras whose audio timestamps run on the video clock. Those timestamps are right on
     * average but jitter by tens of milliseconds, so they are not copied: each packet starts
     * where the one before ended. When that chain is more than 80 ms away from the camera's own
     * timestamp (sound is missing in the file), it jumps to the camera's timestamp. It also
     * jumps forward to it right after footage is missing in the file.
     */
    private void followAudioClock(byte[] b, int len, int hdr) {
        int p = hdr;
        while (p + 6 <= len) {
            int sid = b[p + 3] & 0xFF;
            if (sid == 0xB9) {
                p += 4;
                continue;
            }
            int plen = u16(b, p + 4);
            int body = p + 6;
            if (sid >= 0xC0 && sid <= 0xDF && plen >= 3 && (b[body] & 0xC0) == 0x80) {
                int hlen = b[body + 2] & 0xFF;
                if (hlen <= plen - 3) {
                    boolean hasPts = (b[body + 1] & 0x80) != 0 && hlen >= 5;
                    double ticks = audioTicks(b, body + 3 + hlen, plen - 3 - hlen);
                    if (ticks <= 0) {
                        nextAudioPts = -1;                              // length unknown: this packet keeps its own timestamp
                    } else {
                        if (hasPts) {
                            long own = getPts(b, body + 3);
                            double off = nextAudioPts < 0 ? 0 : ptsDiffD(own, nextAudioPts);
                            if (nextAudioPts < 0 || Math.abs(off) > FOLLOW_TICKS || (audioGapPending && off > 0)) {
                                if (nextAudioPts >= 0) {
                                    report.audioReanchors++;
                                    if (off > 0 && !audioGapPending) {
                                        audioMissingTicks += off;   // sound is missing although the picture is there
                                    }
                                }
                                nextAudioPts = own;
                            }
                            audioGapPending = false;
                            putPts(b, body + 3, Math.round(nextAudioPts));
                            report.audioPacketsRetimed++;
                        }
                        if (nextAudioPts >= 0) {
                            nextAudioPts += ticks;
                        }
                    }
                }
            }
            p = body + plen;
        }
    }

    private static double ptsDiffD(double a, double b) {
        double d = a - b;
        double full = PTS_MASK + 1.0;
        while (d > full / 2) {
            d -= full;
        }
        while (d < -full / 2) {
            d += full;
        }
        return d;
    }

    private static final int[][] MPA_RATES = {{11025, 12000, 8000}, null, {22050, 24000, 16000}, {44100, 48000, 32000}};
    private static final int[] BR_V1_L1 = {0, 32, 64, 96, 128, 160, 192, 224, 256, 288, 320, 352, 384, 416, 448};
    private static final int[] BR_V1_L2 = {0, 32, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320, 384};
    private static final int[] BR_V1_L3 = {0, 32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320};
    private static final int[] BR_V2_L1 = {0, 32, 48, 56, 64, 80, 96, 112, 128, 144, 160, 176, 192, 224, 256};
    private static final int[] BR_V2_L23 = {0, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160};
    private static final int[] ADTS_RATES = {96000, 88200, 64000, 48000, 44100, 32000, 24000, 22050, 16000, 12000,
        11025, 8000, 7350};

    /** Play time of one audio packet in 90 kHz ticks, read from its content. -1 if unknown. */
    private double audioTicks(byte[] b, int pay, int paylen) {
        if (atype == 0x90 || atype == 0x91) {
            int rate = headerAudioRate >= 4000 && headerAudioRate <= 96000 ? headerAudioRate : 8000;
            return paylen * 90000.0 / rate;
        }
        int end = pay + paylen;
        double ticks = 0;
        int p = pay;
        if (atype == 0x03 || atype == 0x04) {
            while (p + 4 <= end && (b[p] & 0xFF) == 0xFF && (b[p + 1] & 0xE0) == 0xE0) {
                int ver = (b[p + 1] >> 3) & 3;
                int layer = (b[p + 1] >> 1) & 3;                       // 3 = Layer I, 2 = II, 1 = III
                int br = (b[p + 2] >> 4) & 0xF;
                int sr = (b[p + 2] >> 2) & 3;
                int pad = (b[p + 2] >> 1) & 1;
                if (ver == 1 || layer == 0 || sr == 3 || br == 0 || br == 15) {
                    break;
                }
                int rate = MPA_RATES[ver][sr];
                boolean v1 = ver == 3;
                int kbps = layer == 3 ? (v1 ? BR_V1_L1 : BR_V2_L1)[br]
                        : v1 ? (layer == 2 ? BR_V1_L2 : BR_V1_L3)[br] : BR_V2_L23[br];
                int samples = layer == 3 ? 384 : (layer == 2 || v1) ? 1152 : 576;
                int flen = layer == 3 ? (12 * kbps * 1000 / rate + pad) * 4 : samples / 8 * kbps * 1000 / rate + pad;
                ticks += samples * 90000.0 / rate;
                if (flen < 4) {
                    break;
                }
                p += flen;
            }
            return ticks > 0 ? ticks : -1;
        }
        if (atype == 0x0F) {
            while (p + 7 <= end && (b[p] & 0xFF) == 0xFF && (b[p + 1] & 0xF6) == 0xF0) {
                int idx = (b[p + 2] >> 2) & 0xF;
                int flen = (b[p + 3] & 3) << 11 | (b[p + 4] & 0xFF) << 3 | (b[p + 5] & 0xFF) >> 5;
                if (idx >= ADTS_RATES.length || flen < 7) {
                    break;
                }
                ticks += 1024.0 * ((b[p + 6] & 3) + 1) * 90000.0 / ADTS_RATES[idx];
                p += flen;
            }
            return ticks > 0 ? ticks : -1;
        }
        return -1;
    }
}
