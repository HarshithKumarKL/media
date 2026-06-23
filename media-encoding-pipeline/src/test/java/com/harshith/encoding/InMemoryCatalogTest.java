package com.harshith.encoding;

import com.harshith.encoding.catalog.CatalogRecord;
import com.harshith.encoding.catalog.InMemoryCatalog;
import com.harshith.encoding.core.MediaMetadata;
import com.harshith.encoding.core.RenditionLadder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryCatalogTest {
    @Test void publishThenLookup() {
        InMemoryCatalog catalog = new InMemoryCatalog();
        catalog.publish(new CatalogRecord("asset-1", "file:///a.mp4",
            new MediaMetadata().width(1920).height(1080), RenditionLadder.standard()));
        assertTrue(catalog.lookup("asset-1").isPresent());
        assertEquals(1080, catalog.lookup("asset-1").get().metadata().height());
        assertTrue(catalog.lookup("missing").isEmpty());
    }
}
