package com.harshith.encoding.pipeline;

import com.harshith.encoding.core.EncodingJob;
import com.harshith.encoding.core.JobStatus;

import java.util.List;
import java.util.logging.Logger;

/**
 * Runs an ordered set of pipeline steps for a job, managing status transitions,
 * per-step timing, and fail-fast error handling. This is the workflow-orchestration
 * core of the media encoding pipeline.
 */
public final class WorkflowOrchestrator {
    private static final Logger LOG = Logger.getLogger(WorkflowOrchestrator.class.getName());

    private final List<PipelineStep> steps;

    public WorkflowOrchestrator(List<PipelineStep> steps) {
        this.steps = List.copyOf(steps);
    }

    /** Executes the workflow, returning the job with a terminal status. */
    public EncodingJob run(EncodingJob job, PipelineContext ctx) {
        job.status(JobStatus.RUNNING);
        LOG.info(() -> "Starting job " + job.jobId() + " (" + steps.size() + " steps)");
        for (PipelineStep step : steps) {
            long start = System.nanoTime();
            try {
                step.execute(job, ctx);
                long ms = (System.nanoTime() - start) / 1_000_000;
                job.recordStep(step.name(), ms);
                LOG.info(() -> "  ✓ " + step.name() + " (" + job.stepDurationsMs().get(step.name()) + " ms)");
            } catch (Exception e) {
                job.status(JobStatus.FAILED);
                job.error(step.name() + ": " + e.getMessage());
                LOG.warning("  ✗ " + step.name() + " failed: " + e.getMessage());
                return job; // fail fast
            }
        }
        job.status(JobStatus.COMPLETED);
        return job;
    }
}
