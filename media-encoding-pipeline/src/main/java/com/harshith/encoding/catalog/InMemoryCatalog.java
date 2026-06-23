package com.harshith.encoding.catalog;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Simple catalog that stores published records and supports lookup by asset id. */
public final class InMemoryCatalog implements MetadataPublisher {
    private final Map<String, CatalogRecord> records = new ConcurrentHashMap<>();

    @Override public void publish(CatalogRecord record) {
        records.put(record.assetId(), record);
    }

    public Optional<CatalogRecord> lookup(String assetId) {
        return Optional.ofNullable(records.get(assetId));
    }

    public int size() { return records.size(); }
}
