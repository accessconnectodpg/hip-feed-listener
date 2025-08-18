package com.hip.feedlistener.storage.support;

public enum Backend {
    FOLDER, MONGO, S3;

    public static Backend fromLegacy(String val) {
        if (val == null) return FOLDER;
        String v = val.trim().toLowerCase();
        return switch (v) {
            case "mongodb" -> MONGO;
            case "s3"      -> S3;
            default        -> FOLDER;
        };
    }
}
