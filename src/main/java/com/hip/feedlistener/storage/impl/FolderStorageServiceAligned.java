package com.hip.feedlistener.storage.impl;

import com.hip.feedlistener.storage.model.BundleContext;
import com.hip.feedlistener.storage.model.BundleQuery;
import com.hip.feedlistener.storage.spi.StorageService;
import com.hip.feedlistener.storage.support.StorageException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Optional;
import java.util.UUID;

import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;

public class FolderStorageServiceAligned implements StorageService {
    private static final Logger log = LoggerFactory.getLogger(FolderStorageServiceAligned.class);

    private final Path hipRoot;       // fhir_root_path
    private final Path hiuRoot;       // hiu_fhir_root_path
    private final String hiuReadDir;  // HIU_READ_DIRECTORY

    public FolderStorageServiceAligned(String hipRootPath, String hiuRootPath, String hiuReadDir) {
        this.hipRoot = Paths.get(hipRootPath);
        this.hiuRoot = Paths.get(hiuRootPath);
        this.hiuReadDir = hiuReadDir;
    }

    @Override
    public void save(BundleContext ctx, String json) {
        boolean consentMode = ctx.consentArtefactId() != null && !ctx.consentArtefactId().isBlank();
        Path finalPath = consentMode
                ? hiuRoot.resolve(Paths.get(hiuReadDir,
                        sanitize(ctx.facilityId()),
                        sanitize(ctx.consentArtefactId()),
                        sanitize(ctx.hiType()),
                        sanitize(ctx.visitId()) + ".json"))
                : hipRoot.resolve(Paths.get(
                        sanitize(ctx.facilityId()),
                        sanitize(ctx.abhaAddress() == null ? "_" : ctx.abhaAddress()),
                        sanitize(ctx.visitId()),
                        sanitize(ctx.hiType()),
                        sanitize(ctx.visitId()) + ".json"));

        writeAtomic(finalPath, json);
        log.info("FolderStorageAligned saved: {}", finalPath);
    }

    @Override
    public Optional<String> read(BundleQuery q) {
        boolean consentMode = q.consentArtefactId() != null && !q.consentArtefactId().isBlank();
        Path p = consentMode
                ? hiuRoot.resolve(Paths.get(hiuReadDir,
                        sanitize(q.facilityId()),
                        sanitize(q.consentArtefactId()),
                        sanitize(q.hiType()),
                        sanitize(q.visitId()) + ".json"))
                : hipRoot.resolve(Paths.get(
                        sanitize(q.facilityId()),
                        sanitize(q.abhaAddress() == null ? "_" : q.abhaAddress()),
                        sanitize(q.visitId()),
                        sanitize(q.hiType()),
                        sanitize(q.visitId()) + ".json"));

        if (!Files.exists(p)) return Optional.empty();
        try {
            return Optional.of(Files.readString(p, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new StorageException("Folder read failed: " + p, e);
        }
    }

    @Override
    public void delete(BundleQuery q) {
        boolean consentMode = q.consentArtefactId() != null && !q.consentArtefactId().isBlank();
        Path baseDir = consentMode
                ? hiuRoot.resolve(Paths.get(hiuReadDir,
                        sanitize(q.facilityId()),
                        sanitize(q.consentArtefactId())))
                : hipRoot.resolve(Paths.get(
                        sanitize(q.facilityId()),
                        sanitize(q.abhaAddress() == null ? "_" : q.abhaAddress()),
                        sanitize(q.visitId())));

        try {
            if (Files.exists(baseDir)) deleteRecursive(baseDir);
            log.info("FolderStorageAligned deleted: {}", baseDir);
        } catch (IOException e) {
            throw new StorageException("Folder delete failed: " + baseDir, e);
        }
    }

    private static String sanitize(String s) {
        return (s == null || s.isBlank()) ? "_" : s.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private static void writeAtomic(Path finalPath, String json) {
        try {
            Files.createDirectories(finalPath.getParent());
            Path tmp = finalPath.getParent().resolve(".tmp_" + UUID.randomUUID() + ".tmp");
            Files.writeString(tmp, json, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
            Files.move(tmp, finalPath, ATOMIC_MOVE);
        } catch (IOException e) {
            throw new StorageException("Folder save failed: " + finalPath, e);
        }
    }

    private static void deleteRecursive(Path path) throws IOException {
        if (Files.isDirectory(path)) {
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(path)) {
                for (Path sp : ds) deleteRecursive(sp);
            }
        }
        Files.deleteIfExists(path);
    }
}
