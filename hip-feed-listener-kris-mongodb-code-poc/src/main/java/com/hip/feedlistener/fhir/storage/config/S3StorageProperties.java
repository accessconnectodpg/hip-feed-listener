package com.hip.feedlistener.fhir.storage.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "fhir.storage.s3")
public class S3StorageProperties {
    private String bucket;
    private String basePrefix = "env/dev";

    public String getBucket() { return bucket; }
    public void setBucket(String bucket) { this.bucket = bucket; }
    public String getBasePrefix() { return basePrefix; }
    public void setBasePrefix(String basePrefix) { this.basePrefix = basePrefix; }
}
