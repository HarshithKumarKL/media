package com.harshith.encoding.storage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Filesystem-backed AssetStore that simulates S3 semantics for local dev/tests. */
public final class LocalAssetStore implements AssetStore {
    private final Path root;

    public LocalAssetStore(Path root) {
        this.root = root;
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create asset store root", e);
        }
    }

    @Override public String put(String key, Path localFile) {
        Path dest = root.resolve(key);
        try {
            Files.createDirectories(dest.getParent());
            Files.copy(localFile, dest, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("put failed for " + key, e);
        }
        return baseUri() + "/" + key;
    }

    @Override public Path get(String key) {
        Path p = root.resolve(key);
        if (!Files.exists(p)) throw new IllegalArgumentException("No such key: " + key);
        return p;
    }

    @Override public String baseUri() {
        return root.toUri().toString().replaceAll("/$", "");
    }
}
