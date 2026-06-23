package com.harshith.encoding.pipeline.steps;

import com.harshith.encoding.core.EncodingJob;
import com.harshith.encoding.core.MediaAsset;
import com.harshith.encoding.pipeline.PipelineContext;
import com.harshith.encoding.pipeline.PipelineStep;

import java.nio.file.Files;
import java.nio.file.Path;

/** Ingests the source media into the asset store under a stable key. */
public final class IngestStep implements PipelineStep {
    @Override public String name() { return "ingest"; }

    @Override public void execute(EncodingJob job, PipelineContext ctx) throws Exception {
        Path src = Path.of(java.net.URI.create(normalize(job.sourceUri())));
        String key = "sources/" + job.jobId() + "/" + src.getFileName();
        String uri = ctx.store().put(key, src);
        MediaAsset asset = new MediaAsset(job.jobId() + "-src", MediaAsset.Kind.SOURCE, uri, null)
            .sizeBytes(Files.size(src));
        job.sourceAsset(asset);
    }

    private static String normalize(String uri) {
        return uri.startsWith("file:") ? uri : Path.of(uri).toUri().toString();
    }
}
