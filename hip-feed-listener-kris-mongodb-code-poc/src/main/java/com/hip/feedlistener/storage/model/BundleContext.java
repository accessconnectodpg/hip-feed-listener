package com.hip.feedlistener.storage.model;

import java.time.Instant;

public record BundleContext(
        String facilityId,
        String consentArtefactId,
        String visitId,
        String hiType,
        String abhaAddress,
        String producer,
        String fhirVersion,
        Instant producedAt,
        String checksumHex
) {
    public String businessKey() {
        return String.join("|", ns(facilityId), ns(consentArtefactId), ns(visitId), ns(hiType));
    }
    private static String ns(String s) { return s == null ? "" : s; }
}
