package com.harshith.encoding.catalog;

/** Publishes media metadata to the surrounding ecosystem (catalog, search, etc.). */
public interface MetadataPublisher {
    void publish(CatalogRecord record);
}
