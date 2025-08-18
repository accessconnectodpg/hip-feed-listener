package com.hip.feedlistener.storage.impl;

import com.ahi.fhir.enums.HIType;
import com.hip.feedlistener.entity.Read;
import com.hip.feedlistener.entity.Write;
import com.hip.feedlistener.repository.ReadRepository;
import com.hip.feedlistener.repository.WriteRepository;
import com.hip.feedlistener.storage.model.BundleContext;
import com.hip.feedlistener.storage.model.BundleQuery;
import com.hip.feedlistener.storage.spi.StorageService;
import com.hip.feedlistener.storage.support.StorageException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

public class MongoStorageServiceAligned implements StorageService {
    private static final Logger log = LoggerFactory.getLogger(MongoStorageServiceAligned.class);

    private final ReadRepository readRepo;
    private final WriteRepository writeRepo;
    private final long maxPayloadBytes;

    public MongoStorageServiceAligned(ReadRepository readRepo, WriteRepository writeRepo, long maxPayloadBytes) {
        this.readRepo = readRepo;
        this.writeRepo = writeRepo;
        this.maxPayloadBytes = maxPayloadBytes;
    }

    @Override
    public void save(BundleContext ctx, String json) {
        int size = json.getBytes(StandardCharsets.UTF_8).length;
        if (size > maxPayloadBytes) {
            throw new StorageException("Payload exceeds maxPayloadBytes: " + size + " > " + maxPayloadBytes);
        }

        boolean consentMode = ctx.consentArtefactId() != null && !ctx.consentArtefactId().isBlank();
        if (consentMode) {
            Optional<Write> opt = writeRepo.findByFacilityIdAndConsentArtefactIdAndHiTypeAndVisitId(
                    ctx.facilityId(), ctx.consentArtefactId(), ctx.hiType(), ctx.visitId()
            );
            Write w = opt.orElseGet(Write::new);
            w.setId(ctx.visitId() + ctx.hiType());
            w.setFacilityId(ctx.facilityId());
            w.setConsentArtefactId(ctx.consentArtefactId());
            w.setVisitId(ctx.visitId());
            w.setHiType(ctx.hiType());
            w.setFhirBundle(json);
            writeRepo.save(w);
            log.info("MongoAligned upserted WRITE facility={} consent={} visit={} hiType={}",
                    ctx.facilityId(), ctx.consentArtefactId(), ctx.visitId(), ctx.hiType());
        } else {
            HIType hiEnum = HIType.valueOf(ctx.hiType());
            Optional<Read> opt = readRepo.findByVisitIdAndHiTypeAndFacilityId(ctx.visitId(), hiEnum, ctx.facilityId());
            Read r = opt.orElseGet(Read::new);
            r.setId(ctx.visitId() + ctx.hiType());
            r.setFacilityId(ctx.facilityId());
            r.setVisitId(ctx.visitId());
            r.setAbhaAddress(ctx.abhaAddress());
            r.setHiType(hiEnum);
            r.setFhirBundle(json);
            readRepo.save(r);
            log.info("MongoAligned upserted READ facility={} visit={} hiType={}",
                    ctx.facilityId(), ctx.visitId(), ctx.hiType());
        }
    }

    @Override
    public Optional<String> read(BundleQuery q) {
        boolean consentMode = q.consentArtefactId() != null && !q.consentArtefactId().isBlank();
        if (consentMode) {
            return writeRepo.findByFacilityIdAndConsentArtefactIdAndHiTypeAndVisitId(
                    q.facilityId(), q.consentArtefactId(), q.hiType(), q.visitId()
            ).map(Write::getFhirBundle);
        } else {
            HIType hiEnum = HIType.valueOf(q.hiType());
            return readRepo.findByVisitIdAndHiTypeAndFacilityId(q.visitId(), hiEnum, q.facilityId())
                    .map(Read::getFhirBundle);
        }
    }

    @Override
    public void delete(BundleQuery q) {
        boolean consentMode = q.consentArtefactId() != null && !q.consentArtefactId().isBlank();
        if (consentMode) {
            writeRepo.deleteByFacilityIdAndConsentArtefactId(q.facilityId(), q.consentArtefactId());
            log.info("MongoAligned deleted WRITE entries facility={} consent={}",
                    q.facilityId(), q.consentArtefactId());
        } else {
            HIType hiEnum = HIType.valueOf(q.hiType());
            readRepo.findByVisitIdAndHiTypeAndFacilityId(q.visitId(), hiEnum, q.facilityId())
                    .ifPresent(r -> {
                        readRepo.deleteById(r.getId());
                        log.info("MongoAligned deleted READ id={} visit={}", r.getId(), q.visitId());
                    });
        }
    }
}
