package com.hip.feedlistener.storage.model;

/**
 * Read/Delete identity. abhaAddress is optional but used by Folder backend (HIP path).
 */
public record BundleQuery(
        String facilityId,
        String consentArtefactId,
        String visitId,
        String hiType,
        String abhaAddress // optional (used for HIP folder path)
) {
    public String businessKey() {
        return String.join("|", ns(facilityId), ns(consentArtefactId), ns(visitId), ns(hiType));
    }
    private static String ns(String s) { return s == null ? "" : s; }
}
