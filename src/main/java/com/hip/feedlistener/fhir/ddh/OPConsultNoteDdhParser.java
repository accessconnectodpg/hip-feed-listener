package com.hip.feedlistener.fhir.ddh;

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

import com.ahi.fhir.model.integrator.AllergyIntoleranceDTO;
import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.integrator.ConditionDTO;
import com.ahi.fhir.model.integrator.DiagnosticReportDTO;
import com.ahi.fhir.model.integrator.ObservationDTO;
import com.ahi.fhir.model.integrator.PrescriptionDTO;
import com.ahi.fhir.model.integrator.ProcedureDTO;
import com.ahi.fhir.model.integrator.ReportContent;


public class OPConsultNoteDdhParser {

	static String compUUID = null;
	static String fullUrl = "urn:uuid:";
	static String appointmentID = null;
	static String vitalId = UUID.randomUUID().toString();
	static String medicationId1 = UUID.randomUUID().toString();
	static String medicationId2 = UUID.randomUUID().toString();
	static String medicationId3 = UUID.randomUUID().toString();
	//static String conditionId = UUID.randomUUID().toString();
	static String allergyId = UUID.randomUUID().toString();
	static String followUpId = UUID.randomUUID().toString();
	static String procedureId = UUID.randomUUID().toString();
	static String medicalHistoryId = UUID.randomUUID().toString();
	static String familyMedicalHistoryId = UUID.randomUUID().toString();

	public static Bundle populateOPConsultNoteBundle(CareContextData dto) {

		// dto.getOrganization().setId("AHI101");
		// dto.getReport().setId("Report123");

		Bundle opConsultNoteBundle = new Bundle();

		// Set logical id of this artifact
		opConsultNoteBundle.setId(dto.getVisitId());

		// Set metadata about the resource - Version Id, Last updated Date, Profile
		Meta meta = opConsultNoteBundle.getMeta();
		meta.setVersionId("4");
		meta.setLastUpdatedElement(new InstantType(dto.getStartDate()));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DocumentBundle");

		// Set Confidentiality as defined by affinity domain
		// meta.addSecurity(new
		// Coding("http://terminology.hl7.org/CodeSystem/v3-Confidentiality", "V", "very
		// restricted"));

		// Set version-independent identifier for the Composition
		Identifier identifier = opConsultNoteBundle.getIdentifier();
		identifier.setValue(dto.getVisitId());
		identifier.setSystem("http://hip.in");

		// Set Bundle Type
		opConsultNoteBundle.setType(BundleType.DOCUMENT);

		// Set Time stamp
		opConsultNoteBundle.setTimestampElement(new InstantType(dto.getStartDate()));

		// Add resources entries for bundle with Full URL
		List<BundleEntryComponent> listBundleEntries = opConsultNoteBundle.getEntry();

		BundleEntryComponent bundleEntry1 = new BundleEntryComponent();
		compUUID = UUID.randomUUID().toString();
		bundleEntry1.setFullUrl(fullUrl + compUUID);
		bundleEntry1.setResource(populateOPConsultNoteCompositionResource(dto));

		BundleEntryComponent bundleEntry2 = new BundleEntryComponent();
		bundleEntry2.setFullUrl(fullUrl + dto.getPatient().getPatientReferenceNumber());
		bundleEntry2.setResource(DDHResourcePopulator.populatePatientResource(dto.getPatient()));

		BundleEntryComponent bundleEntry3 = new BundleEntryComponent();
		bundleEntry3.setFullUrl(fullUrl + dto.getDoctor().getId());
		bundleEntry3.setResource(DDHResourcePopulator.populatePractitionerResource(dto.getDoctor()));

		BundleEntryComponent bundleEntry4 = new BundleEntryComponent();
		bundleEntry4.setFullUrl(fullUrl + dto.getOrganization().getId());
		bundleEntry4.setResource(DDHResourcePopulator.populateOrganizationResource(dto.getOrganization()));

		BundleEntryComponent bundleEntry5 = new BundleEntryComponent();
		bundleEntry5.setFullUrl(fullUrl + dto.getVisitId());
		bundleEntry5.setResource(DDHResourcePopulator.populateEncounterResource(dto));

		BundleEntryComponent bundleEntry6 = new BundleEntryComponent();
		appointmentID = UUID.randomUUID().toString();
		bundleEntry6.setFullUrl(fullUrl + appointmentID);
		bundleEntry6.setResource(DDHResourcePopulator.populateAppointmentResource(dto, appointmentID));
		
		BundleEntryComponent bundleEntry7 = new BundleEntryComponent();
		bundleEntry7.setFullUrl(fullUrl + vitalId);
		bundleEntry7.setResource(DDHResourcePopulator.populateVitalResource(dto, vitalId));
		

		BundleEntryComponent bundleEntry8 = new BundleEntryComponent();
		bundleEntry8.setFullUrl(fullUrl + allergyId);
		bundleEntry8.setResource(DDHResourcePopulator.populateAllergyResource(dto, allergyId));
		
		/*BundleEntryComponent bundleEntry9 = new BundleEntryComponent();
		bundleEntry9.setFullUrl(fullUrl + conditionId);
		bundleEntry9.setResource(DDHResourcePopulator.populateConditionResource(dto.getConditions().get(0), conditionId));*/
		
		BundleEntryComponent bundleEntry10 = new BundleEntryComponent();
		bundleEntry10.setFullUrl(fullUrl + followUpId);
		bundleEntry10.setResource(DDHResourcePopulator.populateFollowUpDateResource(dto, followUpId));
		
		BundleEntryComponent bundleEntry16 = new BundleEntryComponent();
		bundleEntry16.setFullUrl(fullUrl + medicalHistoryId);
		bundleEntry16.setResource(DDHResourcePopulator.populateMedicalHistoryResource(dto, medicalHistoryId));
		
		BundleEntryComponent bundleEntry17 = new BundleEntryComponent();
		bundleEntry17.setFullUrl(fullUrl + familyMedicalHistoryId);
		bundleEntry17.setResource(DDHResourcePopulator.populateFamilyMedicalHistoryResource(dto, familyMedicalHistoryId));

		listBundleEntries.add(bundleEntry1);
		listBundleEntries.add(bundleEntry2);
		listBundleEntries.add(bundleEntry3);
		listBundleEntries.add(bundleEntry4);
		listBundleEntries.add(bundleEntry5);
		listBundleEntries.add(bundleEntry6);
		listBundleEntries.add(bundleEntry7);
		listBundleEntries.add(bundleEntry8);
		//listBundleEntries.add(bundleEntry9);
		listBundleEntries.add(bundleEntry10);
		listBundleEntries.add(bundleEntry16);
		listBundleEntries.add(bundleEntry17);



		if (Objects.nonNull(dto.getCheifComplaints())) {
			if (dto.getCheifComplaints().size() > 0) {
				for (ConditionDTO obj : dto.getCheifComplaints()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(DDHResourcePopulator.populateConditionResource(obj, dto.getId()));
					listBundleEntries.add(bundleEntry);
				}
			}
		}
	 
	 if (Objects.nonNull(dto.getDiagnosis())) {
			if (dto.getDiagnosis().size() > 0) {
				for (ConditionDTO obj : dto.getDiagnosis()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(DDHResourcePopulator.populateConditionResource(obj, dto.getId()));
					listBundleEntries.add(bundleEntry);
				}
			}
		}
		
		 if (Objects.nonNull(dto.getPrescriptions())) {
				if (dto.getPrescriptions().size() > 0) {
					for (PrescriptionDTO obj : dto.getPrescriptions()) {
						BundleEntryComponent bundleEntry = new BundleEntryComponent();
						bundleEntry.setFullUrl(fullUrl + obj.getId());
						bundleEntry.setResource(DDHResourcePopulator.populateMedicationRequestResource(obj));
						listBundleEntries.add(bundleEntry);
					}
				}
			}
		
		if (Objects.nonNull(dto.getDiagnosticReports())) {
			if (dto.getDiagnosticReports().size() > 0) {
				for (DiagnosticReportDTO obj : dto.getDiagnosticReports()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(DDHResourcePopulator.populateDiagonosticReportResource(obj));
					listBundleEntries.add(bundleEntry);
				}
			}
		}
		
		if (Objects.nonNull(dto.getObservations())) {
			if (dto.getObservations().size() > 0) {
				List<String> noDuplicates =  new ArrayList<>();
				for (ObservationDTO obj : dto.getObservations()) {
					if(!noDuplicates.contains(obj.getId())) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					noDuplicates.add(obj.getId());
					bundleEntry.setResource(DDHResourcePopulator.populateObservationResource(obj));
					listBundleEntries.add(bundleEntry);
					}
				}
			}
		}

		if (Objects.nonNull(dto.getProcedures())) {
		    if (dto.getProcedures().size() > 0) {
		        for (ProcedureDTO obj : dto.getProcedures()) {
		            BundleEntryComponent bundleEntry = new BundleEntryComponent();
		            bundleEntry.setFullUrl(fullUrl + obj.getId());
		            bundleEntry.setResource(DDHResourcePopulator.populateProcedureResource(obj, procedureId));
		            listBundleEntries.add(bundleEntry);
		        }
		    } 
		}

		/*if (Objects.nonNull(dto.getPrescriptions())) {
			if (dto.getPrescriptions().size() > 0) {
				for (PrescriptionDTO obj : dto.getPrescriptions()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(DDHResourcePopulator.populateMedicationRequestResource(obj));
					listBundleEntries.add(bundleEntry);
				}
			}
		}*/

		if (Objects.nonNull(dto.getAllergies())) {
			if (dto.getAllergies().size() > 0) {
				for (AllergyIntoleranceDTO obj : dto.getAllergies()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(DDHResourcePopulator.populateAllergyIntoleranceResource(obj));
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
							.setResource(DDHResourcePopulator.populateDocumentReferenceResource(obj, dto.getPatient()));
					listBundleEntries.add(bundleEntry);
				}
			}
		}

		return opConsultNoteBundle;
	}

	// Populate Composition for OPConsultNote
	static Composition populateOPConsultNoteCompositionResource(final CareContextData dto) {
		Composition composition = new Composition();

		// Set logical id of this artifact
		composition.setId(compUUID);

		// Set metadata about the resource - Version Id, Last updated Date, Profile
		Meta meta = composition.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType(dto.getCreatedAt()));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/OPConsultRecord");

		// Set language of the resource content
		composition.setLanguage("en-IN");

		// Plain text representation of the concept
		Narrative text = composition.getText();
		text.setStatus((NarrativeStatus.GENERATED));
		// text.setDivAsString("<div
		// xmlns=\"http://www.w3.org/1999/xhtml\"><h4>Narrative with Details</h4><p>This
		// is a Discharge Summary record for Patient ABC. Generated Summary: id: 1;
		// Medical Record Number = 1234 (System : {https://healthid.ndhm.gov.in});
		// active; ABC ; ph: +919818512600(HOME); gender: male; birthDate:
		// 1981-01-12</p></div>");

		// Set version-independent identifier for the Composition
		Identifier identifier = composition.getIdentifier();
		identifier.setSystem("https://ndhm.in/phr");
		identifier.setValue(dto.getId());

		// Status can be preliminary | final | amended | entered-in-error
		composition.setStatus(CompositionStatus.FINAL);

		// Kind of composition ("Clinical consultation report")
		CodeableConcept type = composition.getType();
		type.addCoding(new Coding("http://snomed.info/sct", "371530004", "Clinical consultation report"));
		type.setText("Clinical Consultation report");

		// Set subject - Who and/or what the composition/DischargeSummary record is
		// about
		composition.setSubject(new Reference().setReference(fullUrl + dto.getPatient().getPatientReferenceNumber()));

		// Set Context of the Composition
		composition.setEncounter(new Reference().setReference(fullUrl + dto.getVisitId()));

		// Set Time stamp
		composition.setDateElement(new DateTimeType(dto.getCreatedAt()));

		// Set author - Who and/or what authored the composition/DischargeSummary record
		composition.addAuthor(new Reference().setReference(fullUrl + dto.getDoctor().getId()));

		// Set a Human Readable name/title
		composition.setTitle("Consultation Report");

		// Set confidentiality as defined by affinity domain
		composition.setConfidentiality(DocumentConfidentiality.N);

		// Set Custodian - Organization which maintains the composition
		composition.setCustodian(new Reference().setReference(fullUrl + dto.getOrganization().getId()));

		// Composition is broken into sections / DischargeSummary record contains single
		// section to define the relevant
		// medication requests
		// Entry is a reference to data that supports this section

		List<SectionComponent> sectionList = new ArrayList<SectionComponent>();

		if (Objects.nonNull(dto.getCheifComplaints())) {
			if (dto.getCheifComplaints().size() > 0) {
				for (ConditionDTO obj : dto.getCheifComplaints()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Chief complaints");
					section.setCode(new CodeableConcept(new Coding()))
							.addEntry(new Reference().setReference(fullUrl + obj.getId()));
					sectionList.add(section);
				}
			}
		}
		
		if (Objects.nonNull(dto.getDiagnosis())) {
			if (dto.getDiagnosis().size() > 0) {
				for (ConditionDTO obj : dto.getDiagnosis()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Diagnosis");
					section.setCode(new CodeableConcept(new Coding()))
							.addEntry(new Reference().setReference(fullUrl + obj.getId()));
					sectionList.add(section);
				}
			}
		}
		
	


		/*if (Objects.nonNull(dto.getPrescriptions())) {
			if (dto.getPrescriptions().size() > 0) {
				for (PrescriptionDTO obj : dto.getPrescriptions()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Medications");
					section.setCode(new CodeableConcept(new Coding()))
							.addEntry(new Reference().setReference(fullUrl + obj.getId()));
					sectionList.add(section);
				}
			}
		}*/
		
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
				List<String> noDuplicates =  new ArrayList<>();
				for (DiagnosticReportDTO obj : dto.getDiagnosticReports()) {
					for(String objObv: obj.getResults()) {
						if(!noDuplicates.contains(objObv)) {
					noDuplicates.add(objObv);
					SectionComponent section = new SectionComponent();
					section.setTitle("Investigation Results: ");
					section.setCode(new CodeableConcept(new Coding())).addEntry(
							new Reference().setReference(fullUrl + objObv));
					sectionList.add(section);
					}
					}
				}
			}
		}*/
		
		if (Objects.nonNull(dto.getProcedures())) {
			if (dto.getProcedures().size() > 0) {
				for (ProcedureDTO obj : dto.getProcedures()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Procedures");
					section.setCode(new CodeableConcept(new Coding()))
							.addEntry(new Reference().setReference(fullUrl + procedureId));
					sectionList.add(section);
				}
			}
		}
		
		if (Objects.nonNull(dto.getStartDate())) {
			SectionComponent section = new SectionComponent();
			section.setTitle("Procedures");
			section.addEntry(new Reference().setReference(fullUrl + procedureId));
			sectionList.add(section);
			}

		if (Objects.nonNull(dto.getAllergiesData())) {
			
			SectionComponent section = new SectionComponent();
			section.setTitle("Allergies");
			section.setCode(new CodeableConcept(
						new Coding("http://snomed.info/sct", "722446000", "Allergy record")))
						.addEntry(new Reference().setReference(fullUrl + allergyId));
				sectionList.add(section);		
		}
		
		if (dto.getStartDate() != null) {
			SectionComponent section = new SectionComponent();
			section.setTitle("Medical History");
			section.setCode(new CodeableConcept(new Coding("http://snomed.info/sct", "371529009", "History and physical report"))) 
					.addEntry((new Reference().setReference(fullUrl + medicalHistoryId)));
			sectionList.add(section);
		}
		
		
		if (dto.getStartDate() != null) {
			SectionComponent section = new SectionComponent();
			section.setTitle("Family Medical History");
			section.setCode(new CodeableConcept(new Coding("http://snomed.info/sct", "422432008", "Family history section"))) 
					.addEntry((new Reference().setReference(fullUrl + familyMedicalHistoryId)));
			sectionList.add(section);
		}

		

		if(Objects.nonNull(dto.getVitals())) {
			SectionComponent section = new SectionComponent();
			section.setTitle("Vital Signs");
			section.setCode(new CodeableConcept(
					new Coding("http://loinc.org", "56036-5", "Vital Signs")))
					.addEntry(new Reference().setReference(fullUrl + vitalId));
			sectionList.add(section);
		}
		
	
	/*if (dto.getConditions().get(0) != null) {
		SectionComponent section = new SectionComponent();
		section.setTitle("Presenting Problems");
		section.setCode(new CodeableConcept(new Coding()))
				.addEntry((new Reference().setReference(fullUrl + conditionId)));
		sectionList.add(section);
	}*/
	

	/*if (dto.getPrescriptions().size() > 0  && dto.getPrescriptions().get(0) != null) {
		SectionComponent section = new SectionComponent();
		section.setTitle("MedicationRequest");
		section.addEntry(new Reference().setReference(fullUrl + medicationId1));
		sectionList.add(section);
	}

	if (dto.getPrescriptions().size() > 1 && dto.getPrescriptions().get(1) != null) {
		SectionComponent section = new SectionComponent();
		section.setTitle("MedicationRequest");
		section.addEntry(new Reference().setReference(fullUrl + medicationId2));
		sectionList.add(section);
	}

	if (dto.getPrescriptions().size() > 2 && dto.getPrescriptions().get(2) != null) {
		SectionComponent section = new SectionComponent();
		section.setTitle("MedicationRequest");
		section.addEntry(new Reference().setReference(fullUrl + medicationId3));
		sectionList.add(section);
	}*/
	
	if (Objects.nonNull(dto.getPrescriptions())) {
		if (dto.getPrescriptions().size() > 0) {
			for (PrescriptionDTO obj : dto.getPrescriptions()) {
				SectionComponent section = new SectionComponent();
				section.setTitle("MedicationRequest");
				section.addEntry(new Reference().setReference(fullUrl + obj.getId()).setType("MedicationRequest"));
				 sectionList.add(section);
			}
		}
	}
	
	if (dto.getStartDate() != null) {
		SectionComponent section = new SectionComponent();
		section.setTitle("Follow Up Date");
		section.setCode(new CodeableConcept(new Coding()))
				.addEntry((new Reference().setReference(fullUrl + followUpId)));
		sectionList.add(section);
	}
	
	
	if (Objects.nonNull(dto.getReport().getContents())) {
		if (dto.getReport().getContents().size() > 0) {
			for (ReportContent obj : dto.getReport().getContents()) {
				SectionComponent section = new SectionComponent();
				section.setTitle("Document Reference");
				section.setCode(new CodeableConcept(
						new Coding("http://snomed.info/sct", "371530004", "Clinical consultation report")))
						.addEntry(new Reference().setReference(fullUrl + obj.getId()));
				sectionList.add(section);
			}
		}
	}

	
	composition.setSection(sectionList);
	return composition;
}
	
	

}
