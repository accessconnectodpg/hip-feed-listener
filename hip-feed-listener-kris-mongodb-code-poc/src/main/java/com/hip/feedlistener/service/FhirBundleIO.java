package com.hip.feedlistener.service;

import com.hip.feedlistener.storage.model.BundleContext;
import com.hip.feedlistener.storage.model.BundleQuery;
import com.hip.feedlistener.storage.spi.StorageService;
import com.hip.feedlistener.storage.support.Checksums;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class FhirBundleIO {
    private final StorageService storage;

    public FhirBundleIO(StorageService storage) {
        this.storage = storage;
    }

    public void write(String facilityId, String consentId, String visitId, String hiType,
                      String abha, String producer, String fhirVersion, String bundleJson) {
        String checksum = Checksums.sha256Hex(bundleJson);
        BundleContext ctx = new BundleContext(
                facilityId, consentId, visitId, hiType, abha, producer, fhirVersion, Instant.now(), checksum
        );
        storage.save(ctx, bundleJson);
    }

    /** abhaAddress is optional; supply it for HIP folder reads/deletes. */
    public Optional<String> read(String facilityId, String consentId, String visitId, String hiType, String abhaAddress) {
        return storage.read(new BundleQuery(facilityId, consentId, visitId, hiType, abhaAddress));
    }

    public void delete(String facilityId, String consentId, String visitId, String hiType, String abhaAddress) {
        storage.delete(new BundleQuery(facilityId, consentId, visitId, hiType, abhaAddress));
    }
}
