package com.hip.feedlistener.storage.spi;

import com.hip.feedlistener.storage.model.BundleContext;
import com.hip.feedlistener.storage.model.BundleQuery;

import java.util.Optional;

public interface package com.hip.feedlistener.storage.spi;

import com.hip.feedlistener.storage.model.BundleContext;
import com.hip.feedlistener.storage.model.BundleQuery;

import java.util.Optional;

public interface StorageService {
    /** Idempotent upsert keyed by business identifiers (see BundleContext.businessKey()). */
    void save(BundleContext ctx, String bundleJson);

    Optional<String> read(BundleQuery query);

    void delete(BundleQuery query);
}
 {
    /** Idempotent upsert keyed by business identifiers (see BundleContext.businessKey()). */
    void save(BundleContext ctx, String bundleJson);

    Optional<String> read(BundleQuery query);

    void delete(BundleQuery query);
}
