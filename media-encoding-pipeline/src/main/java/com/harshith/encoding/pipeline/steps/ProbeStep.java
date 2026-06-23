package com.harshith.encoding.pipeline.steps;

import com.harshith.encoding.core.EncodingJob;
import com.harshith.encoding.pipeline.PipelineContext;
import com.harshith.encoding.pipeline.PipelineStep;

import java.nio.file.Path;

/** Extracts media metadata from the ingested source via ffprobe. */
public final class ProbeStep implements PipelineStep {
    @Override public String name() { return "probe"; }

    @Override public void execute(EncodingJob job, PipelineContext ctx) throws Exception {
        if (job.sourceAsset() == null) throw new IllegalStateException("no source asset; run ingest first");
        Path local = ctx.store().get(keyOf(job.sourceAsset().location(), ctx));
        job.metadata(ctx.probe().probe(local));
    }

    private static String keyOf(String location, PipelineContext ctx) {
        String base = ctx.store().baseUri() + "/";
        return location.startsWith(base) ? location.substring(base.length()) : location;
    }
}
