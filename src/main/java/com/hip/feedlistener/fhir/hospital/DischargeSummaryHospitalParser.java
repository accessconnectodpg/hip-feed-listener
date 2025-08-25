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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ahi.fhir.model.integrator.AdviceDTO;
import com.ahi.fhir.model.integrator.AllergyIntoleranceDTO;
import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.integrator.CarePlanDTO;
import com.ahi.fhir.model.integrator.ConditionDTO;
import com.ahi.fhir.model.integrator.DiagnosticReportDTO;
import com.ahi.fhir.model.integrator.FamilyMemberHistoryDTO;
import com.ahi.fhir.model.integrator.ObservationDTO;
import com.ahi.fhir.model.integrator.PrescriptionDTO;
import com.ahi.fhir.model.integrator.ProcedureDTO;
import com.ahi.fhir.model.integrator.ReportContent;
import com.ahi.fhir.utils.DateUtils;

public class DischargeSummaryHospitalParser {

	static String compUUID = null;
	static String fullUrl = "urn:uuid:";
	static String appointmentID = null;
	static String admissionId = UUID.randomUUID().toString();
	static String dischargeId = UUID.randomUUID().toString();
	
	static String adviceId = UUID.randomUUID().toString();
	static String examinationId = UUID.randomUUID().toString();
	
	static String followUpId = UUID.randomUUID().toString();
	static String procedureId = UUID.randomUUID().toString();
	static String dischargeStatusId = UUID.randomUUID().toString();
	static String allergyId = UUID.randomUUID().toString();
    static String carePlanId = UUID.randomUUID().toString();
    static String medicalHistoryId = UUID.randomUUID().toString();
	static String familyMedicalHistoryId = UUID.randomUUID().toString();
    
	static List<String> medicationIds = new ArrayList<>();

	private static final Logger logger = LoggerFactory.getLogger(DischargeSummaryHospitalParser.class);

	public static Bundle populateDischargeSummaryBundle(CareContextData dto) {
		logger.info("DS Bundle");
		// String fullUrl="https://ahiresearch.in/";

		Bundle dischargeSummaryBundle = new Bundle();

		// Set logical id of this artifact
		dischargeSummaryBundle.setId(dto.getVisitId());

		// Set metadata about the resource - Version Id, Last updated Date, Profile
		Meta meta = dischargeSummaryBundle.getMeta();
		meta.setVersionId("2");
		// meta.setLastUpdatedElement(new InstantType(new Date(dto.getCreatedAt())));
		meta.setLastUpdatedElement(new InstantType((dto.getStartDate())));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DocumentBundle");

		// Set Confidentiality as defined by affinity domain
		// meta.addSecurity(new
		// Coding("http://terminology.hl7.org/CodeSystem/v3-Confidentiality", "V", "very
		// restricted"));

		// Set version-independent identifier for the Composition
		Identifier identifier = dischargeSummaryBundle.getIdentifier();
		identifier.setValue(dto.getId());
		identifier.setSystem("http://hip.in");

		// Set Bundle Type
		dischargeSummaryBundle.setType(BundleType.DOCUMENT);

		// VisitDate PHR
		dischargeSummaryBundle.setTimestampElement(new InstantType((DateUtils.adjustDate2(dto.getStartDate()))));

		// Add resources entries for bundle with Full URL
		List<BundleEntryComponent> listBundleEntries = dischargeSummaryBundle.getEntry();

		if (Objects.nonNull(dto)) {
			BundleEntryComponent bundleEntry1 = new BundleEntryComponent();
			compUUID = UUID.randomUUID().toString();
			bundleEntry1.setFullUrl(fullUrl + compUUID);
			bundleEntry1.setResource(populateDischargeSummaryCompositionResource(dto));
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

		if (Objects.nonNull(dto.getStartDate())) {
			BundleEntryComponent bundleEntry7 = new BundleEntryComponent();
			bundleEntry7.setFullUrl(fullUrl + admissionId);
			bundleEntry7.setResource(HospitalResourcePopulator.populateAdmissionDateResource(dto, admissionId));
			listBundleEntries.add(bundleEntry7);
		}

		if (Objects.nonNull(dto.getEndDate())) {
			BundleEntryComponent bundleEntry8 = new BundleEntryComponent();
			bundleEntry8.setFullUrl(fullUrl + dischargeId);
			bundleEntry8.setResource(HospitalResourcePopulator.populateDischargeDateResource(dto, dischargeId));
			listBundleEntries.add(bundleEntry8);
		}
		
		 if(Objects.nonNull(dto.getCarePlan())) {
			 if(dto.getCarePlan().size() > 0) {
				 for(CarePlanDTO obj:dto.getCarePlan()) {
			 BundleEntryComponent carePlan = new BundleEntryComponent();
			 carePlan.setFullUrl(fullUrl + obj.getId());
			 carePlan.setResource(HospitalResourcePopulator.populateCarePlanResource(obj, obj.getId(),
					 dto.getPatient().getFullName()));
		     listBundleEntries.add(carePlan);
				 }
			 }
		 }

		if (Objects.nonNull(dto.getChiefComplaints())) {
			if (dto.getChiefComplaints().size() > 0) {
				for (ConditionDTO obj : dto.getChiefComplaints()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(HospitalResourcePopulator.populateConditionResource(obj, obj.getId()));
					listBundleEntries.add(bundleEntry);
				}
			}
		}
		
		if (Objects.nonNull(dto.getDiagnosis())) {
			if (dto.getDiagnosis().size() > 0) {
				for (ConditionDTO obj : dto.getDiagnosis()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(HospitalResourcePopulator.populateConditionResource(obj, obj.getId()));
					listBundleEntries.add(bundleEntry);
				}
			}
		}

		/*if (Objects.nonNull(dto.getAdvice())) {
			BundleEntryComponent bundleEntry10 = new BundleEntryComponent();
			bundleEntry10.setFullUrl(fullUrl + adviceId);
			bundleEntry10.setResource(HospitalResourcePopulator.populateAdviceResource(dto, adviceId));
			listBundleEntries.add(bundleEntry10);
		}*/
		AdviceDTO advice = dto.getAdvice();
		if (advice != null && (advice.getAdvice() != null || advice.getNextVisitDate() != null)) {
		    BundleEntryComponent bundleEntry10 = new BundleEntryComponent();
		    bundleEntry10.setFullUrl(fullUrl + adviceId);
		    bundleEntry10.setResource(HospitalResourcePopulator.populateAdviceResource(dto, adviceId));
		    listBundleEntries.add(bundleEntry10);
		}


		if (Objects.nonNull(dto.getPhysicalExams())) {
			BundleEntryComponent bundleEntry11 = new BundleEntryComponent();
			bundleEntry11.setFullUrl(fullUrl + examinationId);
			bundleEntry11.setResource(HospitalResourcePopulator.populateExaminationResource(dto, examinationId));
			listBundleEntries.add(bundleEntry11);
		}

		//if (Objects.nonNull(dto.getAdvice())) {
		if (advice != null && (advice.getAdvice() != null || advice.getNextVisitDate() != null)) {
			BundleEntryComponent bundleEntry15 = new BundleEntryComponent();
			bundleEntry15.setFullUrl(fullUrl + followUpId);
			bundleEntry15.setResource(HospitalResourcePopulator.populateFollowUpDateResource(dto, followUpId));
			listBundleEntries.add(bundleEntry15);
		}

		if (Objects.nonNull(dto.getDischargesummaries())) {
			BundleEntryComponent bundleEntry17 = new BundleEntryComponent();
			bundleEntry17.setFullUrl(fullUrl + dischargeStatusId);
			bundleEntry17
					.setResource(HospitalResourcePopulator.populateDischargeStatusResource(dto, dischargeStatusId));
			listBundleEntries.add(bundleEntry17);
		}

		if (Objects.nonNull(dto.getAllergies())) {
			if(dto.getAllergies().size() > 0) {
				for(AllergyIntoleranceDTO obj : dto.getAllergies()) {
			BundleEntryComponent bundleEntry18 = new BundleEntryComponent();
			bundleEntry18.setFullUrl(fullUrl + obj.getId());
			bundleEntry18.setResource(HospitalResourcePopulator.populateAllergyIntoleranceResource(obj));
			listBundleEntries.add(bundleEntry18);
				}
			}
		}
		
		/*if (Objects.nonNull(dto.getMedicalHistory())) {
			BundleEntryComponent medicalHistory = new BundleEntryComponent();
			medicalHistory.setFullUrl(fullUrl + medicalHistoryId);
			medicalHistory.setResource(HospitalResourcePopulator.populateMedicalHistoryResource(dto, medicalHistoryId));
			listBundleEntries.add(medicalHistory);
			 }*/
		
		if (Objects.nonNull(dto.getMedicalHistory())) {
			if(dto.getMedicalHistory().size() > 0) {
				for(ConditionDTO obj : dto.getMedicalHistory()) {
				BundleEntryComponent medicalHistory = new BundleEntryComponent();
				medicalHistory.setFullUrl(fullUrl + obj.getId());
				medicalHistory.setResource(HospitalResourcePopulator.populateConditionResource(obj, obj.getId()));
				listBundleEntries.add(medicalHistory);
				
				}
				
			  }
			}
			
			 
			 if (Objects.nonNull(dto.getFamilyMemberHistory())) {
				 if (dto.getFamilyMemberHistory().size() > 0) {
					 for (FamilyMemberHistoryDTO obj : dto.getFamilyMemberHistory()) {
			BundleEntryComponent familyMedicalHistory = new BundleEntryComponent();
			familyMedicalHistory.setFullUrl(fullUrl + obj.getId());
			familyMedicalHistory.setResource(HospitalResourcePopulator.populateFamilyMemberHistoryResource(obj, obj.getId()));
			listBundleEntries.add(familyMedicalHistory);
			 }
		  }
			 
	}

		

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
					bundleEntry.setResource(HospitalResourcePopulator.populateProcedureResource(obj, obj.getId()));
					listBundleEntries.add(bundleEntry);
				}
			}
		}

		

		if (Objects.nonNull(dto.getReport().getContents())) {
			if (dto.getReport().getContents().size() > 0) {
				for (ReportContent obj : dto.getReport().getContents()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(
							HospitalResourcePopulator.populateDocumentReferenceResource(obj, dto.getPatient()));
					listBundleEntries.add(bundleEntry);
				}
			}
		}
		return dischargeSummaryBundle;

	}

	// Populate Composition for DischargeSummary
	static Composition populateDischargeSummaryCompositionResource(final CareContextData dto) {
		Composition composition = new Composition();

		// Set logical id of this artifact
		composition.setId(compUUID);

		// Set metadata about the resource - Version Id, Last updated Date, Profile
		Meta meta = composition.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType(DateUtils.adjustDate2(dto.getCreatedAt())));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DischargeSummaryRecord");

		// Set language of the resource content
		composition.setLanguage("en-IN");

		// Plain text representation of the concept
		Narrative text = composition.getText();
		text.setStatus((NarrativeStatus.GENERATED));

		// text.setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\">" +
		// dto.getDischargesummaries().get(0).getSummary().trim() + "</div>");
		text.setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\">Test Div For Discharhge Summary</div>");
		// Set version-independent identifier for the Composition
		Identifier identifier = composition.getIdentifier();
		identifier.setSystem("https://ndhm.in/phr");
		identifier.setValue(dto.getId());

		// Status can be preliminary | final | amended | entered-in-error
		composition.setStatus(CompositionStatus.FINAL);

		// Kind of composition ("Discharge summary")
		CodeableConcept type = composition.getType();
		type.addCoding(new Coding("http://snomed.info/sct", "373942005", "Discharge summary"));
		type.setText("Discharge Summary");

		// Set subject - Who and/or what the composition/DischargeSummary record is
		// about
		composition.setSubject(new Reference().setReference(fullUrl + dto.getPatient().getPatientReferenceNumber())
				.setDisplay("Patient"));

		// Set Context of the Composition
		composition.setEncounter(new Reference().setReference(fullUrl + dto.getVisitId()).setDisplay("Encounter"));

		// Set Time stamp
		composition.setDateElement(new DateTimeType(DateUtils.adjustDate2(dto.getCreatedAt())));

		// Set author - Who and/or what authored the composition/DischargeSummary record
		composition.addAuthor(new Reference().setReference(fullUrl + dto.getDoctor().getId()));

		// Set a Human Readable name/title
		composition.setTitle("Discharge summary");

		// Set confidentiality as defined by affinity domain
		composition.setConfidentiality(DocumentConfidentiality.N);

		// Set Custodian - Organization which maintains the composition
		composition.setCustodian(new Reference().setReference(fullUrl + dto.getOrganization().getId()));

		// Composition is broken into sections / DischargeSummary record contains single
		// section to define the relevant
		// medication requests
		// Entry is a reference to data that supports this section

		List<SectionComponent> sectionList = new ArrayList<SectionComponent>();

		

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

		if (dto.getStartDate() != null) {
			SectionComponent section = new SectionComponent();
			section.setTitle("Admission Date");
			section.setCode(new CodeableConcept(new Coding()))
					.addEntry((new Reference().setReference(fullUrl + admissionId)));
			sectionList.add(section);
		}

		if (dto.getEndDate() != null) {
			SectionComponent section = new SectionComponent();
			section.setTitle("Discharge Date");
			section.setCode(new CodeableConcept(new Coding()))
					.addEntry((new Reference().setReference(fullUrl + dischargeId)));
			sectionList.add(section);
		}

		if (Objects.nonNull(dto.getChiefComplaints())) {
			if (dto.getChiefComplaints().size() > 0) {
				for (ConditionDTO obj : dto.getChiefComplaints()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Chief Complaints");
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
					section.setTitle("Diagnoses");
					section.setCode(new CodeableConcept(new Coding()))
							.addEntry(new Reference().setReference(fullUrl + obj.getId()));
					sectionList.add(section);
				}
			}
		}

		if (Objects.nonNull(dto.getAllergies())) {
            for(AllergyIntoleranceDTO obj : dto.getAllergies()) {
			SectionComponent section = new SectionComponent();
			section.setTitle("Allergies");
			section.setCode(new CodeableConcept(new Coding("http://snomed.info/sct", "722446000", "Allergy record")))
					.addEntry(new Reference().setReference(fullUrl + obj.getId()));
			sectionList.add(section);
            }
		}

		if (dto.getPhysicalExams() != null) {
			SectionComponent section = new SectionComponent();
			section.setTitle("Physical Examinations");
			section.setCode(
					new CodeableConcept(new Coding("http://snomed.info/sct", "425044008", "Physical exam section")))
					.addEntry((new Reference().setReference(fullUrl + examinationId)));
			sectionList.add(section);
		}
		
		if (Objects.nonNull(dto.getMedicalHistory())) {
			for(ConditionDTO obj : dto.getMedicalHistory()) {
			SectionComponent section = new SectionComponent();
			section.setTitle("Medical History");
			section.setCode(new CodeableConcept(new Coding("http://snomed.info/sct", "371529009", "History and physical report"))) 
					.addEntry((new Reference().setReference(fullUrl + obj.getId())));
			sectionList.add(section);
			}
		}
		
		
		if (Objects.nonNull(dto.getFamilyMemberHistory())){
			for(FamilyMemberHistoryDTO obj : dto.getFamilyMemberHistory()) {
			SectionComponent section = new SectionComponent();
			section.setTitle("Family Medical History");
			section.setCode(new CodeableConcept(new Coding("http://snomed.info/sct", "422432008", "Family history section"))) 
					.addEntry((new Reference().setReference(fullUrl + obj.getId())));
			sectionList.add(section);
			}
		}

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

		if (dto.getAdvice() != null && dto.getAdvice().getAdvice() != null) {
			SectionComponent section = new SectionComponent();
			section.setTitle("Advice on Discharge");
			section.setCode(new CodeableConcept(new Coding("http://loinc.org", "57018-4", "Discharge Advice"))) // Set
																												// an
																												// appropriate
																												// code
					.addEntry((new Reference().setReference(fullUrl + adviceId)));
			sectionList.add(section);
		}

		if (dto.getDischargesummaries() != null) {
			SectionComponent section = new SectionComponent();
			section.setTitle("Status on Discharge");
			section.setCode(new CodeableConcept(new Coding("http://loinc.org", "89205-8", "Discharge Status")))
					.addEntry((new Reference().setReference(fullUrl + dischargeStatusId)));
			sectionList.add(section);
		}

		if (dto.getAdvice() != null && dto.getAdvice().getNextVisitDate() != null) {
			SectionComponent section = new SectionComponent();
			section.setTitle("Follow Up Date");
			section.setCode(new CodeableConcept(new Coding()))
					.addEntry((new Reference().setReference(fullUrl + followUpId)));
			sectionList.add(section);
		}
		
		if (Objects.nonNull(dto.getCarePlan())) {
			for(CarePlanDTO obj : dto.getCarePlan()) {
			SectionComponent section = new SectionComponent();
			section.setTitle("CarePlan");
			section.setCode(new CodeableConcept(new Coding()))
					.addEntry((new Reference().setReference(fullUrl + obj.getId())));
			sectionList.add(section);
			}
		}

		if (Objects.nonNull(dto.getReport().getContents())) {
			if (dto.getReport().getContents().size() > 0) {
				for (ReportContent obj : dto.getReport().getContents()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Document Reference");
					section.setCode(
							new CodeableConcept(new Coding("http://snomed.info/sct", "373942005", "Discharge summary")))
							.addEntry(new Reference().setReference(fullUrl + obj.getId()));
					sectionList.add(section);
				}
			}
		}

		composition.setSection(sectionList);

		return composition;
	}

}