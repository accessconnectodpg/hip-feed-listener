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
import org.hl7.fhir.r4.model.Narrative;
import org.hl7.fhir.r4.model.Narrative.NarrativeStatus;
import org.hl7.fhir.r4.model.Reference;

import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.integrator.PrescriptionDTO;
import com.ahi.fhir.model.integrator.ReportContent;


public class PrescriptionHospitalParser {

	static String compUUID = null;
	static String fullUrl = "urn:uuid:";

	public static Bundle populatePrescriptionBundle(CareContextData dto) {

		// String fullUrl="https://ahiresearch.in/";

		Bundle prescriptionBundle = new Bundle();

		// Set logical id of this artifact
		prescriptionBundle.setId(dto.getVisitId());

		// Set metadata about the resource - Version Id, Last updated Date, Profile
		Meta meta = prescriptionBundle.getMeta();
		meta.setVersionId("3");
		meta.setLastUpdatedElement(new InstantType(dto.getCreatedAt()));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DocumentBundle");

		// Set Confidentiality as defined by affinity domain
		// meta.addSecurity(new
		// Coding("http://terminology.hl7.org/CodeSystem/v3-Confidentiality", "V", "very
		// restricted"));

		// Set version-independent identifier for the Composition
		Identifier identifier = prescriptionBundle.getIdentifier();
		identifier.setValue(dto.getVisitId());
		identifier.setSystem("http://hip.in");

		// Set Bundle Type
		prescriptionBundle.setType(BundleType.DOCUMENT);

		// Set Time stamp
		prescriptionBundle.setTimestampElement(new InstantType(dto.getCreatedAt()));

		// Add resources entries for bundle with Full URL
		List<BundleEntryComponent> listBundleEntries = prescriptionBundle.getEntry();

		if (Objects.nonNull(dto)) {
		BundleEntryComponent bundleEntry1 = new BundleEntryComponent();
		compUUID = UUID.randomUUID().toString();
		bundleEntry1.setFullUrl(fullUrl + compUUID);
		bundleEntry1.setResource(populatePrescriptionCompositionResource(dto));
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

		if (Objects.nonNull(dto)) {
		BundleEntryComponent bundleEntry4 = new BundleEntryComponent();
		bundleEntry4.setFullUrl(fullUrl + dto.getVisitId());
		bundleEntry4.setResource(HospitalResourcePopulator.populateEncounterResource(dto));
		listBundleEntries.add(bundleEntry4);
		}

		if (Objects.nonNull(dto.getOrganization())) {
		BundleEntryComponent bundleEntry5 = new BundleEntryComponent();
		bundleEntry5.setFullUrl(fullUrl + dto.getOrganization().getId());
		bundleEntry5.setResource(HospitalResourcePopulator.populateOrganizationResource(dto.getOrganization()));
		listBundleEntries.add(bundleEntry5);
		
		}


		if (Objects.nonNull(dto.getPrescriptions())) {
			if (dto.getPrescriptions().size() > 0) {
				for (PrescriptionDTO obj : dto.getPrescriptions()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(HospitalResourcePopulator.populateMedicationRequestResource(obj
							,dto.getChiefComplaints().get(0).getCode().getDisplay()));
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
							.setResource(HospitalResourcePopulator.populateBinaryResource(obj, dto.getPatient()));
					listBundleEntries.add(bundleEntry);
				}
			}
		}

		return prescriptionBundle;
	}

	// Populate Composition for Prescription
	static Composition populatePrescriptionCompositionResource(final CareContextData dto) {
		Composition composition = new Composition();

		// Set logical id of this artifact
		composition.setId(compUUID);

		// Set metadata about the resource - Version Id, Last updated Date, Profile
		Meta meta = composition.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType(dto.getCreatedAt()));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/PrescriptionRecord");

		// Set language of the resource content
		composition.setLanguage("en-IN");

		// Plain text representation of the concept
		Narrative text = composition.getText();
		text.setStatus((NarrativeStatus.GENERATED));
		text.setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\">Prescription report</div>");

		// Set version-independent identifier for the Composition
		Identifier identifier = composition.getIdentifier();
		identifier.setSystem("https://ndhm.in/phr");
		identifier.setValue(dto.getId());

		// Status can be preliminary | final | amended | entered-in-error
		composition.setStatus(CompositionStatus.FINAL);

		// Kind of composition ("Prescription record ")
		composition
				.setType(new CodeableConcept(new Coding("http://snomed.info/sct", "440545006", "Prescription record"))
						.setText("Prescription record"));

		// Set subject - Who and/or what the composition/DischargeSummary record is
		// about
		composition.setSubject(new Reference().setReference(fullUrl + dto.getPatient().getPatientReferenceNumber())
				.setDisplay("Patient"));

		// Set Context of the Composition
		composition.setEncounter(new Reference().setReference(fullUrl + dto.getVisitId()).setDisplay("Encounter"));

		// Set Time stamp
		composition.setDateElement(new DateTimeType(dto.getCreatedAt()));

		// Set author - Who and/or what authored the composition/DischargeSummary record
		composition
				.addAuthor(new Reference().setReference(fullUrl + dto.getDoctor().getId()).setDisplay("Practitioner"));

		// Set a Human Readable name/title
		composition.setTitle("Prescription record");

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
		section.setTitle("Prescription record");
		section.setCode(new CodeableConcept(new Coding("http://snomed.info/sct", "440545006", "Prescription record")));*/

		if (Objects.nonNull(dto.getPrescriptions())) {
			if (dto.getPrescriptions().size() > 0) {
				for (PrescriptionDTO obj : dto.getPrescriptions()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("MedicationRequest");
					//section.setCode(new CodeableConcept(new Coding("http://snomed.info/sct", "440545006", "Prescription record")));
					section.addEntry(new Reference().setReference(fullUrl + obj.getId()).setType("MedicationRequest"));
					 sectionList.add(section);
				}
			}
		}

		if (Objects.nonNull(dto.getReport().getContents())) {
			if (dto.getReport().getContents().size() > 0) {
				for (ReportContent obj : dto.getReport().getContents()) {
					//section.addEntry(new Reference().setReference(fullUrl + obj.getId()).setType("Binary"));
					SectionComponent section = new SectionComponent();
					section.setTitle(obj.getTitle());
					section
							.addEntry(new Reference().setReference(fullUrl + obj.getId()).setType("Binary"));
					 sectionList.add(section);
				}
			}
		}

		 composition.setSection(sectionList);
		//composition.addSection(section);

		return composition;
	}

}