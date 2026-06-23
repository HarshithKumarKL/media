package com.harshith.encoding;

import com.harshith.encoding.core.EncodingJob;
import com.harshith.encoding.core.JobStatus;
import com.harshith.encoding.pipeline.PipelineContext;
import com.harshith.encoding.pipeline.PipelineStep;
import com.harshith.encoding.pipeline.WorkflowOrchestrator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WorkflowOrchestratorTest {

    private static PipelineStep ok(String name) {
        return new PipelineStep() {
            public String name() { return name; }
            public void execute(EncodingJob j, PipelineContext c) { /* succeed */ }
        };
    }

    private static PipelineStep failing(String name) {
        return new PipelineStep() {
            public String name() { return name; }
            public void execute(EncodingJob j, PipelineContext c) { throw new RuntimeException("boom"); }
        };
    }

    @Test void completesWhenAllStepsPass() {
        var orchestrator = new WorkflowOrchestrator(List.of(ok("a"), ok("b")));
        EncodingJob job = orchestrator.run(new EncodingJob("j1", "file:///x"), null);
        assertEquals(JobStatus.COMPLETED, job.status());
        assertNull(job.error());
        assertTrue(job.stepDurationsMs().containsKey("a"));
        assertTrue(job.stepDurationsMs().containsKey("b"));
    }

    @Test void failsFastAndStopsAtFailingStep() {
        var orchestrator = new WorkflowOrchestrator(List.of(ok("a"), failing("b"), ok("c")));
        EncodingJob job = orchestrator.run(new EncodingJob("j2", "file:///x"), null);
        assertEquals(JobStatus.FAILED, job.status());
        assertTrue(job.error().contains("b"));
        assertTrue(job.stepDurationsMs().containsKey("a"));
        assertFalse(job.stepDurationsMs().containsKey("c"), "step after failure must not run");
    }
}
