package com.harshith.encoding.encoding;

import com.harshith.encoding.core.MediaAsset;
import com.harshith.encoding.core.Rendition;
import com.harshith.encoding.storage.AssetStore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Real transcoder that shells out to ffmpeg to generate an ABR rendition. */
public final class FfmpegTranscoder implements Transcoder {
    private final String ffmpegBinary;

    public FfmpegTranscoder() { this("ffmpeg"); }
    public FfmpegTranscoder(String ffmpegBinary) { this.ffmpegBinary = ffmpegBinary; }

    @Override
    public MediaAsset transcode(MediaAsset source, Rendition r, AssetStore store) throws Exception {
        Path input = store.get(keyOf(source.location(), store));
        Path output = Files.createTempFile("rend-" + r.name() + "-", "." + r.container());

        List<String> cmd = new ArrayList<>(List.of(
            ffmpegBinary, "-y", "-i", input.toString(),
            "-vf", "scale=-2:" + r.height(),
            "-c:v", r.videoCodec(),
            "-b:v", r.videoBitrateKbps() + "k",
            "-preset", "veryfast",
            "-c:a", "aac", "-b:a", "128k",
            "-movflags", "+faststart",
            output.toString()
        ));

        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        String log = new String(p.getInputStream().readAllBytes());
        int code = p.waitFor();
        if (code != 0) {
            throw new IllegalStateException("ffmpeg failed (" + code + ") for " + r.name() + ":\n" + tail(log));
        }

        String key = "renditions/" + source.assetId() + "/" + r.name() + "." + r.container();
        String uri = store.put(key, output);
        long size = Files.size(output);
        Files.deleteIfExists(output);

        return new MediaAsset(source.assetId() + "-" + r.name(), MediaAsset.Kind.RENDITION, uri, r).sizeBytes(size);
    }

    // The store URI is "<baseUri>/<key>"; recover the key to read the file back.
    private static String keyOf(String location, AssetStore store) {
        String base = store.baseUri() + "/";
        return location.startsWith(base) ? location.substring(base.length()) : location;
    }

    private static String tail(String s) {
        String[] lines = s.split("\n");
        int from = Math.max(0, lines.length - 8);
        return String.join("\n", java.util.Arrays.copyOfRange(lines, from, lines.length));
    }
}
