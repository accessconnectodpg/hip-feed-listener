package com.hip.feedlistener.fhir.hospital;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Bundle.BundleEntryComponent;
import org.hl7.fhir.r4.model.Bundle.BundleType;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Composition;
import org.hl7.fhir.r4.model.Composition.CompositionStatus;
import org.hl7.fhir.r4.model.Composition.DocumentConfidentiality;
import org.hl7.fhir.r4.model.Composition.SectionComponent;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.Meta;
import org.hl7.fhir.r4.model.Reference;

import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.integrator.ImmunizationDTO;
import com.ahi.fhir.model.integrator.ImmunizationRecommendationDTO;
import com.ahi.fhir.model.integrator.ReportContent;

public class ImmunizationRecordHospitalParser {

	static String compUUID = null;
	static String fullUrl = "urn:uuid:";
	
	public static Bundle populateImmunizationRecordBundle(CareContextData dto) {

		//dto.getOrganization().setId("AHI101");
		//dto.getReport().setId("Report123");

		Bundle immunizationRecordBundle = new Bundle();

		// Set logical id of this artifact
		immunizationRecordBundle.setId(dto.getId());

		// Set metadata about the resource - Version Id, Last updated Date, Profile
		Meta meta = immunizationRecordBundle.getMeta();
		meta.setVersionId("6");
		meta.setLastUpdatedElement(new InstantType(dto.getCreatedAt()));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DocumentBundle");

		// Set Confidentiality as defined by affinity domain
		// meta.addSecurity(new
		// Coding("http://terminology.hl7.org/CodeSystem/v3-Confidentiality", "V", "very
		// restricted"));

		// Set version-independent identifier for the Composition
		Identifier identifier = immunizationRecordBundle.getIdentifier();
		identifier.setValue(dto.getId());
		identifier.setSystem("http://hip.in");

		// Set Bundle Type
		immunizationRecordBundle.setType(BundleType.DOCUMENT);

		// Set Time stamp
		immunizationRecordBundle.setTimestampElement(new InstantType(dto.getCreatedAt()));

		// Add resources entries for bundle with Full URL
		List<BundleEntryComponent> listBundleEntries = immunizationRecordBundle.getEntry();

		if (Objects.nonNull(dto)) {
		BundleEntryComponent bundleEntry1 = new BundleEntryComponent();
		compUUID = UUID.randomUUID().toString();
		bundleEntry1.setFullUrl(fullUrl + compUUID);
		bundleEntry1.setResource(populateImmunizationRecordCompositionResource(dto));
		listBundleEntries.add(bundleEntry1);
		}
		
		
		
		 if (Objects.nonNull(dto.getPatient())) {
		BundleEntryComponent bundleEntry2 = new BundleEntryComponent();
		bundleEntry2.setFullUrl(fullUrl + dto.getPatient().getPatientReferenceNumber());
		bundleEntry2.setResource(HospitalResourcePopulator.populatePatientResource(dto.getPatient()));
		listBundleEntries.add(bundleEntry2);
		 }

		 if (Objects.nonNull(dto.getDoctor())) {
		BundleEntryComponent bundleEntry3 = new BundleEntryComponent();
		bundleEntry3.setFullUrl(fullUrl + dto.getDoctor().getId());
		bundleEntry3.setResource(HospitalResourcePopulator.populatePractitionerResource(dto.getDoctor()));
		listBundleEntries.add(bundleEntry3);
		 }
		 
		 if (Objects.nonNull(dto.getOrganization())) {
		BundleEntryComponent bundleEntry4 = new BundleEntryComponent();
		bundleEntry4.setFullUrl(fullUrl + dto.getOrganization().getId());
		bundleEntry4.setResource(HospitalResourcePopulator.populateOrganizationResource(dto.getOrganization()));
		listBundleEntries.add(bundleEntry4);
		 }
		 
		 if (Objects.nonNull(dto)) {
				BundleEntryComponent bundleEntry5 = new BundleEntryComponent();
				bundleEntry5.setFullUrl(fullUrl + dto.getVisitId());
				bundleEntry5.setResource(HospitalResourcePopulator.populateEncounterResource(dto));
				listBundleEntries.add(bundleEntry5);
				 }
		 
		
		
		
		

		if (Objects.nonNull(dto.getImmunizations())) {
			if (dto.getImmunizations().size() > 0) {
				for (ImmunizationDTO obj : dto.getImmunizations()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(HospitalResourcePopulator.populateImmunizationResource(obj));
					listBundleEntries.add(bundleEntry);
				}
			}
		}

		if (Objects.nonNull(dto.getImmunizationRecommendations())) {
			if (dto.getImmunizationRecommendations().size() > 0) {
				for (ImmunizationRecommendationDTO obj : dto.getImmunizationRecommendations()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(HospitalResourcePopulator.populateImmunizationRecommendation(obj));
					listBundleEntries.add(bundleEntry);
				}
			}
		}

		if (Objects.nonNull(dto.getReport().getContents())) {
			if (dto.getReport().getContents().size() > 0) {
				for (ReportContent obj : dto.getReport().getContents()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(HospitalResourcePopulator.populateDocumentReferenceResource(obj, dto.getPatient()));
					listBundleEntries.add(bundleEntry);
				}
			}
		}

		return immunizationRecordBundle;
	}

	// Populate Composition for DischargeSummary
	static Composition populateImmunizationRecordCompositionResource(final CareContextData dto) {
		Composition composition = new Composition();

		// Set logical id of this artifact
		composition.setId(dto.getId());

		// Set metadata about the resource - Version Id, Last updated Date, Profile
		Meta meta = composition.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType(dto.getCreatedAt()));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DischargeSummaryRecord");

		// Set language of the resource content
		composition.setLanguage("en-IN");

		// Set version-independent identifier for the Composition
		Identifier identifier = composition.getIdentifier();
		identifier.setSystem("https://ndhm.in/phr");
		identifier.setValue(dto.getId());

		// Status can be preliminary | final | amended | entered-in-error
		composition.setStatus(CompositionStatus.FINAL);

		// Kind of composition ("Immunization record")
		CodeableConcept type = composition.getType();
		type.addCoding(new Coding("http://snomed.info/sct", "41000179103", "Immunization record"));
		type.setText("Immunization record");

		// Set subject - Who and/or what the composition/DischargeSummary record is
		// about
		composition.setSubject(new Reference().setReference(fullUrl + dto.getPatient().getPatientReferenceNumber())
				.setDisplay("Patient"));
		
		composition.setEncounter(new Reference().setReference(fullUrl + dto.getVisitId()).setDisplay("Encounter"));

		
		// Set Time stamp
		composition.setDateElement(new DateTimeType(dto.getCreatedAt()));

		// Set author - Who and/or what authored the composition/DischargeSummary record
		composition.addAuthor(new Reference().setReference(fullUrl + dto.getDoctor().getId()));

		// Set a Human Readable name/title
		composition.setTitle("Immunization Record");

		// Set confidentiality as defined by affinity domain
		composition.setConfidentiality(DocumentConfidentiality.N);

		// Set Custodian - Organization which maintains the composition
		composition.setCustodian(new Reference().setReference(fullUrl + dto.getOrganization().getId()));
		
		// Composition is broken into sections / DischargeSummary record contains single
		// section to define the relevant
		// medication requests
		// Entry is a reference to data that supports this section

		List<SectionComponent> sectionList = new ArrayList<SectionComponent>();
		

		if (Objects.nonNull(dto.getImmunizations())) {
			if (dto.getImmunizations().size() > 0) {
				for (ImmunizationDTO obj : dto.getImmunizations()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Immunization record");
					section.setCode(
							new CodeableConcept(new Coding())).
					addEntry(
							new Reference().setReference(fullUrl + obj.getId()).setType("Immunization"));
					sectionList.add(section);
				}
			}
		}

		if (Objects.nonNull(dto.getImmunizationRecommendations())) {
			if (dto.getImmunizationRecommendations().size() > 0) {
				for (ImmunizationRecommendationDTO obj : dto.getImmunizationRecommendations()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("ImmunizationRecommendation");
					section.setCode(
							new CodeableConcept(new Coding())).
					addEntry(new Reference().setReference(fullUrl + obj.getId())
							.setType("ImmunizationRecommendation"));
					
					sectionList.add(section);
				}
			}
		}

		if (Objects.nonNull(dto.getReport().getContents())) {
    		if (dto.getReport().getContents().size() > 0) {
    			for (ReportContent obj : dto.getReport().getContents()) {
    				SectionComponent section = new SectionComponent();
    				section.setTitle("Document Reference");
    				section.setCode(new CodeableConcept(
    						new Coding("http://snomed.info/sct", "41000179103", "Immunization record")))
    						.addEntry(new Reference().setReference(fullUrl + obj.getId()));
    				sectionList.add(section);
    			}
    		}
    	}
		

		
        composition.setSection(sectionList);

		return composition;
	}

}
