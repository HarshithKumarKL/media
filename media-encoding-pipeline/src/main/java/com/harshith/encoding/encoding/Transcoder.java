package com.harshith.encoding.encoding;

import com.harshith.encoding.core.MediaAsset;
import com.harshith.encoding.core.Rendition;
import com.harshith.encoding.storage.AssetStore;

/** Produces a single rendition from a source asset and stores it. */
public interface Transcoder {
    MediaAsset transcode(MediaAsset source, Rendition rendition, AssetStore store) throws Exception;
}
