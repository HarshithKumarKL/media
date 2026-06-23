package com.harshith.encoding.storage;

import java.nio.file.Path;

/**
 * Abstraction over object storage (e.g. Amazon S3). Swap LocalAssetStore for an
 * S3-backed implementation in production without touching pipeline logic.
 */
public interface AssetStore {
    /** Store a local file under {@code key}; returns the storage URI. */
    String put(String key, Path localFile);

    /** Resolve a previously stored key to a readable local path. */
    Path get(String key);

    /** Base URI of this store, e.g. "file:///.../store" or "s3://bucket". */
    String baseUri();
}
