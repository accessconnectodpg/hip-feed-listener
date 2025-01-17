package com.hip.feedlistener.fhir.hospital;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import com.ahi.fhir.model.integrator.DiagnosticReportDTO;
import com.ahi.fhir.model.integrator.ObservationDTO;
import com.ahi.fhir.model.integrator.PrescriptionDTO;
import com.ahi.fhir.model.integrator.ProcedureDTO;
import com.ahi.fhir.model.integrator.ReportContent;


public class OPConsultNoteHospitalParser {

	static String compUUID = null;
	static String fullUrl = "urn:uuid:";
	static String appointmentID = null;
	static String vitalId = UUID.randomUUID().toString();
	static String medicationId1 = UUID.randomUUID().toString();
	static String medicationId2 = UUID.randomUUID().toString();
	static String medicationId3 = UUID.randomUUID().toString();
	static String conditionId = UUID.randomUUID().toString();
	static String allergyId = UUID.randomUUID().toString();
	static String followUpId = UUID.randomUUID().toString();
	static String procedureId = UUID.randomUUID().toString();
	static String medicalHistoryId = UUID.randomUUID().toString();
	static String familyMedicalHistoryId = UUID.randomUUID().toString();
	
	static Map<Integer, String> medicationIds = new HashMap<>();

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

		if (Objects.nonNull(dto)) {
		BundleEntryComponent bundleEntry1 = new BundleEntryComponent();
		compUUID = UUID.randomUUID().toString();
		bundleEntry1.setFullUrl(fullUrl + compUUID);
		bundleEntry1.setResource(populateOPConsultNoteCompositionResource(dto));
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

		 if (Objects.nonNull(dto.getAppointment())) {
		BundleEntryComponent bundleEntry6 = new BundleEntryComponent();
		appointmentID = UUID.randomUUID().toString();
		bundleEntry6.setFullUrl(fullUrl + appointmentID);
		bundleEntry6.setResource(HospitalResourcePopulator.populateAppointmentResource(dto, appointmentID));
		listBundleEntries.add(bundleEntry6);
		 }
		
		 if (Objects.nonNull(dto.getVitals())) {
		BundleEntryComponent bundleEntry7 = new BundleEntryComponent();
		bundleEntry7.setFullUrl(fullUrl + vitalId);
		bundleEntry7.setResource(HospitalResourcePopulator.populateVitalResource(dto, vitalId));
		listBundleEntries.add(bundleEntry7);
		 }

		 if (Objects.nonNull(dto.getAllergiesData())) {
		BundleEntryComponent bundleEntry8 = new BundleEntryComponent();
		bundleEntry8.setFullUrl(fullUrl + allergyId);
		bundleEntry8.setResource(HospitalResourcePopulator.populateAllergyResource(dto, allergyId));
		listBundleEntries.add(bundleEntry8);
		 }
		
		 if (Objects.nonNull(dto.getConditions())) {
		BundleEntryComponent bundleEntry9 = new BundleEntryComponent();
		bundleEntry9.setFullUrl(fullUrl + conditionId);
		bundleEntry9.setResource(HospitalResourcePopulator.populateConditionResource(dto.getConditions().get(0), conditionId));
		listBundleEntries.add(bundleEntry9);
		 }
		
		 if (Objects.nonNull(dto.getAdvice())) {
		BundleEntryComponent bundleEntry10 = new BundleEntryComponent();
		bundleEntry10.setFullUrl(fullUrl + followUpId);
		bundleEntry10.setResource(HospitalResourcePopulator.populateFollowUpDateResource(dto, followUpId));
		listBundleEntries.add(bundleEntry10);
		 }
		 
		 if (Objects.nonNull(dto.getMedicalHistory())) {
		BundleEntryComponent bundleEntry16 = new BundleEntryComponent();
		bundleEntry16.setFullUrl(fullUrl + medicalHistoryId);
		bundleEntry16.setResource(HospitalResourcePopulator.populateMedicalHistoryResource(dto, medicalHistoryId));
		listBundleEntries.add(bundleEntry16);
		 }
		
		 
		 if (Objects.nonNull(dto.getFamilyMedicalHistory())) {
		BundleEntryComponent bundleEntry17 = new BundleEntryComponent();
		bundleEntry17.setFullUrl(fullUrl + familyMedicalHistoryId);
		bundleEntry17.setResource(HospitalResourcePopulator.populateFamilyMedicalHistoryResource(dto, familyMedicalHistoryId));
		listBundleEntries.add(bundleEntry17);
		 }

	
		
		/*if (Objects.nonNull(dto.getPrescriptions()) && dto.getPrescriptions().size() > 0 && dto.getPrescriptions().get(0) != null) {
			BundleEntryComponent bundleEntry12 = new BundleEntryComponent();
			bundleEntry12.setFullUrl(fullUrl + medicationId1);
			bundleEntry12.setResource(
					HospitalResourcePopulator.populateDischargeResource(dto.getPrescriptions().get(0), medicationId1));
			listBundleEntries.add(bundleEntry12);
		}

		if (Objects.nonNull(dto.getPrescriptions()) && dto.getPrescriptions().size() > 1 && dto.getPrescriptions().get(1) != null) {
			BundleEntryComponent bundleEntry13 = new BundleEntryComponent();
			bundleEntry13.setFullUrl(fullUrl + medicationId2);
			bundleEntry13.setResource(
					HospitalResourcePopulator.populateDischargeResource(dto.getPrescriptions().get(1), medicationId2));
			listBundleEntries.add(bundleEntry13);
		}
		if (Objects.nonNull(dto.getPrescriptions()) && dto.getPrescriptions().size() > 2 && dto.getPrescriptions().get(2) != null) {
			BundleEntryComponent bundleEntry14 = new BundleEntryComponent();
			bundleEntry14.setFullUrl(fullUrl + medicationId3);
			bundleEntry14.setResource(
					HospitalResourcePopulator.populateDischargeResource(dto.getPrescriptions().get(2), medicationId3));
			listBundleEntries.add(bundleEntry14);

		}*/
		
		/*if (Objects.nonNull(dto.getPrescriptions()) && !dto.getPrescriptions().isEmpty()) {
		    for (PrescriptionDTO prescription : dto.getPrescriptions()) {
		        // Only process non-null prescriptions
		        if (prescription != null) {
		            String medicationId = UUID.randomUUID().toString();  // Unique ID for each medication entry
		            medicationIds.add(medicationId);  // Store the generated ID

		            BundleEntryComponent bundleEntry = new BundleEntryComponent();
		            bundleEntry.setFullUrl(fullUrl + medicationId);
		            bundleEntry.setResource(HospitalResourcePopulator.populateDischargeResource(prescription, medicationId));

		            // Add the bundle entry for the current medication
		            listBundleEntries.add(bundleEntry);
		        }
		    }
		}*/
		 
		 
		 if (Objects.nonNull(dto.getPrescriptions())) {
				if (dto.getPrescriptions().size() > 0) {
					for (PrescriptionDTO obj : dto.getPrescriptions()) {
						BundleEntryComponent bundleEntry = new BundleEntryComponent();
						bundleEntry.setFullUrl(fullUrl + obj.getId());
						bundleEntry.setResource(HospitalResourcePopulator.populateMedicationRequestResource(obj));
						listBundleEntries.add(bundleEntry);
					}
				}
			}

		/*if (Objects.nonNull(dto.getConditions())) {
			if (dto.getConditions().size() > 0) {
				for (ConditionDTO obj : dto.getConditions()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(HospitalResourcePopulator.populateConditionResource(obj, dto.getId()));
					listBundleEntries.add(bundleEntry);
				}
			}
		}*/
		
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

		if (Objects.nonNull(dto.getProcedures())) {
			if (dto.getProcedures().size() > 0) {
				for (ProcedureDTO obj : dto.getProcedures()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(HospitalResourcePopulator.populateProcedureResource(obj,procedureId));
					listBundleEntries.add(bundleEntry);
				}
			}
		}
		

		/*if (Objects.nonNull(dto.getPrescriptions())) {
			if (dto.getPrescriptions().size() > 0) {
				for (PrescriptionDTO obj : dto.getPrescriptions()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(HospitalResourcePopulator.populateMedicationRequestResource(obj));
					listBundleEntries.add(bundleEntry);
				}
			}
		}*/

		if (Objects.nonNull(dto.getAllergies())) {
			if (dto.getAllergies().size() > 0) {
				for (AllergyIntoleranceDTO obj : dto.getAllergies()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(HospitalResourcePopulator.populateAllergyIntoleranceResource(obj));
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

		/*if (Objects.nonNull(dto.getConditions())) {
			if (dto.getConditions().size() > 0) {
				for (ConditionDTO obj : dto.getConditions()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Diagnosis");
					section.setCode(new CodeableConcept(new Coding()))
							.addEntry(new Reference().setReference(fullUrl + obj.getId()));
					sectionList.add(section);
				}
			}
		}*/
		
	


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
		
		if (Objects.nonNull(dto.getProcedures())) {
			if (dto.getProcedures().size() > 0) {
				for (ProcedureDTO obj : dto.getProcedures()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Procedures");
					section.setCode(new CodeableConcept(new Coding()))
							.addEntry(new Reference().setReference(fullUrl + obj.getId()));
					sectionList.add(section);
				}
			}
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
		
	
	if (Objects.nonNull(dto.getConditions())) {
		SectionComponent section = new SectionComponent();
		section.setTitle("Presenting Problems");
		section.setCode(new CodeableConcept(new Coding()))
				.addEntry((new Reference().setReference(fullUrl + conditionId)));
		sectionList.add(section);
	}
	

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
	
	/*for (int i = 0; i < dto.getPrescriptions().size(); i++) {
	    if (dto.getPrescriptions().get(i) != null && i < medicationIds.size()) {
	        // Create a new section for each prescription
	        SectionComponent section = new SectionComponent();
	        section.setTitle("MedicationRequest");

	        // Reference the correct medication ID using the stored UUIDs
	        String medicationId = medicationIds.get(i);  // Retrieve the generated ID for the current prescription
	        section.addEntry(new Reference().setReference(fullUrl + medicationId));

	        // Add the section to the section list
	        sectionList.add(section);
	    }
	}
	
	for (int i = 0; i < dto.getPrescriptions().size(); i++) {
	    if (dto.getPrescriptions().get(i) != null) {  // Ensure prescription is not null
	        if (medicationIds.containsKey(i)) {  // Check if the UUID is available in the map
	            String medicationId = medicationIds.get(i);  // Get the UUID for the current prescription

	            // Debugging: Print the matched medication ID for the current prescription
	            System.out.println("Using Medication ID for prescription " + i + ": " + medicationId);

	            // Create a new section and add the entry for MedicationRequest
	            SectionComponent section = new SectionComponent();
	            section.setTitle("MedicationRequest");
	            section.addEntry(new Reference().setReference(fullUrl + medicationId));

	            // Add the section to the section list
	            sectionList.add(section);
	        } else {
	            // If medicationId was not found for the index, print a debug message
	            System.out.println("No Medication ID found for prescription " + i);
	        }
	    } else {
	        // Debugging: Print if prescription is null at index
	        System.out.println("Prescription at index " + i + " is null.");
	    }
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
