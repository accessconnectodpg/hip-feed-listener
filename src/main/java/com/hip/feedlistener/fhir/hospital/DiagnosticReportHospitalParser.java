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
import com.ahi.fhir.model.integrator.DiagnosticReportDTO;
import com.ahi.fhir.model.integrator.MediaDTO;
import com.ahi.fhir.model.integrator.ObservationDTO;
import com.ahi.fhir.model.integrator.ReportContent;

public class DiagnosticReportHospitalParser {

	static String compUUID = null;
	static String fullUrl = "urn:uuid:";

	public static Bundle populateDiagnosticReportBundle(CareContextData dto) {

		// dummy URL
		// String fullUrl = "https://ahiresearch.in/";

		Bundle diagnosticReportBundle = new Bundle();

		// Set logical id of this artifact
		diagnosticReportBundle.setId(dto.getVisitId());

		// Set metadata about the resource - Version Id, Last updated Date, Profile
		Meta meta = diagnosticReportBundle.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType(dto.getStartDate()));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DocumentBundle");

		// Set Confidentiality as defined by affinity domain
		// meta.addSecurity(new
		// Coding("http://terminology.hl7.org/CodeSystem/v3-Confidentiality", "V", "very
		// restricted"));

		// Set version-independent identifier for the Composition
		Identifier identifier = diagnosticReportBundle.getIdentifier();
		identifier.setValue(dto.getVisitId());
		identifier.setSystem("http://hip.in");

		// Set Bundle Type
		diagnosticReportBundle.setType(BundleType.DOCUMENT);

		// Set Time stamp
		diagnosticReportBundle.setTimestampElement(new InstantType(dto.getStartDate()));

		// Add resources entries for bundle with Full URL
		List<BundleEntryComponent> listBundleEntries = diagnosticReportBundle.getEntry();

		 if (Objects.nonNull(dto)) {
		BundleEntryComponent bundleEntry1 = new BundleEntryComponent();
		compUUID = UUID.randomUUID().toString();
		bundleEntry1.setFullUrl(fullUrl + compUUID);
		bundleEntry1.setResource(populateDiagnosticReportCompositionResource(dto));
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

		/*
		 * BundleEntryComponent bundleEntry5 = new BundleEntryComponent();
		 * //bundleEntry.setFullUrl(fullUrl + "Media/" + obj.getId());
		 * bundleEntry5.setFullUrl(fullUrl + "Media/Media-01");
		 * bundleEntry5.setResource(HospitalResourcePopulator.populateMediaResource());
		 */

		
		
		
		
		// listBundleEntries.add(bundleEntry5);

		if (Objects.nonNull(dto.getDiagnosticReports())) {
			if (dto.getDiagnosticReports().size() > 0) {
				for (DiagnosticReportDTO obj : dto.getDiagnosticReports()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(HospitalResourcePopulator.populateDiagonosticReportResource(obj));
					listBundleEntries.add(bundleEntry);
				}
			}
		}

		if (Objects.nonNull(dto.getObservations())) {
			if (dto.getObservations().size() > 0) {
				for (ObservationDTO obj : dto.getObservations()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(HospitalResourcePopulator.populateObservationResource(obj));
					listBundleEntries.add(bundleEntry);
				}
			}
		}

		if (Objects.nonNull(dto.getMedia())) {
			if (dto.getMedia().size() > 0) {
				for (MediaDTO obj : dto.getMedia()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					// bundleEntry.setFullUrl(fullUrl + "Media/" + obj.getId());
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					// bundleEntry.setResource(HospitalResourcePopulator.populateMediaResource(obj));
					listBundleEntries.add(bundleEntry);
				}
			}
		}

		if (Objects.nonNull(dto.getReport().getContents())) {
			if (dto.getReport().getContents().size() > 0) {
				for (ReportContent obj : dto.getReport().getContents()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry
							.setResource(HospitalResourcePopulator.populateDocumentReferenceResource(obj, dto.getPatient()));
					listBundleEntries.add(bundleEntry);
				}
			}
		}

		return diagnosticReportBundle;
	}

	// Populate Composition for Diagnostic Report
	static Composition populateDiagnosticReportCompositionResource(final CareContextData dto) {
		Composition composition = new Composition();

		// Set logical id of this artifact
		composition.setId(compUUID);

		// Set metadata about the resource - Version Id, Last updated Date, Profile
		Meta meta = composition.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType(dto.getCreatedAt()));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DiagnosticReportRecord");

		// Set language of the resource content
		composition.setLanguage("en-IN");

		// Set version-independent identifier for the Composition
		Identifier identifier = composition.getIdentifier();
		identifier.setSystem("https://ndhm.in/phr");
		identifier.setValue(dto.getId());

		// Status can be preliminary | final | amended | entered-in-error
		composition.setStatus(CompositionStatus.FINAL);

		// Kind of composition ("Diagnostic studies report")
		CodeableConcept type = composition.getType();
		type.addCoding(new Coding("http://snomed.info/sct", "721981007", "Diagnostic studies report"));
		type.setText("Diagnostic Report- Lab");

		// Set subject - Who and/or what the composition/DischargeSummary record is
		// about
		composition.setSubject(new Reference().setReference(fullUrl + dto.getPatient().getPatientReferenceNumber())
				.setDisplay("Patient"));

		// Set Time stamp
		composition.setDateElement(new DateTimeType(dto.getCreatedAt()));

		// Set author - Who and/or what authored the composition/Diagnostic Report
		// record
		composition.addAuthor(new Reference().setReference(fullUrl + dto.getDoctor().getId()));

		// Set a Human Readable name/title
		composition.setTitle("Diagnostic Report- Lab");

		// Set confidentiality as defined by affinity domain
		composition.setConfidentiality(DocumentConfidentiality.N);

		// Set Custodian - Organization which maintains the composition
		composition.setCustodian(new Reference().setReference(fullUrl + dto.getOrganization().getId()));

		// Composition is broken into sections / DischargeSummary record contains single
		// section to define the relevant
		// medication requests
		// Entry is a reference to data that supports this section

		 List<SectionComponent> sectionList = new ArrayList<SectionComponent>();

		/*SectionComponent section = new SectionComponent();
		section.setTitle("Lab Reports");
		section.setCode(
				new CodeableConcept(new Coding("http://snomed.info/sct", "4321000179101", "Hematology report")));*/
		
		
		if (Objects.nonNull(dto.getDiagnosticReports())) {
			if (dto.getDiagnosticReports().size() > 0) {
				for (DiagnosticReportDTO obj : dto.getDiagnosticReports()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Investigations: " + obj.getCode().getText());
					section.setCode(new CodeableConcept(new Coding())).addEntry(
							new Reference().setReference(fullUrl + obj.getId()).setDisplay(obj.getCode().getText()));
					sectionList.add(section);
				}
			}
		}

		/*if (Objects.nonNull(dto.getDiagnosticReports())) {
			if (dto.getDiagnosticReports().size() > 0) {
				for (DiagnosticReportDTO obj : dto.getDiagnosticReports()) {
					section.setTitle("DiagnosticReport: " + obj.getCode().getText());
					section.addEntry(new Reference().setReference(fullUrl + obj.getId()).setType("DiagnosticReport")
							.setDisplay("DiagnosticReport: "+obj.getCode().getText()));
				}
			}
		}*/
		
		
        if (Objects.nonNull(dto.getDiagnosticReports())) {
		
			
			if (dto.getDiagnosticReports().size() > 0) {
				for (DiagnosticReportDTO obj : dto.getDiagnosticReports()) {
					for(String objObv: obj.getResults()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Investigation Results: ");
					section.setCode(new CodeableConcept(new Coding())).addEntry(
							new Reference().setReference(fullUrl + objObv));
					sectionList.add(section);
					}
				}
			}
		}

        
        
        if (Objects.nonNull(dto.getReport().getContents())) {
    		if (dto.getReport().getContents().size() > 0) {
    			for (ReportContent obj : dto.getReport().getContents()) {
    				SectionComponent section = new SectionComponent();
    				section.setTitle("Document Reference");
    				section.setCode(new CodeableConcept(
    						new Coding("http://snomed.info/sct", "721981007", "Diagnostic studies report")))
    						.addEntry(new Reference().setReference(fullUrl + obj.getId()));
    				sectionList.add(section);
    			}
    		}
    	}
		

		
        composition.setSection(sectionList);
    	return composition;
	}

}