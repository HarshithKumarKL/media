package com.harshith.encoding.pipeline;

import com.harshith.encoding.core.EncodingJob;

/** A single stage of the encoding workflow. Steps are composed by the orchestrator. */
public interface PipelineStep {
    String name();
    void execute(EncodingJob job, PipelineContext ctx) throws Exception;
}
