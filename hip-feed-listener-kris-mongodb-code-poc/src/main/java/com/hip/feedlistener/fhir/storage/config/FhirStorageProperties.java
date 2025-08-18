package com.hip.feedlistener.fhir.storage.config;


import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "fhir.storage")
public class FhirStorageProperties {

    public enum Backend { folder, mongo, s3 }

    @NotNull
    private Backend backend = Backend.folder;

    private String fhirVersion = "R4";
    private boolean validate = false;

    /** Guard for Mongo BSON limit (16MB). Keep comfortably below. */
    private long maxPayloadBytes = 8 * 1024 * 1024;

    public Backend getBackend() { return backend; }
    public void setBackend(Backend backend) { this.backend = backend; }

    public String getFhirVersion() { return fhirVersion; }
    public void setFhirVersion(String fhirVersion) { this.fhirVersion = fhirVersion; }

    public boolean isValidate() { return validate; }
    public void setValidate(boolean validate) { this.validate = validate; }

    public long getMaxPayloadBytes() { return maxPayloadBytes; }
    public void setMaxPayloadBytes(long maxPayloadBytes) { this.maxPayloadBytes = maxPayloadBytes; }
}
