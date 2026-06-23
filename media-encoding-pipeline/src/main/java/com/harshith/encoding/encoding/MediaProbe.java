package com.harshith.encoding.encoding;

import com.harshith.encoding.core.MediaMetadata;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Extracts media metadata using ffprobe (key=value output, no JSON dependency). */
public final class MediaProbe {
    private final String ffprobeBinary;

    public MediaProbe() { this("ffprobe"); }
    public MediaProbe(String ffprobeBinary) { this.ffprobeBinary = ffprobeBinary; }

    public MediaMetadata probe(Path file) throws Exception {
        Process p = new ProcessBuilder(
            ffprobeBinary, "-v", "error",
            "-select_streams", "v:0",
            "-show_entries", "stream=width,height,codec_name,bit_rate:format=duration",
            "-of", "default=noprint_wrappers=1:nokey=0",
            file.toString()
        ).redirectErrorStream(true).start();

        String out = new String(p.getInputStream().readAllBytes());
        if (p.waitFor() != 0) throw new IllegalStateException("ffprobe failed:\n" + out);

        Map<String, String> kv = new HashMap<>();
        for (String line : out.split("\n")) {
            int eq = line.indexOf('=');
            if (eq > 0) kv.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim());
        }

        MediaMetadata m = new MediaMetadata();
        m.width(parseInt(kv.get("width")));
        m.height(parseInt(kv.get("height")));
        m.codecName(kv.getOrDefault("codec_name", "unknown"));
        m.bitRate(parseLong(kv.get("bit_rate")));
        m.durationSeconds(parseDouble(kv.get("duration")));
        return m;
    }

    private static int parseInt(String s) { try { return Integer.parseInt(s); } catch (Exception e) { return 0; } }
    private static long parseLong(String s) { try { return Long.parseLong(s); } catch (Exception e) { return 0L; } }
    private static double parseDouble(String s) { try { return Double.parseDouble(s); } catch (Exception e) { return 0.0; } }
}
