package com.harshith.encoding;

import com.harshith.encoding.core.Rendition;
import com.harshith.encoding.core.RenditionLadder;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RenditionLadderTest {
    @Test void ladderIsOrderedAscendingAndWellFormed() {
        List<Rendition> ladder = RenditionLadder.standard();
        assertEquals(4, ladder.size());
        for (int i = 1; i < ladder.size(); i++) {
            assertTrue(ladder.get(i).height() > ladder.get(i - 1).height(),
                "ladder must ascend by height");
            assertTrue(ladder.get(i).videoBitrateKbps() > ladder.get(i - 1).videoBitrateKbps(),
                "bitrate must ascend with height");
        }
        ladder.forEach(r -> {
            assertEquals("libx264", r.videoCodec());
            assertEquals("mp4", r.container());
        });
    }
}
