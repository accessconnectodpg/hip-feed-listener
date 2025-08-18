package com.hip.feedlistener.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.ahi.fhir.enums.HIType;
import com.hip.feedlistener.entity.Write;

@Repository
public interface WriteRepository extends MongoRepository<Write,String>{
	

	    void deleteByFacilityIdAndConsentArtefactId(String facilityId, String consentArtefactId);
	    
	    Optional<Write> findByFacilityIdAndConsentArtefactIdAndHiTypeAndVisitId(
	            String facilityId,
	            String consentArtefactId,
	            String hiType,
	            String visitId
	        );
	
	

}
