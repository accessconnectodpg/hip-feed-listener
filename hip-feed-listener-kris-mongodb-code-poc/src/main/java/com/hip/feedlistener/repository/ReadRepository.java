package com.hip.feedlistener.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.ahi.fhir.enums.HIType;
import com.hip.feedlistener.entity.Read;


@Repository
public interface ReadRepository extends MongoRepository<Read, String> {
	
	Optional<Read> findByVisitIdAndHiTypeAndFacilityId(String visitId, HIType hiType,String hipId);

}