package com.harshith.encoding;

import com.harshith.encoding.catalog.CatalogRecord;
import com.harshith.encoding.catalog.InMemoryCatalog;
import com.harshith.encoding.core.EncodingJob;
import com.harshith.encoding.core.RenditionLadder;
import com.harshith.encoding.encoding.FfmpegTranscoder;
import com.harshith.encoding.encoding.MediaProbe;
import com.harshith.encoding.pipeline.PipelineContext;
import com.harshith.encoding.pipeline.PipelineStep;
import com.harshith.encoding.pipeline.WorkflowOrchestrator;
import com.harshith.encoding.pipeline.steps.IngestStep;
import com.harshith.encoding.pipeline.steps.ProbeStep;
import com.harshith.encoding.pipeline.steps.PublishMetadataStep;
import com.harshith.encoding.pipeline.steps.TranscodeStep;
import com.harshith.encoding.queue.InMemoryPriorityTaskQueue;
import com.harshith.encoding.queue.Priority;
import com.harshith.encoding.queue.Task;
import com.harshith.encoding.queue.TaskQueue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Wires the components into a runnable pipeline and processes a prioritized queue
 * of encoding jobs. Pass one or more media file paths as args, or it generates a
 * short sample clip with ffmpeg.
 *
 *   ./gradlew run --args="/path/to/video.mp4"
 */
public final class Main {
    public static void main(String[] args) throws Exception {
        Path workDir = Files.createTempDirectory("encoding-pipeline-");
        Path storeRoot = workDir.resolve("store");

        InMemoryCatalog catalog = new InMemoryCatalog();
        PipelineContext ctx = new PipelineContext(
            new com.harshith.encoding.storage.LocalAssetStore(storeRoot),
            new FfmpegTranscoder(),
            new MediaProbe(),
            catalog,
            RenditionLadder.standard()
        );

        // Build a prioritized work queue from inputs (or one generated sample).
        TaskQueue queue = new InMemoryPriorityTaskQueue();
        List<String> inputs = args.length > 0 ? List.of(args) : List.of(generateSample(workDir).toString());
        for (int i = 0; i < inputs.size(); i++) {
            Priority p = (i == 0) ? Priority.HIGH : Priority.NORMAL;
            queue.submit(new EncodingJob("job-" + (i + 1), toUri(inputs.get(i))), p);
        }

        WorkflowOrchestrator orchestrator = new WorkflowOrchestrator(List.<PipelineStep>of(
            new IngestStep(), new ProbeStep(), new TranscodeStep(), new PublishMetadataStep()
        ));

        System.out.println("=== Media Encoding Pipeline ===");
        Task task;
        while ((task = queue.poll()) != null) {
            EncodingJob job = task.job();
            System.out.println("\nProcessing " + task + " -> " + job.jobId());
            orchestrator.run(job, ctx);
            System.out.println("  status   : " + job.status());
            if (job.metadata() != null) System.out.println("  source   : " + job.metadata());
            System.out.println("  renditions: " + job.outputs().size());
            job.outputs().forEach(o -> System.out.println("     - " + o.rendition() + "  " + o.sizeBytes() + " bytes"));
            System.out.println("  timings  : " + job.stepDurationsMs());
            if (job.error() != null) System.out.println("  error    : " + job.error());

            catalog.lookup(job.jobId()).ifPresent((CatalogRecord r) ->
                System.out.println("  catalog  : published " + r.renditions().size()
                    + " renditions at " + r.publishedAt()));
        }
        System.out.println("\nCatalog now holds " + catalog.size() + " asset(s).");
    }

    private static Path generateSample(Path dir) throws Exception {
        Path out = dir.resolve("sample.mp4");
        Process p = new ProcessBuilder(
            "ffmpeg", "-y",
            "-f", "lavfi", "-i", "testsrc=duration=3:size=1280x720:rate=30",
            "-f", "lavfi", "-i", "sine=frequency=440:duration=3",
            "-c:v", "libx264", "-preset", "veryfast", "-pix_fmt", "yuv420p",
            "-c:a", "aac", "-shortest", out.toString()
        ).redirectErrorStream(true).start();
        p.getInputStream().readAllBytes();
        if (p.waitFor() != 0) throw new IllegalStateException("failed to generate sample clip");
        return out;
    }

    private static String toUri(String pathOrUri) {
        return pathOrUri.startsWith("file:") ? pathOrUri : Path.of(pathOrUri).toUri().toString();
    }
}
