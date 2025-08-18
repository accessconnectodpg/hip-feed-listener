package com.hip.feedlistener.storage.support;

import com.hip.feedlistener.repository.ReadRepository;
import com.hip.feedlistener.repository.WriteRepository;
import com.hip.feedlistener.storage.impl.FolderStorageServiceAligned;
import com.hip.feedlistener.storage.impl.MongoStorageServiceAligned;
import com.hip.feedlistener.storage.impl.S3StorageService;
import com.hip.feedlistener.storage.spi.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StorageConfigurationAligned {
    private static final Logger log = LoggerFactory.getLogger(StorageConfigurationAligned.class);

    @Value("${read_write_param:folder}")
    private String readWriteParam;

    @Value("${fhir_root_path:/var/app/fhir}")
    private String hipRootPath;

    @Value("${hiu_fhir_root_path:/var/app/hiu}")
    private String hiuRootPath;

    @Value("${HIU_READ_DIRECTORY:HIU_READ}")
    private String hiuReadDir;

    @Value("${fhir.storage.maxPayloadBytes:8000000}")
    private long maxPayloadBytes;

    @Bean
    public StorageService storageService(ReadRepository readRepository,
                                         WriteRepository writeRepository) {
        Backend backend = Backend.fromLegacy(readWriteParam);
        log.info("Selecting storage backend={} (read_write_param={})", backend, readWriteParam);

        return switch (backend) {
            case FOLDER -> new FolderStorageServiceAligned(hipRootPath, hiuRootPath, hiuReadDir);
            case MONGO  -> new MongoStorageServiceAligned(readRepository, writeRepository, maxPayloadBytes);
           // case S3     -> new S3StorageService();
        };
    }
}
