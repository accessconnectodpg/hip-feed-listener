package com.hip.feedlistener.fhir.storage.config;


import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "fhir.storage.mongo")
public class MongoStorageProperties {

    @NotBlank
    private String database;

    @NotBlank
    private String collection = "bundles";

    public String getDatabase() { return database; }
    public void setDatabase(String database) { this.database = database; }
    public String getCollection() { return collection; }
    public void setCollection(String collection) { this.collection = collection; }
}
