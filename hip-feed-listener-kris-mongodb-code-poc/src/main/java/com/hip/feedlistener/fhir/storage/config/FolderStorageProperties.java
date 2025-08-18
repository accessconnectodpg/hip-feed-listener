package com.hip.feedlistener.fhir.storage.config;


import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "fhir.storage.folder")
public class FolderStorageProperties {

    @NotBlank
    private String rootPath;

    private String atomicTmpDir = ".tmp";
    private boolean writeChecksum = true;

    public String getRootPath() { return rootPath; }
    public void setRootPath(String rootPath) { this.rootPath = rootPath; }
    public String getAtomicTmpDir() { return atomicTmpDir; }
    public void setAtomicTmpDir(String atomicTmpDir) { this.atomicTmpDir = atomicTmpDir; }
    public boolean isWriteChecksum() { return writeChecksum; }
    public void setWriteChecksum(boolean writeChecksum) { this.writeChecksum = writeChecksum; }
}
