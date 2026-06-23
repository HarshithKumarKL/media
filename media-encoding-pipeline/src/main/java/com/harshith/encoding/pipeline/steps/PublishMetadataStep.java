package com.harshith.encoding.pipeline.steps;

import com.harshith.encoding.catalog.CatalogRecord;
import com.harshith.encoding.core.EncodingJob;
import com.harshith.encoding.core.MediaAsset;
import com.harshith.encoding.core.Rendition;
import com.harshith.encoding.pipeline.PipelineContext;
import com.harshith.encoding.pipeline.PipelineStep;

import java.util.List;
import java.util.stream.Collectors;

/** Publishes the asset + rendition metadata to the catalog/ecosystem. */
public final class PublishMetadataStep implements PipelineStep {
    @Override public String name() { return "publish-metadata"; }

    @Override public void execute(EncodingJob job, PipelineContext ctx) {
        List<Rendition> renditions = job.outputs().stream()
            .map(MediaAsset::rendition)
            .collect(Collectors.toList());
        CatalogRecord record = new CatalogRecord(
            job.jobId(), job.sourceUri(), job.metadata(), renditions);
        ctx.publisher().publish(record);
    }
}
