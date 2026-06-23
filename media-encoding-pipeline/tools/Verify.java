// Self-contained verification (no JUnit dependency) mirroring the JUnit suite,
// so the pipeline logic can be validated in environments without Maven Central.
import com.harshith.encoding.catalog.InMemoryCatalog;
import com.harshith.encoding.core.*;
import com.harshith.encoding.encoding.NoOpTranscoder;
import com.harshith.encoding.pipeline.*;
import com.harshith.encoding.pipeline.steps.*;
import com.harshith.encoding.queue.*;
import com.harshith.encoding.storage.*;

import java.nio.file.*;
import java.util.List;

public class Verify {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError("FAIL: " + msg);
        passed++; System.out.println("  PASS " + msg);
    }

    public static void main(String[] args) throws Exception {
        // 1. Rendition ladder
        var ladder = RenditionLadder.standard();
        check(ladder.size() == 4, "ladder has 4 renditions");
        for (int i = 1; i < ladder.size(); i++)
            check(ladder.get(i).height() > ladder.get(i-1).height(), "ladder ascends at " + i);

        // 2. Priority queue ordering + FIFO
        TaskQueue q = new InMemoryPriorityTaskQueue();
        q.submit(new EncodingJob("low","f"), Priority.LOW);
        q.submit(new EncodingJob("high","f"), Priority.HIGH);
        q.submit(new EncodingJob("normal","f"), Priority.NORMAL);
        check(q.poll().job().jobId().equals("high"), "HIGH polled first");
        check(q.poll().job().jobId().equals("normal"), "NORMAL polled second");
        check(q.poll().job().jobId().equals("low"), "LOW polled last");

        TaskQueue f = new InMemoryPriorityTaskQueue();
        f.submit(new EncodingJob("a","f"), Priority.NORMAL);
        f.submit(new EncodingJob("b","f"), Priority.NORMAL);
        check(f.poll().job().jobId().equals("a") && f.poll().job().jobId().equals("b"), "FIFO within priority");

        // 3. Orchestrator: complete + fail-fast
        PipelineStep ok = step("ok", false), bad = step("bad", true), after = step("after", false);
        var done = new WorkflowOrchestrator(List.of(ok)).run(new EncodingJob("j1","f"), null);
        check(done.status() == JobStatus.COMPLETED, "all-pass -> COMPLETED");
        var failed = new WorkflowOrchestrator(List.of(ok, bad, after)).run(new EncodingJob("j2","f"), null);
        check(failed.status() == JobStatus.FAILED, "failing step -> FAILED");
        check(failed.error().contains("bad"), "error names failing step");
        check(!failed.stepDurationsMs().containsKey("after"), "step after failure does not run");

        // 4. Transcode (NoOp) + publish to catalog
        Path tmp = Files.createTempDirectory("verify-");
        AssetStore store = new LocalAssetStore(tmp.resolve("store"));
        InMemoryCatalog catalog = new InMemoryCatalog();
        var ctx = new PipelineContext(store, new NoOpTranscoder(), null, catalog, RenditionLadder.standard());
        Path src = Files.writeString(tmp.resolve("src.mp4"), "fake");
        String uri = store.put("sources/job-1/src.mp4", src);
        var job = new EncodingJob("job-1", "file:///src.mp4");
        job.sourceAsset(new MediaAsset("job-1-src", MediaAsset.Kind.SOURCE, uri, null));
        new TranscodeStep().execute(job, ctx);
        new PublishMetadataStep().execute(job, ctx);
        check(job.outputs().size() == 4, "transcode produced 4 renditions");
        check(catalog.size() == 1 && catalog.lookup("job-1").isPresent(), "catalog has published record");
        check(catalog.lookup("job-1").get().renditions().size() == 4, "catalog record lists 4 renditions");

        System.out.println("\nALL " + passed + " CHECKS PASSED");
    }

    static PipelineStep step(String name, boolean fail) {
        return new PipelineStep() {
            public String name() { return name; }
            public void execute(EncodingJob j, PipelineContext c) {
                if (fail) throw new RuntimeException("boom in " + name);
            }
        };
    }
}
