package com.hip.feedlistener.fhir.parser;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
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
import org.hl7.fhir.r4.model.ContactPoint.ContactPointSystem;
import org.hl7.fhir.r4.model.ContactPoint.ContactPointUse;
import org.hl7.fhir.r4.model.Enumerations.AdministrativeGender;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.Meta;
import org.hl7.fhir.r4.model.Narrative;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Narrative.NarrativeStatus;
import org.hl7.fhir.r4.model.Reference;

import com.hip.feedlistener.model.CareContextData;



public class DischargeSummarParser {

	public Bundle parse(CareContextData dto) {
		dto.setId(UUID.randomUUID().toString());
		return populateDischargeSummaryBundle(dto);

	}

	private Bundle populateDischargeSummaryBundle(CareContextData dto) {
		Bundle dischargeSummaryBundle = new Bundle();

		// Set logical id of this artifact
		dischargeSummaryBundle.setId(dto.getId());

		// Set metadata about the resource - Version Id, Lastupdated Date, Profile
		Meta meta = dischargeSummaryBundle.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType(new Date()));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DocumentBundle");

		// Set Confidentiality as defined by affinity domain
		meta.addSecurity(
				new Coding("http://terminology.hl7.org/CodeSystem/v3-Confidentiality", "V", "very restricted"));

		// Set version-independent identifier for the Composition
		Identifier identifier = dischargeSummaryBundle.getIdentifier();
		identifier.setValue(dto.getId());
		identifier.setSystem("http://hip.in");

		// Set Bundle Type
		dischargeSummaryBundle.setType(BundleType.DOCUMENT);

		// Set Timestamp
		dischargeSummaryBundle.setTimestampElement(new InstantType(dto.getTimestamp()));

		// Add resources entries for bundle with Full URL
		List<BundleEntryComponent> listBundleEntries = dischargeSummaryBundle.getEntry();

		for (Resource resource : dto.getEntry()) {
			BundleEntryComponent bundleEntry = new BundleEntryComponent();
			switch (resource.getResourceType()) {
			case Composition:

				bundleEntry.setFullUrl(resource.getResourceType() + "/" + resource.getId());
				bundleEntry.setResource(populateDischargeSummaryCompositionResource(resource));
				listBundleEntries.add(bundleEntry);
				break;
			case Patient:
				bundleEntry.setFullUrl(resource.getResourceType() + "/" + resource.getId());
				bundleEntry.setResource(populatePatientResource(resource));
				listBundleEntries.add(bundleEntry);
				break;

			}

		}
		/*
		 * BundleEntryComponent bundleEntry1 = new BundleEntryComponent();
		 * bundleEntry1.setFullUrl("Composition/Composition-01");
		 * bundleEntry1.setResource(populateDischargeSummaryCompositionResource());
		 * 
		 * BundleEntryComponent bundleEntry2 = new BundleEntryComponent();
		 * bundleEntry2.setFullUrl("Practitioner/Practitioner-01");
		 * bundleEntry2.setResource(ResourcePopulator.populatePractitionerResource());
		 * 
		 * BundleEntryComponent bundleEntry3 = new BundleEntryComponent();
		 * bundleEntry3.setFullUrl("Organization/Organization-01");
		 * bundleEntry3.setResource(ResourcePopulator.populateOrganizationResource());
		 * 
		 * BundleEntryComponent bundleEntry4 = new BundleEntryComponent();
		 * bundleEntry4.setFullUrl("Organization/Organization-02");
		 * bundleEntry4.setResource(ResourcePopulator.populateSecondOrganizationResource
		 * ());
		 * 
		 * BundleEntryComponent bundleEntry5 = new BundleEntryComponent();
		 * bundleEntry5.setFullUrl("Patient/Patient-01");
		 * bundleEntry5.setResource(ResourcePopulator.populatePatientResource());
		 * 
		 * BundleEntryComponent bundleEntry6 = new BundleEntryComponent();
		 * bundleEntry6.setFullUrl("Encounter/Encounter-01");
		 * bundleEntry6.setResource(ResourcePopulator.populateEncounterResource());
		 * 
		 * BundleEntryComponent bundleEntry7 = new BundleEntryComponent();
		 * bundleEntry7.setFullUrl("Appointment/Appointment-01");
		 * bundleEntry7.setResource(ResourcePopulator.populateAppointmentResource());
		 * 
		 * BundleEntryComponent bundleEntry8 = new BundleEntryComponent();
		 * bundleEntry8.setFullUrl("Condition/Condition-01");
		 * bundleEntry8.setResource(ResourcePopulator.populateConditionResource());
		 * 
		 * BundleEntryComponent bundleEntry9 = new BundleEntryComponent();
		 * bundleEntry9.setFullUrl("Condition/Condition-02");
		 * bundleEntry9.setResource(ResourcePopulator.populateSecondConditionResource())
		 * ;
		 * 
		 * BundleEntryComponent bundleEntry10 = new BundleEntryComponent();
		 * bundleEntry10.setFullUrl("DiagnosticReport/DiagnosticReport-01");
		 * bundleEntry10.setResource(ResourcePopulator.
		 * populateDiagonosticReportLabResource());
		 * 
		 * BundleEntryComponent bundleEntry11 = new BundleEntryComponent();
		 * bundleEntry11.setFullUrl("Observation/Observation-cholesterol");
		 * bundleEntry11.setResource(ResourcePopulator.
		 * populateCholesterolObservationResource());
		 * 
		 * BundleEntryComponent bundleEntry12 = new BundleEntryComponent();
		 * bundleEntry12.setFullUrl("Observation/Observation-triglyceride");
		 * bundleEntry12.setResource(ResourcePopulator.
		 * populateTriglycerideObservationResource());
		 * 
		 * BundleEntryComponent bundleEntry13 = new BundleEntryComponent();
		 * bundleEntry13.setFullUrl("Procedure/Procedure-01");
		 * bundleEntry13.setResource(ResourcePopulator.populateProcedureResource());
		 * 
		 * BundleEntryComponent bundleEntry14 = new BundleEntryComponent();
		 * bundleEntry14.setFullUrl("Procedure/Procedure-02");
		 * bundleEntry14.setResource(ResourcePopulator.populateSecondProcedureResource()
		 * );
		 * 
		 * BundleEntryComponent bundleEntry15 = new BundleEntryComponent();
		 * bundleEntry15.setFullUrl("MedicationRequest/MedicationRequest-01");
		 * bundleEntry15.setResource(ResourcePopulator.populateMedicationRequestResource
		 * ());
		 * 
		 * BundleEntryComponent bundleEntry16 = new BundleEntryComponent();
		 * bundleEntry16.setFullUrl("CarePlan/CarePlan-01");
		 * bundleEntry16.setResource(ResourcePopulator.populateCarePlanResource());
		 * 
		 * BundleEntryComponent bundleEntry17 = new BundleEntryComponent();
		 * bundleEntry17.setFullUrl("DocumentReference/DocumentReference-01");
		 * bundleEntry17.setResource(ResourcePopulator.populateDocumentReferenceResource
		 * ());
		 * 
		 * listBundleEntries.add(bundleEntry1); listBundleEntries.add(bundleEntry2);
		 * listBundleEntries.add(bundleEntry3); listBundleEntries.add(bundleEntry4);
		 * listBundleEntries.add(bundleEntry5); listBundleEntries.add(bundleEntry6);
		 * listBundleEntries.add(bundleEntry7); listBundleEntries.add(bundleEntry8);
		 * listBundleEntries.add(bundleEntry9); listBundleEntries.add(bundleEntry10);
		 * listBundleEntries.add(bundleEntry11); listBundleEntries.add(bundleEntry12);
		 * listBundleEntries.add(bundleEntry13); listBundleEntries.add(bundleEntry14);
		 * listBundleEntries.add(bundleEntry15); listBundleEntries.add(bundleEntry16);
		 * listBundleEntries.add(bundleEntry17);
		 */
		return dischargeSummaryBundle;
	}
	
	public static Patient populatePatientResource(Resource resource) {
		Patient patient = new Patient();
		patient.setId(resource.getId());
		patient.getMeta().setVersionId("1").setLastUpdatedElement(new InstantType(resource.getDate()))
				.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/Patient");
		patient.getText().setStatus(NarrativeStatus.GENERATED)
				.setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\">ABC, 41 year, Male</div>");
		patient.addIdentifier()
				.setType(new CodeableConcept(
						new Coding("http://terminology.hl7.org/CodeSystem/v2-0203", resource.getType()!= null?resource.getType().getCoding().get(0).code : "",
								resource.getType()!= null?resource.getType().getCoding().get(0).display : "")))
				.setSystem("https://ndhm.in/SwasthID").setValue(resource.getIdentifier()!=null?resource.getIdentifier().getValue():"");
		patient.addName().setText(resource.getName().text);
		patient.addTelecom().setSystem(ContactPointSystem.PHONE).setValue("+919818512600").setUse(ContactPointUse.HOME);
		patient.setGender(AdministrativeGender.MALE).setBirthDateElement(new DateType("1981-01-12"));
		return patient;
	}

	static Composition populateDischargeSummaryCompositionResource(Resource resource) {
		Composition composition = new Composition();

		// Set logical id of this artifact
		composition.setId(resource.getId());

		// Set metadata about the resource - Version Id, Lastupdated Date, Profile
		Meta meta = composition.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType(resource.getDate()));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DischargeSummaryRecord");

		// Set language of the resource content
		composition.setLanguage("en-IN");

		// Plain text representation of the concept
		Narrative text = composition.getText();
		text.setStatus((NarrativeStatus.GENERATED));
		text.setDivAsString(
				"<div xmlns=\"http://www.w3.org/1999/xhtml\"><h4>Narrative with Details</h4><p>This is a Discharge Summary record for Patient ABC. Generated Summary: id: 1; Medical Record Number = 1234 (System : {https://healthid.ndhm.gov.in}); active; ABC ; ph: +919818512600(HOME); gender: male; birthDate: 1981-01-12</p></div>");

		// Set version-independent identifier for the Composition
		Identifier identifier = composition.getIdentifier();
		identifier.setSystem("https://ndhm.in/phr");
		identifier.setValue(resource.getIdentifier().getValue());

		// Status can be preliminary | final | amended | entered-in-error
		composition.setStatus(CompositionStatus.FINAL);

		// Kind of composition ("Discharge summary")
		CodeableConcept type = composition.getType();
		type.addCoding(new Coding("http://snomed.info/sct", "373942005", "Discharge summary"));
		type.setText("Discharge Summary");

		// Set subject - Who and/or what the composition/DischargeSummary record is
		// about
		composition.setSubject(new Reference().setReference("Patient/Patient-01"));

		// Set Context of the Composition
		composition.setEncounter(new Reference().setReference("Encounter/Encounter-01"));

		// Set Timestamp
		composition.setDateElement(new DateTimeType("2017-05-27T11:46:09+05:30"));

		// Set author - Who and/or what authored the composition/DischargeSummary record
		composition.addAuthor(new Reference().setReference("Practitioner/Practitioner-01"));

		// Set a Human Readable name/title
		composition.setTitle("Discharge summary");

		// Set confidentiality as defined by affinity domain
		composition.setConfidentiality(DocumentConfidentiality.N);

		// Set Custodian - Organization which maintains the composition
		composition.setCustodian(new Reference().setReference("Organization/Organization-01"));

		// Composition is broken into sections / DischargeSummary record contains single
		// section to define the relevant medication requests
		// Entry is a reference to data that supports this section
		SectionComponent section1 = new SectionComponent();
		section1.setTitle("Chief complaints");
		section1.setCode(
				new CodeableConcept(new Coding("http://snomed.info/sct", "422843007", "Chief complaint section")))
				.addEntry(new Reference().setReference("Condition/Condition-02"));

		SectionComponent section2 = new SectionComponent();
		section2.setTitle("Medical History");
		section2.setCode(
				new CodeableConcept(new Coding("http://snomed.info/sct", "371529009", "History and physical report")))
				.addEntry(new Reference().setReference("Procedure/Procedure-01"))
				.addEntry(new Reference().setReference("Condition/Condition-01"));

		SectionComponent section3 = new SectionComponent();
		section3.setTitle("Investigations");
		section3.setCode(
				new CodeableConcept(new Coding("http://snomed.info/sct", "721981007", "Diagnostic studies report")))
				.addEntry(new Reference().setReference("DiagnosticReport/DiagnosticReport-01"));

		SectionComponent section4 = new SectionComponent();
		section4.setTitle("Procedures");
		section4.setCode(
				new CodeableConcept(new Coding("http://snomed.info/sct", "371525003", "Clinical procedure report")))
				.addEntry(new Reference().setReference("Procedure/Procedure-02"));

		SectionComponent section5 = new SectionComponent();
		section5.setTitle("Care Plan");
		section5.setCode(new CodeableConcept(new Coding("http://snomed.info/sct", "734163000", "Care plan")))
				.addEntry(new Reference().setReference("CarePlan/CarePlan-01"));

		SectionComponent section6 = new SectionComponent();
		section6.setTitle("Document Reference");
		section6.setCode(new CodeableConcept(new Coding("http://snomed.info/sct", "373942005", "Discharge summary")))
				.addEntry(new Reference().setReference("DocumentReference/DocumentReference-01"));

		List<SectionComponent> sectionList = new ArrayList<SectionComponent>();
		sectionList.add(section1);
		sectionList.add(section2);
		sectionList.add(section3);
		sectionList.add(section4);
		sectionList.add(section5);
		sectionList.add(section6);
		// composition.setSection(sectionList);

		return composition;
	}

}
