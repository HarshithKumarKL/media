package com.harshith.encoding.pipeline.steps;

import com.harshith.encoding.core.EncodingJob;
import com.harshith.encoding.core.MediaAsset;
import com.harshith.encoding.core.Rendition;
import com.harshith.encoding.pipeline.PipelineContext;
import com.harshith.encoding.pipeline.PipelineStep;

/** Generates every rendition in the ladder from the source asset. */
public final class TranscodeStep implements PipelineStep {
    @Override public String name() { return "transcode"; }

    @Override public void execute(EncodingJob job, PipelineContext ctx) throws Exception {
        MediaAsset source = job.sourceAsset();
        if (source == null) throw new IllegalStateException("no source asset; run ingest first");
        for (Rendition r : ctx.ladder()) {
            // Skip renditions that would upscale beyond the source height.
            if (job.metadata() != null && job.metadata().height() > 0
                    && r.height() > job.metadata().height()) {
                continue;
            }
            MediaAsset out = ctx.transcoder().transcode(source, r, ctx.store());
            job.addOutput(out);
        }
        if (job.outputs().isEmpty()) {
            throw new IllegalStateException("no renditions produced");
        }
    }
}
