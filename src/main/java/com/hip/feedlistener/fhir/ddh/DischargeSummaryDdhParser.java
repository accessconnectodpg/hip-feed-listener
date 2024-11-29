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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ahi.fhir.model.CodeableConceptDTO;
import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.integrator.DiagnosticReportDTO;
import com.ahi.fhir.model.integrator.ObservationDTO;
import com.ahi.fhir.model.integrator.ProcedureDTO;
import com.ahi.fhir.model.integrator.ReportContent;
import com.ahi.fhir.utils.DateUtils;

public class DischargeSummaryDdhParser {

	static String compUUID = null;
	static String fullUrl = "urn:uuid:";
	static String appointmentID = null;
	static String admissionId = UUID.randomUUID().toString();
	static String dischargeId = UUID.randomUUID().toString();
	static String conditionId = UUID.randomUUID().toString();
	static String adviceId = UUID.randomUUID().toString();
	static String examinationId = UUID.randomUUID().toString();
	static String medicationId1 = UUID.randomUUID().toString();
	static String medicationId2 = UUID.randomUUID().toString();
	static String medicationId3 = UUID.randomUUID().toString();
	static String followUpId = UUID.randomUUID().toString();
	static String procedureId = UUID.randomUUID().toString();
	static String dischargeStatusId = UUID.randomUUID().toString();
	static String allergyId = UUID.randomUUID().toString();

	private static final Logger logger = LoggerFactory.getLogger(DischargeSummaryDdhParser.class);

	public static Bundle populateDischargeSummaryBundle(CareContextData dto) {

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

		//VisitDate PHR
		dischargeSummaryBundle.setTimestampElement(new InstantType((DateUtils.adjustDate2(dto.getStartDate()))));

		// Add resources entries for bundle with Full URL
		List<BundleEntryComponent> listBundleEntries = dischargeSummaryBundle.getEntry();

		BundleEntryComponent bundleEntry1 = new BundleEntryComponent();
		compUUID = UUID.randomUUID().toString();
		bundleEntry1.setFullUrl(fullUrl + compUUID);
		bundleEntry1.setResource(populateDischargeSummaryCompositionResource(dto));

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
		bundleEntry7.setFullUrl(fullUrl + admissionId);
		bundleEntry7.setResource(DDHResourcePopulator.populateAdmissionDateResource(dto, admissionId));

		BundleEntryComponent bundleEntry8 = new BundleEntryComponent();
		bundleEntry8.setFullUrl(fullUrl + dischargeId);
		bundleEntry8.setResource(DDHResourcePopulator.populateDischargeDateResource(dto, dischargeId));

		BundleEntryComponent bundleEntry9 = new BundleEntryComponent();
		bundleEntry9.setFullUrl(fullUrl + conditionId);
		bundleEntry9
				.setResource(DDHResourcePopulator.populateConditionResource(dto.getConditions().get(0), conditionId));

		BundleEntryComponent bundleEntry10 = new BundleEntryComponent();
		bundleEntry10.setFullUrl(fullUrl + adviceId);
		bundleEntry10.setResource(DDHResourcePopulator.populateAdviceResource(dto, adviceId));

		BundleEntryComponent bundleEntry11 = new BundleEntryComponent();
		bundleEntry11.setFullUrl(fullUrl + examinationId);
		bundleEntry11.setResource(DDHResourcePopulator.populateExaminationResource(dto, examinationId));
		
		BundleEntryComponent bundleEntry15 = new BundleEntryComponent();
		bundleEntry15.setFullUrl(fullUrl + followUpId);
		bundleEntry15.setResource(DDHResourcePopulator.populateFollowUpDateResource(dto, followUpId));
		
		BundleEntryComponent bundleEntry17 = new BundleEntryComponent();
		bundleEntry17.setFullUrl(fullUrl + dischargeStatusId);
		bundleEntry17.setResource(DDHResourcePopulator.populateDischargeStatusResource(dto, dischargeStatusId));
		
		BundleEntryComponent bundleEntry18 = new BundleEntryComponent();
		bundleEntry18.setFullUrl(fullUrl + allergyId);
		bundleEntry18.setResource(DDHResourcePopulator.populateAllergyResource(dto, allergyId));

		listBundleEntries.add(bundleEntry1);
		listBundleEntries.add(bundleEntry2);
		listBundleEntries.add(bundleEntry3);
		listBundleEntries.add(bundleEntry4);
		listBundleEntries.add(bundleEntry5);
		listBundleEntries.add(bundleEntry6);
		listBundleEntries.add(bundleEntry7);
		listBundleEntries.add(bundleEntry8);
		listBundleEntries.add(bundleEntry9);
		listBundleEntries.add(bundleEntry10);
		listBundleEntries.add(bundleEntry11);
		listBundleEntries.add(bundleEntry15);
		listBundleEntries.add(bundleEntry17);
		listBundleEntries.add(bundleEntry18);

		if (Objects.nonNull(dto.getPrescriptions()) && dto.getPrescriptions().size() > 0 && dto.getPrescriptions().get(0) != null) {
			BundleEntryComponent bundleEntry12 = new BundleEntryComponent();
			bundleEntry12.setFullUrl(fullUrl + medicationId1);
			bundleEntry12.setResource(
					DDHResourcePopulator.populateDischargeResource(dto.getPrescriptions().get(0), medicationId1));
			listBundleEntries.add(bundleEntry12);
		}

		if (Objects.nonNull(dto.getPrescriptions()) && dto.getPrescriptions().size() > 1 && dto.getPrescriptions().get(1) != null) {
			BundleEntryComponent bundleEntry13 = new BundleEntryComponent();
			bundleEntry13.setFullUrl(fullUrl + medicationId2);
			bundleEntry13.setResource(
					DDHResourcePopulator.populateDischargeResource(dto.getPrescriptions().get(1), medicationId2));
			listBundleEntries.add(bundleEntry13);
		}
		if (Objects.nonNull(dto.getPrescriptions()) && dto.getPrescriptions().size() > 2 && dto.getPrescriptions().get(2) != null) {
			BundleEntryComponent bundleEntry14 = new BundleEntryComponent();
			bundleEntry14.setFullUrl(fullUrl + medicationId3);
			bundleEntry14.setResource(
					DDHResourcePopulator.populateDischargeResource(dto.getPrescriptions().get(2), medicationId3));
			listBundleEntries.add(bundleEntry14);

		}

	/*	if (Objects.nonNull(dto.getConditions())) {
			if (dto.getConditions().size() > 0) {
				for (ConditionDTO obj : dto.getConditions()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(DDHResourcePopulator.populateConditionResource(obj, dto.getId()));
					listBundleEntries.add(bundleEntry);
				}
			}
		}*/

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
				for (ObservationDTO obj : dto.getObservations()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(DDHResourcePopulator.populateObservationResource(obj));
					listBundleEntries.add(bundleEntry);
				}
			}
		}

		/*if (Objects.nonNull(dto.getProcedures())) {
			if (dto.getProcedures().size() > 0) {
				for (ProcedureDTO obj : dto.getProcedures()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(DDHResourcePopulator.populateProcedureResource(obj));
					listBundleEntries.add(bundleEntry);
				}
			}
		}*/
		
		if (Objects.nonNull(dto.getProcedures())) {
		    if (dto.getProcedures().size() > 0) {
		        for (ProcedureDTO obj : dto.getProcedures()) {
		            BundleEntryComponent bundleEntry = new BundleEntryComponent();
		            bundleEntry.setFullUrl(fullUrl + obj.getId());
		            bundleEntry.setResource(DDHResourcePopulator.populateProcedureResource(obj, procedureId));
		            listBundleEntries.add(bundleEntry);
		        }
		    } else {
		        // If procedures list is empty, add default procedure
		        ProcedureDTO defaultProcedure = createDefaultProcedureDTO(dto);
		        BundleEntryComponent bundleEntry = new BundleEntryComponent();
		        bundleEntry.setFullUrl(fullUrl + defaultProcedure.getId());
		        bundleEntry.setResource(DDHResourcePopulator.populateProcedureResource(defaultProcedure, procedureId));
		        listBundleEntries.add(bundleEntry);
		    }
		} else {
		    // If procedures is null, add default procedure
		    ProcedureDTO defaultProcedure = createDefaultProcedureDTO(dto);
		    BundleEntryComponent bundleEntry16 = new BundleEntryComponent();
		    bundleEntry16.setFullUrl(fullUrl + procedureId);
		    bundleEntry16.setResource(DDHResourcePopulator.populateProcedureResource(defaultProcedure, procedureId));
		    listBundleEntries.add(bundleEntry16);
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

		/*if (Objects.nonNull(dto.getConditions())) {
			if (dto.getConditions().size() > 0) {
				for (ConditionDTO obj : dto.getConditions()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Chief complaints");
					section.setCode(new CodeableConcept(new Coding()))
							.addEntry(new Reference().setReference(fullUrl + obj.getId()));
					sectionList.add(section);
				}
			}
		}*/

		/*
		 * if (Objects.nonNull(dto.getPrescriptions())) { if
		 * (dto.getPrescriptions().size() > 0) { for (PrescriptionDTO obj :
		 * dto.getPrescriptions()) { SectionComponent section = new SectionComponent();
		 * section.addEntry(new Reference().setReference(fullUrl +
		 * obj.getId()).setType("MedicationRequest")); sectionList.add(section); } } }
		 */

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
		
		if (Objects.nonNull(dto.getDiagnosticReports())) {
		SectionComponent section = new SectionComponent();
		section.setTitle("Procedures");
		section.addEntry(new Reference().setReference(fullUrl + procedureId));
		sectionList.add(section);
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

		if (dto.getConditions().get(0) != null) {
			SectionComponent section = new SectionComponent();
			section.setTitle("Presenting Problems");
			section.setCode(new CodeableConcept(new Coding()))
					.addEntry((new Reference().setReference(fullUrl + conditionId)));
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

		

		if (dto.getPhysicalExams() != null) {
			SectionComponent section = new SectionComponent();
			section.setTitle("Physical Examinations");
			section.setCode(new CodeableConcept(new Coding("http://snomed.info/sct", "425044008", "Physical exam section")))
					.addEntry((new Reference().setReference(fullUrl + examinationId)));
			sectionList.add(section);
		}

		if (dto.getPrescriptions().size() > 0 && dto.getPrescriptions().get(0) != null) {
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
		}
		
		
		
		
		if (dto.getStartDate() != null) {
			SectionComponent section = new SectionComponent();
			section.setTitle("Advice on Discharge");
			section.setCode(new CodeableConcept(new Coding("http://loinc.org", "57018-4", "Discharge Advice"))) // Set
																												// an
																												// appropriate
																												// code
					.addEntry((new Reference().setReference(fullUrl + adviceId)));
			sectionList.add(section);
		}
		
		
		if (dto.getStartDate() != null) {
			SectionComponent section = new SectionComponent();
			section.setTitle("Status on Discharge");
			section.setCode(new CodeableConcept(new Coding("http://loinc.org", "89205-8", "Discharge Status"))) 
					.addEntry((new Reference().setReference(fullUrl + dischargeStatusId)));
			sectionList.add(section);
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
	
	private static ProcedureDTO createDefaultProcedureDTO(CareContextData dto) {
	    ProcedureDTO defaultProcedure = new ProcedureDTO();
	    defaultProcedure.setId(procedureId); // Set a unique ID
	    defaultProcedure.setStatus("completed"); // Set the status as needed
	    // Set up the code for CAG
	    CodeableConceptDTO code = new CodeableConceptDTO();
	    code.setSystem("http://ahiresearch.in"); // Set the appropriate system
	    code.setId("CAG"); // Use a relevant code for CAG
	    code.setDisplay("Coronary Angiogram/Angiography");
	    code.setText("Coronary Angiogram/Angiography");
	    code.setCode("CAG");
	    defaultProcedure.setCode(code);
	    
	    // Set a subject ID (make sure this matches your data model)
	    defaultProcedure.setSubjectId( dto.getPatient().getPatientReferenceNumber()); // Replace with actual patient ID
	    // Set performed date/time
	    defaultProcedure.setPerformedAt(dto.getStartDate()); // or any default date/time
	    // Set performer ID
	    defaultProcedure.setPerformerId(dto.getDoctor().getId()); // Replace with actual practitioner ID

	    return defaultProcedure;
	}

}