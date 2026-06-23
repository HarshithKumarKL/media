package com.harshith.encoding;

import com.harshith.encoding.catalog.InMemoryCatalog;
import com.harshith.encoding.core.EncodingJob;
import com.harshith.encoding.core.MediaAsset;
import com.harshith.encoding.core.RenditionLadder;
import com.harshith.encoding.encoding.NoOpTranscoder;
import com.harshith.encoding.pipeline.PipelineContext;
import com.harshith.encoding.pipeline.steps.PublishMetadataStep;
import com.harshith.encoding.pipeline.steps.TranscodeStep;
import com.harshith.encoding.storage.AssetStore;
import com.harshith.encoding.storage.LocalAssetStore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class TranscodeAndPublishTest {

    @Test void transcodesLadderAndPublishesToCatalog(@TempDir Path tmp) throws Exception {
        AssetStore store = new LocalAssetStore(tmp.resolve("store"));
        InMemoryCatalog catalog = new InMemoryCatalog();
        PipelineContext ctx = new PipelineContext(
            store, new NoOpTranscoder(), null, catalog, RenditionLadder.standard());

        // Seed a source asset in the store.
        Path src = Files.writeString(tmp.resolve("src.mp4"), "fake-source");
        String uri = store.put("sources/job-1/src.mp4", src);
        EncodingJob job = new EncodingJob("job-1", "file:///src.mp4");
        job.sourceAsset(new MediaAsset("job-1-src", MediaAsset.Kind.SOURCE, uri, null));

        new TranscodeStep().execute(job, ctx);
        new PublishMetadataStep().execute(job, ctx);

        assertEquals(4, job.outputs().size());
        job.outputs().forEach(o -> assertEquals(MediaAsset.Kind.RENDITION, o.kind()));
        assertEquals(1, catalog.size());
        assertTrue(catalog.lookup("job-1").isPresent());
        assertEquals(4, catalog.lookup("job-1").get().renditions().size());
    }
}
