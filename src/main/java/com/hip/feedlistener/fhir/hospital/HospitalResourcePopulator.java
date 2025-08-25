package com.hip.feedlistener.fhir.hospital;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.hl7.fhir.r4.model.Age;
import org.hl7.fhir.r4.model.AllergyIntolerance;
import org.hl7.fhir.r4.model.Annotation;
import org.hl7.fhir.r4.model.Appointment;
import org.hl7.fhir.r4.model.Appointment.AppointmentParticipantComponent;
import org.hl7.fhir.r4.model.Appointment.AppointmentStatus;
import org.hl7.fhir.r4.model.Appointment.ParticipationStatus;
import org.hl7.fhir.r4.model.CarePlan.CarePlanIntent;
import org.hl7.fhir.r4.model.CarePlan.CarePlanStatus;
import org.hl7.fhir.r4.model.ChargeItem.ChargeItemStatus;
import org.hl7.fhir.r4.model.Attachment;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.Binary;
import org.hl7.fhir.r4.model.CarePlan;
import org.hl7.fhir.r4.model.ChargeItem;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Condition;
import org.hl7.fhir.r4.model.ContactPoint;
import org.hl7.fhir.r4.model.ContactPoint.ContactPointSystem;
import org.hl7.fhir.r4.model.ContactPoint.ContactPointUse;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.DiagnosticReport;
import org.hl7.fhir.r4.model.DiagnosticReport.DiagnosticReportStatus;
import org.hl7.fhir.r4.model.DocumentReference;
import org.hl7.fhir.r4.model.DocumentReference.DocumentReferenceContentComponent;
import org.hl7.fhir.r4.model.DocumentReference.ReferredDocumentStatus;
import org.hl7.fhir.r4.model.Dosage;
import org.hl7.fhir.r4.model.Encounter;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.FamilyMemberHistory;
import org.hl7.fhir.r4.model.Encounter.EncounterStatus;
import org.hl7.fhir.r4.model.Enumerations.AdministrativeGender;
import org.hl7.fhir.r4.model.Enumerations.DocumentReferenceStatus;
import org.hl7.fhir.r4.model.FamilyMemberHistory.FamilyHistoryStatus;
import org.hl7.fhir.r4.model.FamilyMemberHistory.FamilyMemberHistoryConditionComponent;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.Immunization;
import org.hl7.fhir.r4.model.Immunization.ImmunizationProtocolAppliedComponent;
import org.hl7.fhir.r4.model.Immunization.ImmunizationStatus;
import org.hl7.fhir.r4.model.ImmunizationRecommendation;
import org.hl7.fhir.r4.model.ImmunizationRecommendation.ImmunizationRecommendationRecommendationComponent;
import org.hl7.fhir.r4.model.ImmunizationRecommendation.ImmunizationRecommendationRecommendationDateCriterionComponent;
import org.hl7.fhir.r4.model.Invoice.InvoiceLineItemComponent;
import org.hl7.fhir.r4.model.Invoice.InvoiceLineItemPriceComponentComponent;
import org.hl7.fhir.r4.model.Invoice.InvoiceStatus;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.Invoice;
import org.hl7.fhir.r4.model.Media;
import org.hl7.fhir.r4.model.Medication;
import org.hl7.fhir.r4.model.Media.MediaStatus;
import org.hl7.fhir.r4.model.MedicationRequest;
import org.hl7.fhir.r4.model.MedicationRequest.MedicationRequestIntent;
import org.hl7.fhir.r4.model.MedicationRequest.MedicationRequestStatus;
import org.hl7.fhir.r4.model.MedicationStatement;
import org.hl7.fhir.r4.model.Meta;
import org.hl7.fhir.r4.model.Money;
import org.hl7.fhir.r4.model.Narrative;
import org.hl7.fhir.r4.model.MedicationStatement.MedicationStatementStatus;
import org.hl7.fhir.r4.model.Narrative.NarrativeStatus;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.Observation.ObservationComponentComponent;
import org.hl7.fhir.r4.model.Observation.ObservationReferenceRangeComponent;
import org.hl7.fhir.r4.model.Observation.ObservationStatus;
import org.hl7.fhir.r4.model.Organization;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Period;
import org.hl7.fhir.r4.model.PositiveIntType;
import org.hl7.fhir.r4.model.Practitioner;
import org.hl7.fhir.r4.model.PractitionerRole;
import org.hl7.fhir.r4.model.PractitionerRole.PractitionerRoleAvailableTimeComponent;
import org.hl7.fhir.r4.model.Procedure;
import org.hl7.fhir.r4.model.Procedure.ProcedureStatus;
import org.hl7.fhir.r4.model.Quantity;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.Resource;
import org.hl7.fhir.r4.model.ServiceRequest;
import org.hl7.fhir.r4.model.ServiceRequest.ServiceRequestIntent;
import org.hl7.fhir.r4.model.ServiceRequest.ServiceRequestStatus;
import org.hl7.fhir.r4.model.Specimen;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.Specimen.SpecimenCollectionComponent;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.Timing;
import org.hl7.fhir.r4.model.Timing.TimingRepeatComponent;
import org.hl7.fhir.r4.model.Timing.UnitsOfTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ahi.fhir.enums.InvoiceRecordType;
import com.ahi.fhir.model.CodeableConceptDTO;
import com.ahi.fhir.model.integrator.AllergyIntoleranceDTO;
import com.ahi.fhir.model.integrator.AppointmentDTO;
import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.integrator.CarePlanDTO;
import com.ahi.fhir.model.integrator.ChargeItemDTO;
import com.ahi.fhir.model.integrator.ConditionDTO;
import com.ahi.fhir.model.integrator.DiagnosticReportDTO;
import com.ahi.fhir.model.integrator.DischargeSummaryDTO;
import com.ahi.fhir.model.integrator.Doctor;
import com.ahi.fhir.model.integrator.FamilyMemberHistoryDTO;
import com.ahi.fhir.model.integrator.ImmunizationDTO;
import com.ahi.fhir.model.integrator.ImmunizationRecommendationDTO;
import com.ahi.fhir.model.integrator.InvoiceRecordDTO;
import com.ahi.fhir.model.integrator.LineItemInvoice;
import com.ahi.fhir.model.integrator.ObservationDTO;
import com.ahi.fhir.model.integrator.OrganizationData;
import com.ahi.fhir.model.integrator.PatientData;
import com.ahi.fhir.model.integrator.PhysicalExamsDTO;
import com.ahi.fhir.model.integrator.PrescriptionDTO;
import com.ahi.fhir.model.integrator.PriceComponent;
import com.ahi.fhir.model.integrator.ProcedureDTO;
import com.ahi.fhir.model.integrator.ReportContent;
import com.ahi.fhir.model.integrator.ServiceRequestDTO;
import com.ahi.fhir.model.integrator.Telecom;
import com.ahi.fhir.model.integrator.VitalsDTO;
import com.ahi.fhir.model.integrator.WellnessRecordCore;
import com.ahi.fhir.model.integrator.WellnessRecordDTO;

import com.ahi.fhir.utils.DateUtils;

/**
 * The FhirResourcePopulator class populates all the FHIR resources
 */
public class HospitalResourcePopulator {

	private static final Logger logger = LoggerFactory.getLogger(HospitalResourcePopulator.class);
	static String fullUrl = "urn:uuid:";

	// Populate Patient Resource
	public static Patient populatePatientResource(PatientData dto) {
		Patient patient = new Patient();
		patient.setId(dto.getPatientReferenceNumber());

		patient.getMeta().setVersionId("1").setLastUpdatedElement(new InstantType(new Date()))
				.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/Patient");

		/*
		 * patient.addIdentifier() .setType(new CodeableConcept(new
		 * Coding(dto.getIdentifierType().getSystem(),
		 * dto.getIdentifierType().getCode(), dto.getIdentifierType().getDisplay())))
		 * .setSystem(dto.getIdentifierSystem()).setValue(dto.getIdentifierValue());
		 */

		List<Identifier> identifiers = new ArrayList<>();

		Identifier identifier1 = new Identifier();
		Identifier identifier2 = new Identifier();
		Identifier identifier3 = new Identifier();

		identifier1.setValue(dto.getPatientReferenceNumber());
		identifier1.setType(new CodeableConcept(
				new Coding("http://terminology.hl7.org/CodeSystem/v2-0203", "MR", "Medical record number")));
		identifiers.add(identifier1);

		identifier2.setValue(dto.getHealthId());
		identifier2.setType(
				new CodeableConcept(new Coding("https://nrces.in/ndhm/fhir/r4/CodeSystem/ndhm-identifier-type-code",
						"ABHA", "Ayushman Bharat Health Account (ABHA) ID")));
		identifiers.add(identifier2);

		identifier3.setValue(dto.getPatientId());
		identifier3.setType(new CodeableConcept(
				new Coding("http://terminology.hl7.org/CodeSystem/v2-0203", "MRT", "Temporary Medical record number")));
		identifiers.add(identifier3);

		patient.setIdentifier(identifiers);

		patient.getText().setStatusAsString("generated");
		patient.getText()
				.setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\">Test Div For Patient Status</div>");

		patient.addName().setText(dto.getFullName());

		patient.addTelecom().setSystem(ContactPointSystem.PHONE).setValue(dto.getPhoneNumber())
				.setUse(ContactPointUse.HOME);

		patient.setGender(AdministrativeGender.fromCode(dto.getGender().toLowerCase()));

		patient.setBirthDateElement(new DateType(new Date(dto.getBirthDate())));

		return patient;
	}

	// Populate Practitioner Resource
	public static Practitioner populatePractitionerResource(Doctor dto) {
		Practitioner practitioner = new Practitioner();
		practitioner.setId(dto.getId());

		practitioner.getMeta().setVersionId("1").setLastUpdatedElement(new InstantType(new Date()))
				.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/Practitioner");

		/*
		 * practitioner.addIdentifier() .setType(new CodeableConcept(new
		 * Coding(dto.getIdentifierType().getSystem(),
		 * dto.getIdentifierType().getCode(), dto.getIdentifierType().getDisplay())))
		 * .setSystem(dto.getSystemUrl()).setValue(dto.getId());
		 */

		List<Identifier> identifiers = new ArrayList<>();
		Identifier identifier = new Identifier();
		identifier.setValue("official");
		identifier.setType(new CodeableConcept(
				new Coding("http://terminology.hl7.org/CodeSystem/v2-0203", "MD", "Medical License number")));
		identifiers.add(identifier);

		practitioner.setIdentifier(identifiers);

		practitioner.addName().setText(dto.getFullName());

		// practitioner.addName().getPrefix().add(new StringType(dto.getPrefix()));

		// practitioner.addName().getSuffix().add(new StringType(dto.getSuffix()));
		// practitioner.setName(null)

		return practitioner;
	}

	// Populate Condition Resource
	public static Condition populateConditionResource(ConditionDTO dto, String id) {
		Condition condition = new Condition();
		condition.setId(id);
		condition.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/Condition");

		condition.setClinicalStatus(new CodeableConcept(
				new Coding("http://terminology.hl7.org/CodeSystem/condition-clinical", "active", "Active")));

		/*
		 * condition.getText().setStatus(NarrativeStatus.GENERATED) //.
		 * setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\">Abdominal pain on 09-July 2020</div>"
		 * );
		 * .setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\">"+dto.getId().
		 * trim() +" "+dto.getSummary().trim()+"</div>");
		 */

		condition.setSubject(new Reference().setReference(fullUrl + dto.getSubjectId()).setDisplay("Patient"));

		condition.getCode()
				.addCoding(new Coding(dto.getCode().getSystem(), dto.getCode().getCode(), dto.getCode().getDisplay()))
				.setText(dto.getCode().getText());

		if (dto.getRecordedDate() != null) {
			condition.setRecordedDate(dto.getRecordedDate()); // Assuming dto.getRecordedDate() returns a Date
		}

		/*
		 * condition.setCode( new CodeableConcept(new Coding("http://snomed.info/sct",
		 * "22298006", "Myocardial infarction")));
		 */

		return condition;
	}
	

	// Populate Binary Resource
	public static Binary populateBinaryResource(ReportContent dto, PatientData patientData) {
		Binary binary = new Binary();
		binary.setId(dto.getId());
		binary.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/Binary");
		binary.setContentType("application/pdf");
		binary.setDataElement(new Base64BinaryType(dto.getData()));
		 Extension titleExtension = new Extension(
			        "https://nrces.in/ndhm/fhir/r4/StructureDefinition/Binary",
			        new StringType(dto.getTitle()) 
			    );
			    binary.getMeta().addExtension(titleExtension);
			    
		return binary;
	}

	// Populate Appointment Resource
	public static Appointment populateAppointmentResource(CareContextData dto, String id) {
		Appointment appointment = new Appointment();
		appointment.setId(id);
		appointment.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/Appointment");
		appointment.setStatus(AppointmentStatus.BOOKED);
		appointment.getParticipant()
				.add(new AppointmentParticipantComponent()
						.setActor(new Reference().setReference(fullUrl + dto.getPatient().getPatientReferenceNumber()))
						.setStatus(ParticipationStatus.ACCEPTED)
						.setActor(new Reference().setReference(fullUrl + dto.getDoctor().getId()))
						.setStatus(ParticipationStatus.ACCEPTED));
		appointment.setStartElement(new InstantType(dto.getStartDate()));
		appointment.setEndElement(new InstantType(dto.getEndDate()));
		if (Objects.nonNull(dto.getChiefComplaints())) {
			if (dto.getChiefComplaints().size() > 0) {
				appointment
						.addReasonReference(new Reference().setReference(fullUrl + dto.getChiefComplaints().get(0).getId()));
			}
		}
		// appointment.addBasedOn(new
		// Reference().setReference("ServiceRequest/ServiceRequest-01"));
		return appointment;
	}
	
	// Populate FollowUp Appointment Resource
		public static Appointment populateFollowUpAppointmentResource(AppointmentDTO dto) {
			Appointment appointment = new Appointment();
			appointment.setId(dto.getId());
			appointment.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/Appointment");
			appointment.setStatus(AppointmentStatus.BOOKED);
			appointment.getParticipant()
					.add(new AppointmentParticipantComponent()
							.setActor(new Reference().setReference(fullUrl + dto.getSubject()))
							.setStatus(ParticipationStatus.ACCEPTED)
							.setActor(new Reference().setReference(fullUrl + dto.getPerformer()))
							.setStatus(ParticipationStatus.ACCEPTED));
			appointment.setStartElement(new InstantType(dto.getStart()));
			appointment.setEndElement(new InstantType(dto.getEnd()));
			appointment.setDescription(dto.getDescription());
			
			appointment.setServiceCategory(Collections.singletonList( new CodeableConcept(
					new Coding(dto.getServiceCategory().getSystem(), dto.getServiceCategory().getCode(), dto.getServiceCategory().getDisplay()))));
			
			
			
			// Convert serviceType list
			if (dto.getServiceType() != null && !dto.getServiceType().isEmpty()) {
			    List<CodeableConcept> serviceTypeList = dto.getServiceType().stream()
			        .map(code -> new CodeableConcept().addCoding(new Coding(code.getSystem(), code.getCode(), code.getDisplay())))
			        .collect(Collectors.toList());
			    appointment.setServiceType(serviceTypeList);
			}

			// Convert specialty list
			if (dto.getSpecialty() != null && !dto.getSpecialty().isEmpty()) {
			    List<CodeableConcept> specialtyList = dto.getSpecialty().stream()
			        .map(code -> new CodeableConcept().addCoding(new Coding(code.getSystem(), code.getCode(), code.getDisplay())))
			        .collect(Collectors.toList());
			    appointment.setSpecialty(specialtyList);
			}

			// Convert reasonCode list
			if (dto.getReasonCode() != null && !dto.getReasonCode().isEmpty()) {
			    List<CodeableConcept> reasonCodeList = dto.getReasonCode().stream()
			        .map(code -> new CodeableConcept().addCoding(new Coding(code.getSystem(), code.getCode(), code.getDisplay())))
			        .collect(Collectors.toList());
			    appointment.setReasonCode(reasonCodeList);
			}

			return appointment;
		}

	// Populate Diagnostic Report Lab Resource
	public static DiagnosticReport populateDiagonosticReportResource(DiagnosticReportDTO dto) {
		DiagnosticReport diagnosticReport = new DiagnosticReport();
		diagnosticReport.setId(dto.getId());

		diagnosticReport.getMeta().setVersionId("1").setLastUpdatedElement(new InstantType(new Date()))
				.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DiagnosticReportLab");

		if (Objects.nonNull(dto.getStatus()))
			diagnosticReport.setStatus(DiagnosticReportStatus.fromCode(dto.getStatus().toLowerCase()));

		diagnosticReport.setSubject(new Reference(fullUrl + dto.getSubjectId()));

		// not present in DDH
		diagnosticReport.setCode(new CodeableConcept(
				new Coding(dto.getCode().getSystem(), dto.getCode().getCode(), dto.getCode().getDisplay())));

		diagnosticReport.getResultsInterpreter()
				.add(new Reference().setReference(fullUrl + dto.getResultInterpreter().getId())
						.setDisplay(dto.getResultInterpreter().getFullName()));

		diagnosticReport.getPerformer().add(new Reference().setReference(fullUrl + dto.getPerformerId()));

		if (Objects.nonNull(dto.getConclusion())) {
			diagnosticReport.setConclusion(dto.getConclusion());
		}

		diagnosticReport.setEffective(new DateTimeType(dto.getEffectiveDate()));

		diagnosticReport.setIssued(dto.getIssuedAt());

		
		 for (String observation : dto.getResults()) { 
			 diagnosticReport.addResult(new Reference().setReference(fullUrl + observation)); 
		}

		return diagnosticReport;
	}

	// Populate Media Resource
	public static Media populateMediaResource() {
		Media media = new Media();
		media.setId("Media-01");
		media.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/Media");
		media.setStatus(MediaStatus.COMPLETED);
		media.setContent(new Attachment().setContentType("image/jpeg").setDataElement(new Base64BinaryType(
				"/9j/4AAQSkZJRgABAQEASABIAAD/4RBGaHR0cDovL25zLmFkb2JlLmNvbS94YXAvMS4wLwA8P3hwYWNrZXQgYmVnaW49Iu+7vyIgaWQ9Ilc1TTBNcENlaGlIenJlU3pOVGN6a2M5ZCI/PiA8eDp4bXBtZXRhIHhtbG5zOng9ImFkb2JlOm5zOm1ldGEvIiB4OnhtcHRrPSJBZG9iZSBYTVAgQ29yZSA0LjIuMi1jMDYzIDUzLjM1MjYyNCwgMjAwOC8wNy8zMC0xODowNTo0MSAgICAgICAgIj4gPHJkZjpSREYgeG1sbnM6cmRmPSJodHRwOi8vd3d3LnczLm9yZy8xOTk5LzAyLzIyLXJkZi1zeW50YXgtbnMjIj4gPHJkZjpEZXNjcmlwdGlvbiByZGY6YWJvdXQ9IiIgeG1sbnM6eG1wPSJodHRwOi8vbnMuYWRvYmUuY29tL3hhcC8xLjAvIiB4bWxuczpkYz0iaHR0cDovL3B1cmwub3JnL2RjL2VsZW1lbnRzLzEuMS8iIHhtbG5zOnBob3Rvc2hvcD0iaHR0cDovL25zLmFkb2JlLmNvbS9waG90b3Nob3AvMS4wLyIgeG1sbnM6eG1wTU09Imh0dHA6Ly9ucy5hZG9iZS5jb20veGFwLzEuMC9tbS8iIHhtbG5zOnN0RXZ0PSJodHRwOi8vbnMuYWRvYmUuY29tL3hhcC8xLjAvc1R5cGUvUmVzb3VyY2VFdmVudCMiIHhtbG5zOnRpZmY9Imh0dHA6Ly9ucy5hZG9iZS5jb20vdGlmZi8xLjAvIiB4bWxuczpleGlmPSJodHRwOi8vbnMuYWRvYmUuY29tL2V4aWYvMS4wLyIgeG1wOkNyZWF0b3JUb29sPSJBZG9iZSBQaG90b3Nob3AgQ1M0IE1hY2ludG9zaCIgeG1wOkNyZWF0ZURhdGU9IjIwMTAtMDktMTZUMTI6MDg6MjArMTA6MDAiIHhtcDpNb2RpZnlEYXRlPSIyMDEyLTAyLTIyVDIxOjQ3OjUzKzExOjAwIiB4bXA6TWV0YWRhdGFEYXRlPSIyMDEyLTAyLTIyVDIxOjQ3OjUzKzExOjAwIiBkYzpmb3JtYXQ9ImltYWdlL2pwZWciIHBob3Rvc2hvcDpDb2xvck1vZGU9IjMiIHhtcE1NOkluc3RhbmNlSUQ9InhtcC5paWQ6QzA5MTI1MTMwODIwNjgxMThGNjJFN0NBOEIzRUI0RDYiIHhtcE1NOkRvY3VtZW50SUQ9InhtcC5kaWQ6QzA5MTI1MTMwODIwNjgxMThGNjJFN0NBOEIzRUI0RDYiIHhtcE1NOk9yaWdpbmFsRG9jdW1lbnRJRD0ieG1wLmRpZDpDMDkxMjUxMzA4MjA2ODExOEY2MkU3Q0E4QjNFQjRENiIgdGlmZjpPcmllbnRhdGlvbj0iMSIgdGlmZjpYUmVzb2x1dGlvbj0iNzIwMDAwLzEwMDAwIiB0aWZmOllSZXNvbHV0aW9uPSI3MjAwMDAvMTAwMDAiIHRpZmY6UmVzb2x1dGlvblVuaXQ9IjIiIHRpZmY6TmF0aXZlRGlnZXN0PSIyNTYsMjU3LDI1OCwyNTksMjYyLDI3NCwyNzcsMjg0LDUzMCw1MzEsMjgyLDI4MywyOTYsMzAxLDMxOCwzMTksNTI5LDUzMiwzMDYsMjcwLDI3MSwyNzIsMzA1LDMxNSwzMzQzMjs3NEE0OEU0MzU4NDYyNEQyMDI3NzZBRkNGOUU5MTFGQyIgZXhpZjpQaXhlbFhEaW1lbnNpb249Ijc2NiIgZXhpZjpQaXhlbFlEaW1lbnNpb249Ijc3MCIgZXhpZjpDb2xvclNwYWNlPSI2NTUzNSIgZXhpZjpOYXRpdmVEaWdlc3Q9IjM2ODY0LDQwOTYwLDQwOTYxLDM3MTIxLDM3MTIyLDQwOTYyLDQwOTYzLDM3NTEwLDQwOTY0LDM2ODY3LDM2ODY4LDMzNDM0LDMzNDM3LDM0ODUwLDM0ODUyLDM0ODU1LDM0ODU2LDM3Mzc3LDM3Mzc4LDM3Mzc5LDM3MzgwLDM3MzgxLDM3MzgyLDM3MzgzLDM3Mzg0LDM3Mzg1LDM3Mzg2LDM3Mzk2LDQxNDgzLDQxNDg0LDQxNDg2LDQxNDg3LDQxNDg4LDQxNDkyLDQxNDkzLDQxNDk1LDQxNzI4LDQxNzI5LDQxNzMwLDQxOTg1LDQxOTg2LDQxOTg3LDQxOTg4LDQxOTg5LDQxOTkwLDQxOTkxLDQxOTkyLDQxOTkzLDQxOTk0LDQxOTk1LDQxOTk2LDQyMDE2LDAsMiw0LDUsNiw3LDgsOSwxMCwxMSwxMiwxMywxNCwxNSwxNiwxNywxOCwyMCwyMiwyMywyNCwyNSwyNiwyNywyOCwzMDtFNzUyQ0Q2NzMyRDk1MEQ4MTg5N0QyMDYxOEE4MUZGRSI+IDx4bXBNTTpIaXN0b3J5PiA8cmRmOlNlcT4gPHJkZjpsaSBzdEV2dDphY3Rpb249ImNyZWF0ZWQiIHN0RXZ0Omluc3RhbmNlSUQ9InhtcC5paWQ6QzA5MTI1MTMwODIwNjgxMThGNjJFN0NBOEIzRUI0RDYiIHN0RXZ0OndoZW49IjIwMTItMDItMjJUMjE6NDc6NTMrMTE6MDAiIHN0RXZ0OnNvZnR3YXJlQWdlbnQ9IkFkb2JlIFBob3Rvc2hvcCBDUzQgTWFjaW50b3NoIi8+IDwvcmRmOlNlcT4gPC94bXBNTTpIaXN0b3J5PiA8L3JkZjpEZXNjcmlwdGlvbj4gPC9yZGY6UkRGPiA8L3g6eG1wbWV0YT4gICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICA8P3hwYWNrZXQgZW5kPSJ3Ij8+/+EZEEV4aWYAAE1NACoAAAAIAAcBEgADAAAAAQABAAABGgAFAAAAAQAAAGIBGwAFAAAAAQAAAGoBKAADAAAAAQACAAABMQACAAAAHgAAAHIBMgACAAAAFAAAAJCHaQAEAAAAAQAAAKQAAADQAAr8gAAAJxAACvyAAAAnEEFkb2JlIFBob3Rvc2hvcCBDUzQgTWFjaW50b3NoADIwMTI6MDI6MjIgMjE6NDc6NTMAAAOgAQADAAAAAf//AACgAgAEAAAAAQAAAv6gAwAEAAAAAQAAAwIAAAAAAAAABgEDAAMAAAABAAYAAAEaAAUAAAABAAABHgEbAAUAAAABAAABJgEoAAMAAAABAAIAAAIBAAQAAAABAAABLgICAAQAAAABAAAX2gAAAAAAAABIAAAAAQAAAEgAAAAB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t94Y1bG77HIzdpEANfK8HjtjsE9vyO4rTi8c2TsNxdD2PpQB9JzeGPCskg8yzswx6DIGaafBvhNn3f2faZHYEV4EnjGzlAY3zbgOCW6VKnimFz8t+2T330AfQUOi+G7cbI7SxX24qcJobMIgtkSOi4WvndvFNsnAvCW/36F8UW3mg/avm/3qAPodtP0JAXa3swO5OKpu/hRVJYWGB1+UV4TceKYUQt9rO09i1ZA8XacjlWuN340AfRguPCiqtwBYjsDsGfyp48QeG7YNsntk28/KgH9K+bpPGmnc4kOO4qm3jaywThzjoKAPou5+JGiwRsyCWQg4wABWJqPxPkdMWMCICPvvya+f5fHL/MI4Cc9Mmsq48V6lOm0OqD2oA9a1rxq8u5rvUGKdSpauH1LxxAhItFaV/wC8elcLLPLO5eWRnY9yajoA1b/xDqGoEiSYqh/hXisokk5JzRRQAUUUUAFFFFABRRRQAUUUUAFFFFABRRRQAUUUUAFFFFACUUUUALxRkUlFAC5FGRSUUALmjNJRQAuaM0lFAC5ozSUUAGaWkoFAC0UUUAFFFFABRRRQAUUUUAFFFFABRRRQAUAkdDRRQAUZNFFAClmPVifqaSiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigBKKKKACiiigAooooAKKKKACiiigAooooAKBRQKAFooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigBKKKKAP/2Q=="))
				.setTitle("Computed tomography (CT) of head and neck")
				.setCreationElement(new DateTimeType("2020-07-09T11:46:09+05:30")).setLanguage("en-IN"));
		media.setModality(
				new CodeableConcept(new Coding("http://snomed.info/sct", "429858000", "CT of head and neck")));
		media.setBodySite(
				new CodeableConcept(new Coding("http://snomed.info/sct", "774007", "Structure of head and/or neck")));
		media.setSubject(new Reference().setReference("Patient/13026"));
		media.setCreated(new DateTimeType("2020-07-10"));
		return media;
	}

	// Populate Document Reference Resource
	public static DocumentReference populateDocumentReferenceResource(ReportContent dto, PatientData patientData) {

		DocumentReference documentReference = new DocumentReference();
		documentReference.setId(dto.getId());
		documentReference.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DocumentReference");
		documentReference.setStatus(DocumentReferenceStatus.CURRENT);
		documentReference.setDocStatus(ReferredDocumentStatus.FINAL);
		// documentReference
		// .setSubject(new Reference().setReference("Patient/" +
		// patientData.getPatientReferenceNumber()));

		documentReference
				.setType(new CodeableConcept(new Coding("http://snomed.info/sct", "4241000179101", "Laboratory report"))
						.setText(dto.getTitle()));
		documentReference.getContent()
				.add(new DocumentReferenceContentComponent(new Attachment().setContentType(dto.getContentType())
						.setLanguage("en-IN").setTitle(dto.getTitle()).setCreationElement(new DateTimeType(new Date()))
						.setDataElement(new Base64BinaryType(dto.getData()))));

		return documentReference;
	}

	// Populate Encounter Resource
		public static Encounter populateEncounterResource(CareContextData dto) {
			Encounter encounter = new Encounter();
			encounter.setId(dto.getVisitId());

			encounter.setStatus(EncounterStatus.fromCode(dto.getEncounterStatus().toLowerCase()));
			logger.info("EncounterStatus: " + EncounterStatus.fromCode(dto.getEncounterStatus().toLowerCase().toString()));
			logger.info(encounter.getStatus().toString());

			encounter.getMeta().setLastUpdatedElement(new InstantType(new Date()))
					.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/Encounter");

			encounter.getIdentifier().add(new Identifier().setSystem("https://ndhm.in").setValue("S100"));

			if (dto.getTitle().equals("OP")) {
				encounter.setClass_(
						new Coding("http://terminology.hl7.org/CodeSystem/v3-ActCode", "AMB", "ambulatory")
								.setDisplay("Outpatient Visit"));
			} else {
				encounter.setClass_(
						new Coding("http://terminology.hl7.org/CodeSystem/v3-ActCode", "IMP", "Inpatient Encounter")
								.setDisplay("Inpatient Visit"));
			}
			
			encounter.setSubject(new Reference().setReference("urn:uuid:" + dto.getPatient().getPatientReferenceNumber())
					.setDisplay("Patient"));

			encounter.setPeriod(new Period().setStartElement(new DateTimeType(DateUtils.adjustDate2(dto.getStartDate())))
					.setEndElement(new DateTimeType(DateUtils.adjustDate2(dto.getEndDate()))));
			/*
			 * encounter .setHospitalization(new
			 * EncounterHospitalizationComponent().setDischargeDisposition(new
			 * CodeableConcept( new
			 * Coding("http://terminology.hl7.org/CodeSystem/discharge-disposition", "home",
			 * "Home")) .setText("Discharged to Home Care")));
			 */
			return encounter;
		}
		
		
	// Populate Immunization Resource
	public static Immunization populateImmunizationResource(ImmunizationDTO dto) {
		Immunization immunization = new Immunization();
		immunization.setId(dto.getId());
		immunization.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/Immunization");
		immunization.setStatus(ImmunizationStatus.fromCode(dto.getStatus().toLowerCase()));
		immunization.setVaccineCode(new CodeableConcept(new Coding(dto.getVaccineCode().getSystem(),
				dto.getVaccineCode().getCode(), dto.getVaccineCode().getDisplay())));
		immunization.setPatient(new Reference().setReference(fullUrl + dto.getSubjectId()));
		immunization.setOccurrence(new DateTimeType(dto.getOccurence()));
		immunization.setLotNumber(dto.getLotNumber());
		immunization.setPrimarySource(dto.isPrimarySource());

		Reference manufacturerReference = new Reference();
		manufacturerReference.setDisplay(dto.getManufacturer()); // Display name for the manufacturer

		// Set the manufacturer reference in the Immunization object
		immunization.setManufacturer(manufacturerReference);
		immunization.setDoseQuantity(new Quantity(dto.getDoseQuantity()));

		ImmunizationProtocolAppliedComponent component1 = new ImmunizationProtocolAppliedComponent(
				new PositiveIntType(dto.getDoseQuantity()));

		List<ImmunizationProtocolAppliedComponent> protocolList = new ArrayList<>();
		protocolList.add(component1);

		immunization.setProtocolApplied(protocolList);
		return immunization;
	}

	// Populate Immunization Recommendation Resource

	public static ImmunizationRecommendation populateImmunizationRecommendation(ImmunizationRecommendationDTO dto) {
		ImmunizationRecommendation immunizationRecommendation = new ImmunizationRecommendation();

		immunizationRecommendation.setId(dto.getId());

		immunizationRecommendation.setPatient(new Reference().setReference(fullUrl + dto.getSubjectId()));

		immunizationRecommendation.setAuthority(new Reference().setReference(fullUrl + dto.getAuthority()));

		immunizationRecommendation.setDateElement(new DateTimeType(dto.getDate()));

		ImmunizationRecommendationRecommendationComponent immnunizationRecommendationRecommendationComponent = new ImmunizationRecommendationRecommendationComponent();

		immnunizationRecommendationRecommendationComponent
				.addVaccineCode(new CodeableConcept(new Coding(dto.getVaccineCode().getSystem(),
						dto.getVaccineCode().getCode(), dto.getVaccineCode().getDisplay())));

		immnunizationRecommendationRecommendationComponent
				.setForecastStatus(new CodeableConcept(new Coding(dto.getForecastStatus().getSystem(),
						dto.getForecastStatus().getCode(), dto.getForecastStatus().getDisplay())));

		immnunizationRecommendationRecommendationComponent.setDescription(dto.getDescription());

		immnunizationRecommendationRecommendationComponent.setSeries(dto.getSeries());

		immnunizationRecommendationRecommendationComponent
				.setDoseNumber(new PositiveIntType().setValue(dto.getDoseNumber()));

		immnunizationRecommendationRecommendationComponent.setSeriesDoses(new PositiveIntType(dto.getSeriesDoses()));

		immnunizationRecommendationRecommendationComponent.setDoseNumber(new PositiveIntType(dto.getDoseNumber()));

		if (dto.getSupportingImmunization().size() > 0) {
			for (String obj : dto.getSupportingImmunization()) {
				immnunizationRecommendationRecommendationComponent
						.addSupportingImmunization(new Reference().setReference(fullUrl + obj));
			}

		}

		ImmunizationRecommendationRecommendationDateCriterionComponent dateCreationComponet = new ImmunizationRecommendationRecommendationDateCriterionComponent();
		dateCreationComponet.setCode(new CodeableConcept(new Coding(dto.getRecommendedDateCode().getSystem(),
				dto.getRecommendedDateCode().getCode(), dto.getRecommendedDateCode().getDisplay())));

		dateCreationComponet.setValueElement(new DateTimeType(dto.getRecommendedDate()));

		immnunizationRecommendationRecommendationComponent.addDateCriterion(dateCreationComponet);

		immunizationRecommendation.getRecommendation().add(immnunizationRecommendationRecommendationComponent);

		return immunizationRecommendation;
	}

	// Populate Media Resource
	public static Media populateMediaResource(CareContextData dto) {
		Media media = new Media();
		media.setId("Media-01");
		media.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/Media");
		media.setStatus(MediaStatus.COMPLETED);
		media.setContent(new Attachment().setContentType("image/jpeg").setDataElement(new Base64BinaryType(
				"/9j/4AAQSkZJRgABAQEASABIAAD/4RBGaHR0cDovL25zLmFkb2JlLmNvbS94YXAvMS4wLwA8P3hwYWNrZXQgYmVnaW49Iu+7vyIgaWQ9Ilc1TTBNcENlaGlIenJlU3pOVGN6a2M5ZCI/PiA8eDp4bXBtZXRhIHhtbG5zOng9ImFkb2JlOm5zOm1ldGEvIiB4OnhtcHRrPSJBZG9iZSBYTVAgQ29yZSA0LjIuMi1jMDYzIDUzLjM1MjYyNCwgMjAwOC8wNy8zMC0xODowNTo0MSAgICAgICAgIj4gPHJkZjpSREYgeG1sbnM6cmRmPSJodHRwOi8vd3d3LnczLm9yZy8xOTk5LzAyLzIyLXJkZi1zeW50YXgtbnMjIj4gPHJkZjpEZXNjcmlwdGlvbiByZGY6YWJvdXQ9IiIgeG1sbnM6eG1wPSJodHRwOi8vbnMuYWRvYmUuY29tL3hhcC8xLjAvIiB4bWxuczpkYz0iaHR0cDovL3B1cmwub3JnL2RjL2VsZW1lbnRzLzEuMS8iIHhtbG5zOnBob3Rvc2hvcD0iaHR0cDovL25zLmFkb2JlLmNvbS9waG90b3Nob3AvMS4wLyIgeG1sbnM6eG1wTU09Imh0dHA6Ly9ucy5hZG9iZS5jb20veGFwLzEuMC9tbS8iIHhtbG5zOnN0RXZ0PSJodHRwOi8vbnMuYWRvYmUuY29tL3hhcC8xLjAvc1R5cGUvUmVzb3VyY2VFdmVudCMiIHhtbG5zOnRpZmY9Imh0dHA6Ly9ucy5hZG9iZS5jb20vdGlmZi8xLjAvIiB4bWxuczpleGlmPSJodHRwOi8vbnMuYWRvYmUuY29tL2V4aWYvMS4wLyIgeG1wOkNyZWF0b3JUb29sPSJBZG9iZSBQaG90b3Nob3AgQ1M0IE1hY2ludG9zaCIgeG1wOkNyZWF0ZURhdGU9IjIwMTAtMDktMTZUMTI6MDg6MjArMTA6MDAiIHhtcDpNb2RpZnlEYXRlPSIyMDEyLTAyLTIyVDIxOjQ3OjUzKzExOjAwIiB4bXA6TWV0YWRhdGFEYXRlPSIyMDEyLTAyLTIyVDIxOjQ3OjUzKzExOjAwIiBkYzpmb3JtYXQ9ImltYWdlL2pwZWciIHBob3Rvc2hvcDpDb2xvck1vZGU9IjMiIHhtcE1NOkluc3RhbmNlSUQ9InhtcC5paWQ6QzA5MTI1MTMwODIwNjgxMThGNjJFN0NBOEIzRUI0RDYiIHhtcE1NOkRvY3VtZW50SUQ9InhtcC5kaWQ6QzA5MTI1MTMwODIwNjgxMThGNjJFN0NBOEIzRUI0RDYiIHhtcE1NOk9yaWdpbmFsRG9jdW1lbnRJRD0ieG1wLmRpZDpDMDkxMjUxMzA4MjA2ODExOEY2MkU3Q0E4QjNFQjRENiIgdGlmZjpPcmllbnRhdGlvbj0iMSIgdGlmZjpYUmVzb2x1dGlvbj0iNzIwMDAwLzEwMDAwIiB0aWZmOllSZXNvbHV0aW9uPSI3MjAwMDAvMTAwMDAiIHRpZmY6UmVzb2x1dGlvblVuaXQ9IjIiIHRpZmY6TmF0aXZlRGlnZXN0PSIyNTYsMjU3LDI1OCwyNTksMjYyLDI3NCwyNzcsMjg0LDUzMCw1MzEsMjgyLDI4MywyOTYsMzAxLDMxOCwzMTksNTI5LDUzMiwzMDYsMjcwLDI3MSwyNzIsMzA1LDMxNSwzMzQzMjs3NEE0OEU0MzU4NDYyNEQyMDI3NzZBRkNGOUU5MTFGQyIgZXhpZjpQaXhlbFhEaW1lbnNpb249Ijc2NiIgZXhpZjpQaXhlbFlEaW1lbnNpb249Ijc3MCIgZXhpZjpDb2xvclNwYWNlPSI2NTUzNSIgZXhpZjpOYXRpdmVEaWdlc3Q9IjM2ODY0LDQwOTYwLDQwOTYxLDM3MTIxLDM3MTIyLDQwOTYyLDQwOTYzLDM3NTEwLDQwOTY0LDM2ODY3LDM2ODY4LDMzNDM0LDMzNDM3LDM0ODUwLDM0ODUyLDM0ODU1LDM0ODU2LDM3Mzc3LDM3Mzc4LDM3Mzc5LDM3MzgwLDM3MzgxLDM3MzgyLDM3MzgzLDM3Mzg0LDM3Mzg1LDM3Mzg2LDM3Mzk2LDQxNDgzLDQxNDg0LDQxNDg2LDQxNDg3LDQxNDg4LDQxNDkyLDQxNDkzLDQxNDk1LDQxNzI4LDQxNzI5LDQxNzMwLDQxOTg1LDQxOTg2LDQxOTg3LDQxOTg4LDQxOTg5LDQxOTkwLDQxOTkxLDQxOTkyLDQxOTkzLDQxOTk0LDQxOTk1LDQxOTk2LDQyMDE2LDAsMiw0LDUsNiw3LDgsOSwxMCwxMSwxMiwxMywxNCwxNSwxNiwxNywxOCwyMCwyMiwyMywyNCwyNSwyNiwyNywyOCwzMDtFNzUyQ0Q2NzMyRDk1MEQ4MTg5N0QyMDYxOEE4MUZGRSI+IDx4bXBNTTpIaXN0b3J5PiA8cmRmOlNlcT4gPHJkZjpsaSBzdEV2dDphY3Rpb249ImNyZWF0ZWQiIHN0RXZ0Omluc3RhbmNlSUQ9InhtcC5paWQ6QzA5MTI1MTMwODIwNjgxMThGNjJFN0NBOEIzRUI0RDYiIHN0RXZ0OndoZW49IjIwMTItMDItMjJUMjE6NDc6NTMrMTE6MDAiIHN0RXZ0OnNvZnR3YXJlQWdlbnQ9IkFkb2JlIFBob3Rvc2hvcCBDUzQgTWFjaW50b3NoIi8+IDwvcmRmOlNlcT4gPC94bXBNTTpIaXN0b3J5PiA8L3JkZjpEZXNjcmlwdGlvbj4gPC9yZGY6UkRGPiA8L3g6eG1wbWV0YT4gICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICAgICA8P3hwYWNrZXQgZW5kPSJ3Ij8+/+EZEEV4aWYAAE1NACoAAAAIAAcBEgADAAAAAQABAAABGgAFAAAAAQAAAGIBGwAFAAAAAQAAAGoBKAADAAAAAQACAAABMQACAAAAHgAAAHIBMgACAAAAFAAAAJCHaQAEAAAAAQAAAKQAAADQAAr8gAAAJxAACvyAAAAnEEFkb2JlIFBob3Rvc2hvcCBDUzQgTWFjaW50b3NoADIwMTI6MDI6MjIgMjE6NDc6NTMAAAOgAQADAAAAAf//AACgAgAEAAAAAQAAAv6gAwAEAAAAAQAAAwIAAAAAAAAABgEDAAMAAAABAAYAAAEaAAUAAAABAAABHgEbAAUAAAABAAABJgEoAAMAAAABAAIAAAIBAAQAAAABAAABLgICAAQAAAABAAAX2gAAAAAAAABIAAAAAQAAAEgAAAAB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t94Y1bG77HIzdpEANfK8HjtjsE9vyO4rTi8c2TsNxdD2PpQB9JzeGPCskg8yzswx6DIGaafBvhNn3f2faZHYEV4EnjGzlAY3zbgOCW6VKnimFz8t+2T330AfQUOi+G7cbI7SxX24qcJobMIgtkSOi4WvndvFNsnAvCW/36F8UW3mg/avm/3qAPodtP0JAXa3swO5OKpu/hRVJYWGB1+UV4TceKYUQt9rO09i1ZA8XacjlWuN340AfRguPCiqtwBYjsDsGfyp48QeG7YNsntk28/KgH9K+bpPGmnc4kOO4qm3jaywThzjoKAPou5+JGiwRsyCWQg4wABWJqPxPkdMWMCICPvvya+f5fHL/MI4Cc9Mmsq48V6lOm0OqD2oA9a1rxq8u5rvUGKdSpauH1LxxAhItFaV/wC8elcLLPLO5eWRnY9yajoA1b/xDqGoEiSYqh/hXisokk5JzRRQAUUUUAFFFFABRRRQAUUUUAFFFFABRRRQAUUUUAFFFFACUUUUALxRkUlFAC5FGRSUUALmjNJRQAuaM0lFAC5ozSUUAGaWkoFAC0UUUAFFFFABRRRQAUUUUAFFFFABRRRQAUAkdDRRQAUZNFFAClmPVifqaSiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigBKKKKACiiigAooooAKKKKACiiigAooooAKBRQKAFooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigAooooAKKKKACiiigBKKKKAP/2Q=="))
				.setTitle("Computed tomography (CT) of head and neck")
				.setCreationElement(new DateTimeType("2020-07-09T11:46:09+05:30")).setLanguage("en-IN"));
		/*
		 * media.setModality( new CodeableConcept(new Coding("http://snomed.info/sct",
		 * "429858000", "CT of head and neck")));
		 */
		media.setBodySite(
				new CodeableConcept(new Coding("http://snomed.info/sct", "774007", "Structure of head and/or neck")));
		media.setSubject(new Reference().setReference("Patient/" + dto.getPatient().getPatientReferenceNumber()));
		media.setCreated(new DateTimeType("2020-07-10"));
		return media;
	}

	// Populate Medication Request Resource
	public static MedicationRequest populateMedicationRequestResource(PrescriptionDTO dto) {
		logger.info("MedicationRequestResource: " + dto.getDosage().toString());
		MedicationRequest medicationRequest = new MedicationRequest();
		// String id=UUID.randomUUID().toString();
		medicationRequest.setId(dto.getId());

		// medicationRequest.setId(id);

		medicationRequest.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/MedicationRequest");

		medicationRequest.setStatus(MedicationRequestStatus.fromCode(dto.getStatus().toLowerCase()));
		medicationRequest.setIntent(MedicationRequestIntent.fromCode(dto.getIntent().toLowerCase()));

		medicationRequest.setMedication(new CodeableConcept(new Coding("https://ahiresearch.in",
				dto.getDrug().getCode().getCode(), dto.getDrug().getCode().getDisplay()).setDisplay(
						dto.getDrug().getCode().getDisplay())).setText(dto.getDrug().getCode().getDisplay()));
		

		medicationRequest.setSubject(new Reference().setReference(fullUrl + dto.getSubject().getPatientId())
				.setDisplay(dto.getSubject().getFullName()));

		medicationRequest.setAuthoredOnElement(new DateTimeType(dto.getAuthoredOn()));

		medicationRequest.setRequester(new Reference().setReference(fullUrl + dto.getRequester().getId())
				.setDisplay(dto.getRequester().getFullName()));

		/*
		 * medicationRequest.getReasonCode().add(new CodeableConcept( new
		 * Coding("http://snomed.info/sct", "11840006",
		 * "Traveller's Diarrhea (disorder)")));
		 */

		
		 medicationRequest.getReasonCode().add(new CodeableConcept( new
		 Coding(dto.getReason().getSystem(),dto.getReason().getCode(),dto.getReason().getDisplay())));
		 

		for (String reason : dto.getReasonReference()) {
			medicationRequest.getReasonReference().add(new Reference().setReference(fullUrl + reason));
		}

		Map<String, String> periodMapping = Map.of("day", "d", "month", "mo", "week", "wk", "hour", "h", "year", "a",
				"to continue", "a");
		String periodUnit = periodMapping.get(dto.getDosage().getPeriodUnit().toLowerCase());

		/*
		 * String periodUnit = null; if
		 * (dto.getDosage().getPeriodUnit().toLowerCase().equals("day")) { periodUnit =
		 * "d"; } else if
		 * (dto.getDosage().getPeriodUnit().toLowerCase().equals("month")) { periodUnit
		 * = "mo"; } else if
		 * (dto.getDosage().getPeriodUnit().toLowerCase().equals("week")) { periodUnit =
		 * "wk"; } else if
		 * (dto.getDosage().getPeriodUnit().toLowerCase().equals("hour")) { periodUnit =
		 * "h"; } else if (dto.getDosage().getPeriodUnit().toLowerCase().equals("year"))
		 * { periodUnit = "a"; } else if
		 * (dto.getDosage().getPeriodUnit().toLowerCase().equals("to continue")) {
		 * periodUnit = "a"; }
		 */

		logger.info("=====Period Unit value: " + periodUnit);
		logger.info("Dosage Text = " + dto.getDosage().getText());
		medicationRequest.addDosageInstruction(new Dosage().setText(dto.getDosage().getText())
				/*
				 * .addAdditionalInstruction( new CodeableConcept(new
				 * Coding("https://ahiresearch.in",
				 * dto.getDosage().getAdditionalInstruction().getCode(),
				 * dto.getDosage().getAdditionalInstruction().getDisplay())))
				 */
				.setTiming(new Timing().setRepeat(new TimingRepeatComponent()
						.setFrequency(dto.getDosage().getFrequency()).setPeriod(dto.getDosage().getPeriod())
						.setPeriodUnit(UnitsOfTime.fromCode(periodUnit))))
				.setRoute(new CodeableConcept(new Coding(dto.getDosage().getRoute().getSystem(),
						dto.getDosage().getRoute().getCode(), dto.getDosage().getRoute().getDisplay() + " Route")))

		
		  .setMethod(new CodeableConcept(new Coding(dto.getDosage().getMethod().getSystem(),
				  dto.getDosage().getMethod().getCode(),
				  dto.getDosage().getMethod().getDisplay())))
		 );

		return medicationRequest;
	}

	// Populate Medication Statement Resource
	public static MedicationStatement populateMedicationStatementResource(CareContextData dto) {
		MedicationStatement medicationStatement = new MedicationStatement();
		medicationStatement.setId("MedicationStatement-01");
		medicationStatement.getMeta()
				.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/MedicationStatement");
		medicationStatement.setStatus(MedicationStatementStatus.COMPLETED);
		medicationStatement.setMedication(new CodeableConcept(
				new Coding("http://snomed.info/sct", "134463001", "Telmisartan 20 mg oral tablet")));
		medicationStatement.setSubject(new Reference().setReference(fullUrl + dto.getPatient().getPatientId()));
		medicationStatement.setDateAssertedElement(new DateTimeType("2020-02-02T14:58:58.181+05:30"));
		return medicationStatement;
	}

	// Populate Observation Resource
	public static Observation populateObservationResource(CareContextData dto) {
		Observation observation = new Observation();
		observation.setId("Observation-01");
		observation.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/Observation");
		observation.setStatus(ObservationStatus.FINAL);
		observation.setCode(new CodeableConcept(
				new Coding("http://loinc.org", "35200-5", "Cholesterol [Moles/​volume] in Serum or Plasma"))
				.setText("Cholesterol"));
		observation.setValue(new Quantity().setValueElement(new DecimalType("6.3")).setCode("258813002")
				.setUnit("mmol/L").setSystem("http://snomed.info/sct"));
		observation.getReferenceRange().add(
				new ObservationReferenceRangeComponent().setHigh(new Quantity().setValueElement(new DecimalType("6.3"))
						.setCode("258813002").setUnit("mmol/L").setSystem("http://snomed.info/sct")));
		observation.setSubject(new Reference().setReference(fullUrl + dto.getPatient().getPatientReferenceNumber()));
		return observation;
	}

	// Populate Observation Resource
	public static Observation populateObservationResource(ObservationDTO dto) {
		Observation observation = new Observation();
		observation.setId(dto.getId());

		observation.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/Observation");

		observation.setStatus(ObservationStatus.fromCode(dto.getStatus().toLowerCase()));

		// if(dto.getCode().getText()!="Renal Function Test" ||
		// dto.getCode().getText()!="Comment") {
		if (dto.getValue() != null) {
			logger.info("Obs for this iteration" + dto.toString());
			observation.setCode(new CodeableConcept(
					new Coding(dto.getCode().getSystem(), dto.getCode().getCode(), dto.getCode().getDisplay()))
					.setText(dto.getCode().getText()));
		}

		if (dto.getValue() != null) {
			observation.setValue(new Quantity().setValueElement(new DecimalType(dto.getValue().getValue()))
					.setCode(dto.getValue().getCode().getCode()).setUnit(dto.getValue().getCode().getUnit())
					.setSystem(dto.getValue().getCode().getUrl()));
		}

		if (dto.getReferenceRange() != null) {
			// For high value range
			if (dto.getReferenceRange().getHigh() != null) {
				observation.getReferenceRange()
						.add(new ObservationReferenceRangeComponent().setHigh(new Quantity()
								.setValueElement(new DecimalType(dto.getReferenceRange().getHigh().getValue()))
								.setCode(dto.getReferenceRange().getHigh().getCode().getCode())
								.setUnit(dto.getReferenceRange().getHigh().getCode().getUnit())
								.setSystem(dto.getReferenceRange().getHigh().getCode().getUrl())));

			}
			// For low value range
			if (dto.getReferenceRange().getLow() != null) {
				observation.getReferenceRange()
						.add(new ObservationReferenceRangeComponent().setLow(new Quantity()
								.setValueElement(new DecimalType(dto.getReferenceRange().getLow().getValue()))
								.setCode(dto.getReferenceRange().getLow().getCode().getCode())
								.setUnit(dto.getReferenceRange().getLow().getCode().getUnit())
								.setSystem(dto.getReferenceRange().getLow().getCode().getUrl())));
			}
		}

		observation.setSubject(new Reference().setReference(fullUrl + dto.getSubjectId()));

		observation.addPerformer().setReference(fullUrl + dto.getPerformerId());

		return observation;
	}

	// Populate Organization Resource
	public static Organization populateOrganizationResource(OrganizationData org) {
		Organization organization = new Organization();
		// organization.setId("Organization-01");
		organization.setId(org.getId());
		// organization.setId(org.getName());
		// organization.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/Organization");
		organization.getIdentifier().add(new Identifier()
				.setType(new CodeableConcept(
						new Coding("http://loinc.org", "2571-8", "Triglyceride [Mass/volume] in Serum or Plasma")))
				.setSystem("https://facility.ndhm.gov.in").setValue("4567878"));
		organization.setName(org.getName());
		/*
		 * List<ContactPoint> list = new ArrayList<ContactPoint>(); ContactPoint
		 * contact1 = new ContactPoint();
		 * contact1.setSystem(ContactPointSystem.PHONE).setValue("+91 243 2634 1234").
		 * setUse(ContactPointUse.WORK); ContactPoint contact2 = new ContactPoint();
		 * contact2.setSystem(ContactPointSystem.EMAIL).setValue("contact@labs.xyz.org")
		 * .setUse(ContactPointUse.WORK); list.add(contact1); list.add(contact2);
		 */
		// Here we have list of type telecom wheresa FHIR has list of type ContactPoint
		// ????

		List<ContactPoint> telecomList = new ArrayList<ContactPoint>();

		for (Telecom telecom : org.getTelecoms()) {
			ContactPoint cp = new ContactPoint();
			if (telecom.getSystem().equalsIgnoreCase("PHONE")) {
				cp.setSystem(ContactPointSystem.PHONE);
				cp.setValue(telecom.getValue());
				telecomList.add(cp);
			}
		}

		organization.setTelecom(telecomList);
		return organization;
	}

	// Populate Practitioner Role Resource
	public static PractitionerRole populatePractitionerRoleResource(CareContextData dto) {
		PractitionerRole practitionerRole = new PractitionerRole();
		practitionerRole.setId("PractitionerRole-01");
		practitionerRole.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/PractitionerRole");
		practitionerRole.getIdentifier()
				.add(new Identifier()
						.setType(new CodeableConcept(
								new Coding("http://terminology.hl7.org/CodeSystem/v2-0203", "EI", "Employee number")))
						.setValue("23").setSystem("http://www.ndhm.in/practitioners"));
		practitionerRole.setActive(true);
		practitionerRole.setPeriod(new Period().setStartElement(new DateTimeType("2012-01-01"))
				.setEndElement(new DateTimeType("2012-03-31")));
		practitionerRole.setPractitioner(new Reference().setReference("Practitioner/" + dto.getDoctor().getId())
				.setDisplay(dto.getDoctor().getFullName()));
		practitionerRole.setOrganization(new Reference().setReference("Organization/Organization-01"));
		practitionerRole.getCode()
				.add(new CodeableConcept(new Coding("http://snomed.info/sct", "85733003", "General pathologist")));
		practitionerRole.getSpecialty().add(
				new CodeableConcept(new Coding("http://snomed.info/sct", "408443003", "General Medical Practice")));
		practitionerRole.addAvailableTime(new PractitionerRoleAvailableTimeComponent().setAllDay(true)
				.setAvailableStartTimeElement(new TimeType("09:00:00"))
				.setAvailableEndTimeElement(new TimeType("12:00:00")));
		return practitionerRole;
	}

	// Populate Procedure Resource
	public static Procedure populateProcedureResource(ProcedureDTO dto, String procedureId) {
		Procedure procedure = new Procedure();
		procedure.setId(procedureId);

		procedure.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/Procedure");

		procedure.setStatus(ProcedureStatus.fromCode(dto.getStatus().toLowerCase()));

		procedure.setCode(new CodeableConcept(
				new Coding(dto.getCode().getSystem(), dto.getCode().getId(), dto.getCode().getDisplay()))
				.setText(dto.getCode().getText()));

		procedure.setSubject(new Reference().setReference(fullUrl + dto.getSubjectId()));

		procedure.setPerformed(new DateTimeType(dto.getPerformedAt())).addPerformer().getActor()
				.setReference(fullUrl + dto.getPerformerId());

		/*procedure.getComplication()
				.add(new CodeableConcept(new Coding("http://snomed.info/sct", "131148009", "Bleeding")));*/
		/*procedure.getComplication()
		.add(new CodeableConcept(new Coding("http://snomed.info/sct", "131148009", "Bleeding")));*/
     if (dto.getComplications() != null) {
         for (CodeableConceptDTO compDto : dto.getComplications()) {
        if (compDto == null) continue;
        CodeableConcept compConcept = new CodeableConcept(
                new Coding(compDto.getSystem(), compDto.getId(), compDto.getDisplay()))
                .setText(compDto.getText());
        procedure.getComplication().add(compConcept);
        }
       }
		return procedure;
	}

	// Populate Allergy Intolerance Resource
	public static AllergyIntolerance populateAllergyIntoleranceResource(AllergyIntoleranceDTO dto) {
		AllergyIntolerance allergyIntolerance = new AllergyIntolerance();
		allergyIntolerance.setId(dto.getId());
		allergyIntolerance.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/AllergyIntolerance");
		allergyIntolerance.getCode()
				.addCoding(new Coding(dto.getCode().getSystem(), dto.getCode().getCode(), dto.getCode().getDisplay()));
		allergyIntolerance.setPatient(new Reference().setReference(fullUrl + dto.getPatientId()));
		allergyIntolerance.setClinicalStatus(new CodeableConcept(new Coding(dto.getClinicalStatus().getSystem(),
				dto.getClinicalStatus().getCode(), dto.getClinicalStatus().getDisplay())));
		allergyIntolerance.setVerificationStatus(new CodeableConcept(new Coding(dto.getVerificationStatus().getSystem(),
				dto.getVerificationStatus().getCode(),dto.getVerificationStatus().getDisplay())));
		allergyIntolerance.setRecordedDate(dto.getRecordedDate());
		allergyIntolerance.setNote(Collections.singletonList(new Annotation().setText(dto.getNote())));

		return allergyIntolerance;
	}

	// Populate Service Request Resource
	public static ServiceRequest populateServiceRequestResource(ServiceRequestDTO dto, String id) {
		ServiceRequest serviceRequest = new ServiceRequest();
		serviceRequest.setId(id);
		serviceRequest.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ServiceRequest");
		//serviceRequest.setStatus(ServiceRequestStatus.ACTIVE);
		//serviceRequest.setIntent(ServiceRequestIntent.ORIGINALORDER);
		serviceRequest.setStatus(ServiceRequestStatus.fromCode(dto.getStatus().toLowerCase()));
		serviceRequest.setIntent(ServiceRequestIntent.fromCode(dto.getIntent().toLowerCase()));
		
		serviceRequest.setCode(new CodeableConcept(new Coding(dto.getCode().getSystem(),  dto.getCode().getCode(),
				dto.getCode().getDisplay())));
		serviceRequest.setCategory(Collections.singletonList(serviceRequest.getCode()));		
		serviceRequest
				.setSubject(new Reference().setReference(fullUrl + dto.getSubjectId()));
		serviceRequest.setOccurrence(new DateTimeType(dto.getOccurance()));
		serviceRequest.setRequester(new Reference().setReference(fullUrl + dto.getRequesterId()).setDisplay(
				dto.getPerformerName()));
		serviceRequest.setAuthoredOnElement(new DateTimeType(dto.getOccurance()));
		return serviceRequest;
	}
	
	

	// Populate Specimen Resource
	public static Specimen populateSpecimenResource(CareContextData dto) {
		Specimen specimen = new Specimen();
		specimen.setId("Specimen-01");
		specimen.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/Specimen");
		specimen.setType(new CodeableConcept(new Coding("http://snomed.info/sct", "119364003", "Serum specimen")));
		specimen.setSubject(new Reference().setReference("Patient/" + dto.getPatient().getPatientReferenceNumber()));
		specimen.setReceivedTimeElement(new DateTimeType("2015-07-08T06:40:17Z"));
		specimen.setCollection(
				new SpecimenCollectionComponent().setCollected(new DateTimeType("2020-07-08T06:40:17Z")));
		return specimen;
	}

	// Populate Observation/respiratory-rate Resource
	public static Observation populateRespiratoryRateResource(WellnessRecordDTO dto, String respiratoryRateId) {
	    Observation observation = new Observation();
	    observation.setId(respiratoryRateId);
	    observation.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationVitalSigns");
	    observation.getText().setStatus(NarrativeStatus.GENERATED);
	    observation.getText().setDivAsString(
	            "<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Generated Narrative with Details</b></p><p><b>id</b>: respiratory-rate</p><p><b>meta</b>: </p><p><b>status</b>: final</p><p><b>category</b>: Vital Signs <span>(Details : {http://terminology.hl7.org/CodeSystem/observation-category code 'vital-signs' = 'Vital Signs', given as 'Vital Signs'})</span></p><p><b>code</b>: Respiratory rate <span>(Details : {LOINC code '9279-1' = 'Respiratory rate', given as 'Respiratory rate'})</span></p><p><b>subject</b>: <a>Patient/1</a></p><p><b>effective</b>: 29/09/2020</p><p><b>value</b>: 26 breaths/minute<span> (Details: UCUM code /min = '/min')</span></p></div>");
	    observation.setStatus(ObservationStatus.FINAL);
	    observation.addCategory(new CodeableConcept(new Coding(
	            "http://terminology.hl7.org/CodeSystem/observation-category", "vital-signs", "Vital Signs")));
	    observation.addCategory().setText("Vital Signs");
	    observation.setCode(new CodeableConcept(new Coding("http://loinc.org", "9279-1", "Respiratory rate"))
	            .setText("Respiratory rate"));
	    
	    // Initialize a flag to check if we find the "Respiratory-Rate" data
	    boolean foundRespiratoryRate = false;

	    // Iterate over the vital signs in the DTO
	    for (WellnessRecordCore core : dto.getVitalSigns()) {
	        if (core.getVitalCode().equals("RespiratoryRate")) {
	            // If we find the respiratory rate data, set the observation details
	            observation.setSubject(new Reference().setReference(core.getSubjectId()));
	            observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue()))
	                    .setUnit(core.getUnit()).setSystem("http://unitsofmeasure.org").setCode("/min"));
	            observation.setEffective(new DateTimeType(core.getEffectiveDate()));
	            foundRespiratoryRate = true;
	            break; // No need to continue checking once we've found the data
	        }
	    }

	    // If no "Respiratory-Rate" data was found, set a default value
	    if (!foundRespiratoryRate) {
	        observation.setValue(new StringType("No Respiratory data present"));
	    }

	    return observation;
	}


	// Populate Observation/heart-rate Resource
	public static Observation populateHeartRateResource(WellnessRecordDTO dto, String heartRateId) {
	    Observation observation = new Observation();
	    observation.setId(heartRateId);
	    observation.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationVitalSigns");
	    observation.getText().setStatus(NarrativeStatus.GENERATED);
	    observation.getText().setDivAsString(
	            "<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Generated Narrative with Details</b></p><p><b>id</b>: heart-rate</p><p><b>meta</b>: </p><p><b>status</b>: final</p><p><b>category</b>: Vital Signs <span>(Details : {http://terminology.hl7.org/CodeSystem/observation-category code 'vital-signs' = 'Vital Signs', given as 'Vital Signs'})</span></p><p><b>code</b>: Heart rate <span>(Details : {LOINC code '8867-4' = 'Heart rate', given as 'Heart rate'})</span></p><p><b>subject</b>: <a>Patient/1</a></p><p><b>effective</b>: 29/09/2020</p><p><b>value</b>: 44 beats/minute<span> (Details: UCUM code /min = '/min')</span></p></div>");
	    observation.setStatus(ObservationStatus.FINAL);
	    observation.addCategory(new CodeableConcept(new Coding(
	            "http://terminology.hl7.org/CodeSystem/observation-category", "vital-signs", "Vital Signs")));
	    observation.addCategory().setText("Vital Signs");
	    observation.setCode(new CodeableConcept(new Coding("http://loinc.org", "8867-4", "Heart rate"))
	            .setText("Heart rate"));

	    // Initialize a flag to check if we find the "Heart-Rate" data
	    boolean foundHeartRate = false;

	    // Iterate over the vital signs in the DTO
	    for (WellnessRecordCore core : dto.getVitalSigns()) {
	        if (core.getVitalCode().equals("HeartRate")) {
	            // If we find the heart rate data, set the observation details
	            observation.setSubject(new Reference().setReference(core.getSubjectId()));
	            observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue()))
	                    .setUnit(core.getUnit()).setSystem("http://unitsofmeasure.org").setCode("/min"));
	            observation.setEffective(new DateTimeType(core.getEffectiveDate()));
	            foundHeartRate = true;
	            break; // No need to continue checking once we've found the data
	        }
	    }

	    // If no "Heart-Rate" data was found, set a default value
	    if (!foundHeartRate) {
	        observation.setValue(new StringType("No Heart Rate data present"));
	    }

	    return observation;
	}

	// Populate Observation/oxygen-saturation Resource
	public static Observation populateOxygenSaturationResource(WellnessRecordDTO dto, String oxygenSaturationId) {
		Observation observation = new Observation();
		observation.setId(oxygenSaturationId);
		observation.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationVitalSigns");
		observation.getText().setStatus(NarrativeStatus.GENERATED);
		observation.getText().setDivAsString(
				"<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Generated Narrative with Details</b></p><p><b>id</b>: oxygen-saturation</p><p><b>meta</b>: </p><p><b>identifier</b>: o1223435-10</p><p><b>status</b>: final</p><p><b>category</b>: Vital Signs <span>(Details : {http://terminology.hl7.org/CodeSystem/observation-category code 'vital-signs' = 'Vital Signs', given as 'Vital Signs'})</span></p><p><b>code</b>: Oxygen saturation in Arterial blood <span>(Details : {LOINC code '2708-6' = 'Oxygen saturation in Arterial blood', given as 'Oxygen saturation in Arterial blood'}; )</span></p><p><b>subject</b>: <a>Patient/1</a></p><p><b>effective</b>: 29/09/2020 9:30:10 AM</p><p><b>value</b>: 95 %<span> (Details: UCUM code % = '%')</span></p><p><b>interpretation</b>: Normal (applies to non-numeric results) <span>(Details : {http://terminology.hl7.org/CodeSystem/v3-ObservationInterpretation code 'N' = 'Normal', given as 'Normal'})</span></p><p><b>device</b>: <a>DeviceMetric/example</a></p><h3>ReferenceRanges</h3><table><tr><td>-</td><td><b>Low</b></td><td><b>High</b></td></tr><tr><td>*</td><td>90 %<span> (Details: UCUM code % = '%')</span></td><td>99 %<span> (Details: UCUM code % = '%')</span></td></tr></table></div>");
		observation.addIdentifier(
				new Identifier().setSystem("http://goodcare.org/observation/id").setValue("o1223435-10"));
		observation.setStatus(ObservationStatus.FINAL);
		observation.addCategory(new CodeableConcept(new Coding(
				"http://terminology.hl7.org/CodeSystem/observation-category", "vital-signs", "Vital Signs")));
		observation.addCategory().setText("Vital Signs");
		observation.setCode(
				new CodeableConcept(new Coding("http://loinc.org", "2708-6", "Oxygen saturation in Arterial blood"))
						.setText("Oxygen saturation"));
		
		 boolean foundOS = false;

		for (WellnessRecordCore core : dto.getVitalSigns()) {
			if (core.getVitalCode().equals("OxygenSaturation")) {
				observation.setSubject(new Reference().setReference(core.getSubjectId()));
				observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue()))
						.setUnit(core.getUnit()).setSystem("http://unitsofmeasure.org").setCode("%"));
				observation.setEffective(new DateTimeType(core.getEffectiveDate()));
				foundOS = true;
	            break; 
			}
		}
		/*
		 * observation .setValue(new
		 * Quantity().setValue(95).setUnit("%").setSystem("http://unitsofmeasure.org").
		 * setCode("%")); observation.addInterpretation(new CodeableConcept( new
		 * Coding("http://terminology.hl7.org/CodeSystem/v3-ObservationInterpretation",
		 * "N", "Normal")) .setText("Normal (applies to non-numeric results)"));
		 * observation.setDevice(new Reference().setReference("DeviceMetric/example"));
		 * observation.addReferenceRange(new ObservationReferenceRangeComponent()
		 * .setLow(new
		 * Quantity().setValue(90).setUnit("%").setSystem("http://unitsofmeasure.org").
		 * setCode("%")) .setHigh(new
		 * Quantity().setValue(95).setUnit("%").setSystem("http://unitsofmeasure.org").
		 * setCode("%")));
		 */
		
		 if (!foundOS) {
		        observation.setValue(new StringType("No Oxygen data present"));
		    }

		return observation;
	}

	// Populate "Observation/body-temperature Resource
	public static Observation populateBodyTemperatureResource(WellnessRecordDTO dto, String bodyTempId) {
		Observation observation = new Observation();
		observation.setId(bodyTempId);
		observation.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationVitalSigns");
		observation.getText().setStatus(NarrativeStatus.GENERATED);
		observation.getText().setDivAsString(
				"<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Generated Narrative with Details</b></p><p><b>id</b>: body-temperature</p><p><b>meta</b>: </p><p><b>status</b>: final</p><p><b>code</b>: Body surface temperature <span>(Details : {LOINC code '61008-9' = 'Body surface temperature', given as 'Body surface temperature'})</span></p><p><b>subject</b>: <a>Patient/1</a></p><p><b>effective</b>: 2021-03-09</p><p><b>value</b>: 36.5 Cel</p></div>");
		observation.setStatus(ObservationStatus.FINAL);
		observation.setCode(new CodeableConcept(new Coding("http://loinc.org", "61008-9", "Body surface temperature"))
				.setText("Body surface temperature"));
		
		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getVitalSigns()) {
			if (core.getVitalCode().equals("BodyTemperature")) {
				observation.setSubject(new Reference().setReference(core.getSubjectId()));
				observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue()))
						.setUnit(core.getUnit()).setSystem("http://unitsofmeasure.org").setCode("{Cel or degF}"));
				observation.setEffective(new DateTimeType(core.getEffectiveDate()));
				foundVital = true;
		            break; 
			}
		}
		
		 if (!foundVital) {
		        observation.setValue(new StringType("No Body Temperature data present"));
		    }

	

		return observation;
	}

	// Populate Observation/body-height Resource
	public static Observation populateBodyHeightResource(WellnessRecordDTO dto, String bodyHeightId) {
		Observation observation = new Observation();
		observation.setId(bodyHeightId);
		observation.getMeta()
				.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationBodyMeasurement");
		observation.getText().setStatus(NarrativeStatus.GENERATED);
		observation.getText().setDivAsString(
				"<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Generated Narrative with Details</b></p><p><b>id</b>: body-height</p><p><b>meta</b>: </p><p><b>status</b>: final</p><p><b>category</b>: Vital Signs <span>(Details : {http://terminology.hl7.org/CodeSystem/observation-category code 'vital-signs' = 'Vital Signs', given as 'Vital Signs'})</span></p><p><b>code</b>: Body height <span>(Details : {LOINC code '8302-2' = 'Body height', given as 'Body height'})</span></p><p><b>subject</b>: <a>Patient/1</a></p><p><b>effective</b>: 29/09/2020</p><p><b>value</b>: 66.899999999999991 in<span> (Details: UCUM code [in_i] = 'in_i')</span></p></div>");
		observation.setStatus(ObservationStatus.FINAL);
		observation.addCategory(new CodeableConcept(new Coding(
				"http://terminology.hl7.org/CodeSystem/observation-category", "vital-signs", "Vital Signs")));
		observation.addCategory().setText("Vital Signs");
		observation.setCode(
				new CodeableConcept(new Coding("http://loinc.org", "8302-2", "Body height")).setText("Body height"));

		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getBodyMeasurement()) {
			if (core.getVitalCode().equals("BodyHeight")) {
				observation.setSubject(new Reference().setReference(core.getSubjectId()));
				observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue()))
						.setUnit(core.getUnit()).setSystem("http://unitsofmeasure.org").setCode("{[in_us],cm,m}"));
				observation.setEffective(new DateTimeType(core.getEffectiveDate()));
				foundVital = true;
	            break; 
			}
		}
		
		if (!foundVital) {
	        observation.setValue(new StringType("No Body Height data present"));
	    }
		return observation;
	}

	// Populate Observation/body-weight Resource
	public static Observation populateBodyWeightResource(WellnessRecordDTO dto, String bodyWeightId) {
		Observation observation = new Observation();
		observation.setId(bodyWeightId);
		observation.getMeta()
				.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationBodyMeasurement");
		observation.getText().setStatus(NarrativeStatus.GENERATED);
		observation.getText().setDivAsString(
				"<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Generated Narrative with Details</b></p><p><b>id</b>: body-weight</p><p><b>status</b>: final</p><p><b>category</b>: Vital Signs <span>(Details : {http://terminology.hl7.org/CodeSystem/observation-category code 'vital-signs' = 'Vital Signs', given as 'Vital Signs'})</span></p><p><b>code</b>: Body Weight <span>(Details : {LOINC code '29463-7' = 'Body weight', given as 'Body Weight'};)</span></p><p><b>subject</b>: <a>Patient/1</a></p><p><b>effective</b>: 29/09/2020</p><p><b>value</b>: 185 lbs<span> (Details: UCUM code [lb_av] = 'lb_av')</span></p></div>");
		observation.setStatus(ObservationStatus.FINAL);
		observation.addCategory(new CodeableConcept(new Coding(
				"http://terminology.hl7.org/CodeSystem/observation-category", "vital-signs", "Vital Signs")));
		observation.setCode(
				new CodeableConcept(new Coding("http://loinc.org", "29463-7", "Body weight")).setText("Body weight"));

		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getBodyMeasurement()) {
			if (core.getVitalCode().equals("BodyWeight")) {
				observation.setSubject(new Reference().setReference(core.getSubjectId()));
				observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue()))
						.setUnit(core.getUnit()).setSystem("http://unitsofmeasure.org").setCode("{[lb_av],kg,g}"));
				observation.setEffective(new DateTimeType(core.getEffectiveDate()));
				foundVital = true;
	            break; 
			}
		}
		
		if (!foundVital) {
	        observation.setValue(new StringType("No Body Weight data present"));
	    }
		return observation;
	}

	// Populate Observation/bmi Resource
	public static Observation populateBMIResource(WellnessRecordDTO dto, String bmiId) {
		Observation observation = new Observation();
		observation.setId(bmiId);
		observation.getMeta()
				.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationBodyMeasurement");
		observation.getText().setStatus(NarrativeStatus.GENERATED);
		observation.getText().setDivAsString(
				"<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Generated Narrative with Details</b></p><p><b>id</b>: bmi</p><p><b>meta</b>: </p><p><b>status</b>: final</p><p><b>category</b>: Vital Signs <span>(Details : {http://terminology.hl7.org/CodeSystem/observation-category code 'vital-signs' = 'Vital Signs', given as 'Vital Signs'})</span></p><p><b>code</b>: BMI <span>(Details : {LOINC code '39156-5' = 'Body mass index (BMI) [Ratio]', given as 'Body mass index (BMI) [Ratio]'})</span></p><p><b>subject</b>: <a>Patient/1</a></p><p><b>effective</b>: 29/09/2020</p><p><b>value</b>: 16.2 kg/m2<span> (Details: UCUM code kg/m2 = 'kg/m2')</span></p></div>");
		observation.setStatus(ObservationStatus.FINAL);
		observation.addCategory(new CodeableConcept(
				new Coding("http://terminology.hl7.org/CodeSystem/observation-category", "vital-signs", "Vital Signs"))
				.setText("vital Signs"));
		observation
				.setCode(new CodeableConcept(new Coding("http://loinc.org", "29463-7", "Body weight")).setText("BMI"));
		
		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getBodyMeasurement()) {
			if (core.getVitalCode().equals("BodyMassIndex")) {
				observation.setSubject(new Reference().setReference(core.getSubjectId()));
				observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue()))
						.setUnit(core.getUnit()).setSystem("http://unitsofmeasure.org").setCode("kg/m2"));
				observation.setEffective(new DateTimeType(core.getEffectiveDate()));
				foundVital = true;
	            break; 
			}
		}
		
		if (!foundVital) {
	        observation.setValue(new StringType("No Body Mass Index data present"));
	    }
		return observation;
	}

	// Populate Observation/stepCount Resource
	public static Observation populateStepCountResource(WellnessRecordDTO dto, String stepCountId) {
		Observation observation = new Observation();
		observation.setId(stepCountId);
		observation.getMeta()
				.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationPhysicalActivity");
		observation.getText().setStatus(NarrativeStatus.GENERATED);
		observation.getText().setDivAsString(
				"<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Narrative with Details</b></p><p><b>id</b>: StepCount</p><p><b>status</b>: final</p><p><b>code</b>: Number of steps in unspecified time Pedometer <span>(Details : LOINC code '55423-8' = 'Number of steps in unspecified time Pedometer', given as 'Number of steps in unspecified time Pedometer')</span></p><p><b>subject</b>: ABC</p><p><b>performer</b>: Dr. DEF, MD</p><p><b>value</b>: 10000 steps</p></div>");
		observation.setStatus(ObservationStatus.FINAL);
		observation.setCode(new CodeableConcept(
				new Coding("http://loinc.org", "55423-8", "Number of steps in unspecified time Pedometer"))
				.setText("Number of steps in unspecified time Pedometer"));
		
		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getPhysicalActivity()) {
			if (core.getVitalCode().equals("StepCount")) {
				observation.setSubject(new Reference().setReference(core.getSubjectId()));
				observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue()))
						.setUnit(core.getUnit()).setSystem("http://unitsofmeasure.org").setCode("km"));
				observation.setEffective(new DateTimeType(core.getEffectiveDate()));
				foundVital = true;
	            break; 
			}
		}
		
		if (!foundVital) {
	        observation.setValue(new StringType("No Step Count data present"));
	    }
		return observation;
	}

	// Populate "Observation/CaloriesBurned" Resource
	public static Observation populateCaloriesBurnedResource(WellnessRecordDTO dto, String caloriesId) {
		Observation observation = new Observation();
		observation.setId(caloriesId);
		observation.getMeta()
				.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationPhysicalActivity");
		observation.getText().setStatus(NarrativeStatus.GENERATED);
		observation.getText().setDivAsString(
				"<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Narrative with Details</b></p><p><b>id</b>: CaloriesBurned</p><p><b>status</b>: final</p><p><b>code</b>: Calories burned <span>(Details : LOINC code '41981-2' = 'Calories burned', given as 'Calories burned')</span></p><p><b>subject</b>: ABC</p><p><b>performer</b>: Dr. DEF, MD</p><p><b>value</b>: 800 kcal<span> (Details: UCUM code kcal = 'kcal')</span></p></div>");
		observation.setStatus(ObservationStatus.FINAL);
		observation.setCode(new CodeableConcept(new Coding("http://loinc.org", "41981-2", "Calories burned"))
				.setText("Calories burned"));

		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getPhysicalActivity()) {
			if (core.getVitalCode().equals("CaloriesBurned")) {
				observation.setSubject(new Reference().setReference(core.getSubjectId()));
				observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue()))
						.setUnit(core.getUnit()).setSystem("http://unitsofmeasure.org").setCode("kcal"));
				observation.setEffective(new DateTimeType(core.getEffectiveDate()));
				foundVital = true;
	            break; 
			}
		}
		
		if (!foundVital) {
	        observation.setValue(new StringType("No data present"));
	    }
		return observation;
	}

	// Populate "Observation/SleepDuration" Resource
	public static Observation populateSleepDurationResource(WellnessRecordDTO dto, String sleepDurationId) {
		Observation observation = new Observation();
		observation.setId(sleepDurationId);
		observation.getMeta()
				.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationPhysicalActivity");
		observation.getText().setStatus(NarrativeStatus.GENERATED);
		observation.getText().setDivAsString(
				"<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Narrative with Details</b></p><p><b>id</b>: SleepDuration</p><p><b>status</b>: final</p><p><b>code</b>: Number of steps in unspecified time Pedometer <span>(Details : LOINC code '93832-4' = 'Sleep duration', given as 'Sleep duration')</span></p><p><b>subject</b>: ABC</p><p><b>value</b>: 8 h<span> (Details: UCUM code h = 'hours')</span></p></div>");
		observation.setStatus(ObservationStatus.FINAL);
		observation.setCode(new CodeableConcept(new Coding("http://loinc.org", "93832-4", "Sleep duration"))
				.setText("Sleep duration"));

		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getPhysicalActivity()) {
			if (core.getVitalCode().equals("SleepDuration")) {
				observation.setSubject(new Reference().setReference(core.getSubjectId()));
				observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue()))
						.setUnit(core.getUnit()).setSystem("http://unitsofmeasure.org").setCode("h"));
				observation.setEffective(new DateTimeType(core.getEffectiveDate()));
				foundVital = true;
	            break; 
			}
		}
		
		if (!foundVital) {
	        observation.setValue(new StringType("No Sleep duration data present"));
	    }
		return observation;
	}

	// Populate "Observation/BodyFatMass" Resource
	public static Observation populateBodyFatMassResource(WellnessRecordDTO dto, String bodyFatMassId) {
		Observation observation = new Observation();
		observation.setId(bodyFatMassId);
		observation.getMeta()
				.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationGeneralAssessment");
		observation.getText().setStatus(NarrativeStatus.GENERATED);
		observation.getText().setDivAsString(
				"<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Narrative with Details</b></p><p><b>id</b>: BodyFatMass</p><p><b>status</b>: final</p><p><b>code</b>: Body fat [Mass] Calculated <span>(Details : LOINC code '73708-0' = 'Body fat [Mass] Calculated', given as 'Body fat [Mass] Calculated')</span></p><p><b>subject</b>: ABC</p><p><b>performer</b>: Dr. DEF, MD</p><p><b>value</b>: 11 kg<span> (Details: UCUM code kg = 'kg')</span></p></div>");
		observation.setStatus(ObservationStatus.FINAL);
		observation.setCode(new CodeableConcept(new Coding("http://loinc.org", "73708-0", "Body fat [Mass] Calculated"))
				.setText("Body fat [Mass] Calculated"));
		
		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getGeneralAssessment()) {
			if (core.getVitalCode().equals("BodyFatMass")) {
				observation.setSubject(new Reference().setReference(core.getSubjectId()));
				observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue()))
						.setUnit(core.getUnit()).setSystem("http://unitsofmeasure.org").setCode("kg"));
				observation.setEffective(new DateTimeType(core.getEffectiveDate()));
				foundVital = true;
	            break; 
			}
		}
		
		if (!foundVital) {
	        observation.setValue(new StringType("No Body Fat Mass data present"));
	    }
		return observation;
	}

	// Populate "Observation/BloodGlucose" Resource
	public static Observation populateBloodGlucoseResource(WellnessRecordDTO dto, String bloodGlucoseId) {
		Observation observation = new Observation();
		observation.setId(bloodGlucoseId);
		observation.getMeta()
				.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationGeneralAssessment");
		observation.getText().setStatus(NarrativeStatus.GENERATED);
		observation.getText().setDivAsString(
				"<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Narrative with Details</b></p><p><b>id</b>: BloodGlucose</p><p><b>status</b>: final</p><p><b>code</b>: Glucose [Mass/volume] in Blood <span>(Details : LOINC code '2339-0' = 'Glucose [Mass/volume] in Blood', given as 'Glucose [Mass/volume] in Blood')</span></p><p><b>subject</b>: ABC</p><p><b>value</b>: 142 mg/dL<span> (Details: UCUM code mg/dL = 'mg/dL')</span></p></div>");
		observation.setStatus(ObservationStatus.FINAL);
		observation
				.setCode(new CodeableConcept(new Coding("http://loinc.org", "2339-0", "Glucose [Mass/volume] in Blood"))
						.setText("Glucose [Mass/volume] in Blood"));
		
		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getGeneralAssessment()) {
			if (core.getVitalCode().equals("BloodGlucose")) {
				observation.setSubject(new Reference().setReference(core.getSubjectId()));
				observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue()))
						.setUnit(core.getUnit()).setSystem("http://unitsofmeasure.org").setCode("mg/dL"));
				observation.setEffective(new DateTimeType(core.getEffectiveDate()));
				foundVital = true;
	            break; 
			}
		}
		
		if (!foundVital) {
	        observation.setValue(new StringType("No Glucose data present"));
	    }
		return observation;
	}

	// Populate "Observation/FluidIntake" Resource
	public static Observation populateFluidIntakeResource(WellnessRecordDTO dto, String fluidIntakeId) {
		Observation observation = new Observation();
		observation.setId(fluidIntakeId);
		observation.getMeta()
				.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationGeneralAssessment");
		observation.getText().setStatus(NarrativeStatus.GENERATED);
		observation.getText().setDivAsString(
				"<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Narrative with Details</b></p><p><b>id</b>: FluidIntake</p><p><b>status</b>: final</p><p><b>code</b>: Fluid intake oral Estimated <span>(Details : LOINC code '8999-5' = 'Fluid intake oral Estimated', given as 'Fluid intake oral Estimated')</span></p><p><b>subject</b>: ABC</p><p><b>value</b>: 3 Litres</p></div>");
		observation.setStatus(ObservationStatus.FINAL);
		observation.setCode(new CodeableConcept(new Coding("http://loinc.org", "8999-5", "Fluid intake oral Estimated"))
				.setText("Fluid intake oral Estimated"));
		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getGeneralAssessment()) {
			if (core.getVitalCode().equals("FluidIntake")) {
				observation.setSubject(new Reference().setReference(core.getSubjectId()));
				observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue()))
						.setUnit(core.getUnit()).setSystem("http://unitsofmeasure.org").setCode("mmol/l"));
				observation.setEffective(new DateTimeType(core.getEffectiveDate()));
				foundVital = true;
	            break; 
			}
		}
		
		if (!foundVital) {
	        observation.setValue(new StringType("No Fluid intake data present"));
	    }
		return observation;
	}

	// Populate "Observation/CalorieIntake" Resource
	public static Observation populateCalorieIntakeResource(WellnessRecordDTO dto, String caloriesIntakeId) {
		Observation observation = new Observation();
		observation.setId(caloriesIntakeId);
		observation.getMeta()
				.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationGeneralAssessment");
		observation.getText().setStatus(NarrativeStatus.GENERATED);
		observation.getText().setDivAsString(
				"<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Narrative with Details</b></p><p><b>id</b>: CalorieIntake</p><p><b>status</b>: final</p><p><b>code</b>: Calorie intake total <span>(Details : LOINC code '9052-2' = 'Calorie intake total', given as 'Calorie intake total')</span></p><p><b>subject</b>: ABC</p><p><b>value</b>: 1750 kcal<span> (Details: UCUM code kcal = 'kcal')</span></p></div>");
		observation.setStatus(ObservationStatus.FINAL);
		observation.setCode(new CodeableConcept(new Coding("http://loinc.org", "9052-2", "Calorie intake total"))
				.setText("Calorie intake total"));

		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getGeneralAssessment()) {
			if (core.getVitalCode().equals("CalorieIntake")) {
				observation.setSubject(new Reference().setReference(core.getSubjectId()));
				observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue()))
						.setUnit(core.getUnit()).setSystem("http://unitsofmeasure.org").setCode("kcal"));
				observation.setEffective(new DateTimeType(core.getEffectiveDate()));
				foundVital = true;
	            break; 
			}
		}
		
		if (!foundVital) {
	        observation.setValue(new StringType("No Calorie Intake data present"));
	    }
		return observation;
	}

	// Populate "Observation/AgeOfMenarche" Resource
	public static Observation populateAgeOfMenarcheResource(WellnessRecordDTO dto, String ageOfMenarcheId) {
		Observation observation = new Observation();
		observation.setId(ageOfMenarcheId);
		observation.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationWomenHealth");
		observation.getText().setStatus(NarrativeStatus.GENERATED);
		observation.getText().setDivAsString(
				"<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Narrative with Details</b></p><p><b>id</b>: AgeOfMenarche</p><p><b>status</b>: final</p><p><b>code</b>: Age at menarche <span>(Details : LOINC code '42798-9' = 'Age at menarche', given as 'Age at menarche')</span></p><p><b>subject</b>: ABC</p><p><b>value</b>: 14 age</p></div>");
		observation.setStatus(ObservationStatus.FINAL);
		observation.setCode(new CodeableConcept(new Coding("http://loinc.org", "42798-9", "Age at menarche"))
				.setText("Age at menarche"));

		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getWomenHealth()) {
			if (core.getVitalCode().equals("AgeOfMenarche")) {
				observation.setSubject(new Reference().setReference(core.getSubjectId()));
				observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue())).setUnit("age")
						.setSystem("http://unitsofmeasure.org").setCode("{age}"));
				observation.setEffective(new DateTimeType(core.getEffectiveDate()));
				foundVital = true;
	            break; 
			}
		}
		
		if (!foundVital) {
	        observation.setValue(new StringType("No Age of menarche data present"));
	    }
		return observation;
	}

	// Populate "Observation/LastMenstrualPeriod" Resource
	public static Observation populateLastMenstrualPeriodResource(WellnessRecordDTO dto, String lastMensturalPeriodId) {
		Observation observation = new Observation();
		observation.setId(lastMensturalPeriodId);
		observation.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationWomenHealth");
		observation.getText().setStatus(NarrativeStatus.GENERATED);
		observation.getText().setDivAsString(
				"<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Generated Narrative with Details</b></p><p><b>id</b>: LastMenstrualPeriod</p><p><b>meta</b>: </p><p><b>status</b>: final</p><p><b>code</b>: Last menstrual period start date <span>(Details : {LOINC code '8665-2' = 'Last menstrual period start date', given as 'Last menstrual period start date'})</span></p><p><b>subject</b>: <a>Patient/1</a></p><p><b>effective</b>: 2020-11-14</p><p><b>value</b>: 110120 MMDDYY</p></div>");
		observation.setStatus(ObservationStatus.FINAL);
		observation.setCode(
				new CodeableConcept(new Coding("http://loinc.org", "8665-2", "Last menstrual period start date"))
						.setText("Last menstrual period start date"));

		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getWomenHealth()) {
			if (core.getVitalCode().equals("LastMenstrualPeriod")) {
				observation.setSubject(new Reference().setReference(core.getSubjectId()));
				observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue())).setUnit("MMDDYY")
						.setSystem("http://unitsofmeasure.org").setCode("{MMDDYY}"));
				observation.setEffective(new DateTimeType(core.getEffectiveDate()));
				foundVital = true;
	            break; 
			}
		}
		
		if (!foundVital) {
	        observation.setValue(new StringType("No Last Menstrual period data present"));
	    }
		return observation;
	}

	// Populate "Observation/DietType" Resource
	public static Observation populateDietTypeResource(WellnessRecordDTO dto, String dietTypeId) {
		Observation observation = new Observation();
		observation.setId(dietTypeId);
		observation.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationLifestyle");
		observation.getText().setStatus(NarrativeStatus.GENERATED);
		observation.getText().setDivAsString(
				"<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Narrative with Details</b></p><p><b>id</b>: DietType</p><p><b>status</b>: final</p><p><b>code</b>: Diet [Type] <span>(Details : LOINC code '81663-7' = 'Diet [Type]', given as 'Diet [Type]')</span></p><p><b>subject</b>: ABC</p><p><b>value</b>: Vegan<span> (Details: SNOMED CT code 24930006 = 'Vegan', given as 'Vegan')</span></p></div>");
		observation.setStatus(ObservationStatus.FINAL);

		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getLifestyle()) {
			if (core.getVitalCode().equals("DietType")) {
				observation.setSubject(new Reference().setReference(core.getSubjectId()));
				observation.getValueCodeableConcept()
						.addCoding(new Coding("http://snomed.info/sct", "24930006", core.getVitalValue()))
						.setText(core.getVitalValue());
				observation.setEffective(new DateTimeType(core.getEffectiveDate()));
				foundVital = true;
	            break; 
			}
		}
		
		if (!foundVital) {
	        observation.setValue(new StringType("No Diet type data present"));
	    }
		return observation;
	}

	// Populate "Observation/TobaccoSmokingStatus" Resource
	public static Observation populateTobaccoSmokingStatusResource(WellnessRecordDTO dto,
			String tobaccoSmokingStatusId) {
		Observation observation = new Observation();
		observation.setId(tobaccoSmokingStatusId);
		observation.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationLifestyle");
		observation.getText().setStatus(NarrativeStatus.GENERATED);
		observation.setCode(new CodeableConcept(
				new Coding("http://snomed.info/sct", "365981007", "Finding of tobacco smoking behavior"))
				.setText("Finding of tobacco smoking behavior"));

		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getLifestyle()) {
			if (core.getVitalCode().equals("TobaccoSmokingStatus")) {
				observation.setSubject(new Reference().setReference(core.getSubjectId()));
				observation
						.getValueCodeableConcept().addCoding(new Coding("http://snomed.info/sct",
								getTobaccoSmokingStatusCode(core), getTobaccoSmokingStatusText(core)))
						.setText(core.getVitalValue());
				observation.setEffective(new DateTimeType(core.getEffectiveDate()));
				foundVital = true;
	            break; 
			}
		}

		if (!foundVital) {
	        observation.setValue(new StringType("No Tobacco Smoking Status data present"));
	    }
		return observation;
	}

	private static String getTobaccoSmokingStatusText(WellnessRecordCore core) {
		// Return the tobacco smoking status text based on the value from core
		return core.getVitalValue(); // e.g., "Never smoked tobacco", "Smoker", "Ex-smoker"
	}

	private static String getTobaccoSmokingStatusCode(WellnessRecordCore core) {
		// Return SNOMED CT code for tobacco smoking status based on the core value
		if (core.getVitalValue().equalsIgnoreCase("Never smoked tobacco")) {
			return "266919005"; // SNOMED CT code for "Never smoked tobacco"
		} else if (core.getVitalValue().equalsIgnoreCase("Smoker")) {
			return "266927001"; // SNOMED CT code for "Smoker"
		} else if (core.getVitalValue().equalsIgnoreCase("Ex-smoker")) {
			return "266926004"; // SNOMED CT code for "Ex-smoker"
		} else {
			return "UNKNOWN"; // Default code if value is not recognized
		}
	}

	// Populate "Observation/blood-pressure" Resource
	public static Observation populateBloodPressureResource1(WellnessRecordDTO dto, String bpId) {
		Observation observation = new Observation();
		observation.setId(bpId);
		observation.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationVitalSigns");
		observation.getText().setStatus(NarrativeStatus.GENERATED);
		/*
		 * observation.getText().setDivAsString(
		 * "<div xmlns=\"http://www.w3.org/1999/xhtml\"><p><b>Generated Narrative with Details</b></p><p><b>id</b>: blood-pressure</p><p><b>meta</b>: </p><p><b>identifier</b>: urn:uuid:187e0c12-8dd2-67e2-99b2-bf273c878281</p><p><b>basedOn</b>: </p><p><b>status</b>: final</p><p><b>category</b>: Vital Signs <span>(Details : {http://terminology.hl7.org/CodeSystem/observation-category code 'vital-signs' = 'Vital Signs', given as 'Vital Signs'})</span></p><p><b>code</b>: Blood pressure systolic &amp; diastolic <span>(Details : {LOINC code '85354-9' = 'Blood pressure panel with all children optional', given as 'Blood pressure panel with all children optional'})</span></p><p><b>subject</b>: <a>Patient/1</a></p><p><b>effective</b>: 29/09/2020</p><p><b>performer</b>: <a>Practitioner/1</a></p><p><b>interpretation</b>: Below low normal <span>(Details : {http://terminology.hl7.org/CodeSystem/v3-ObservationInterpretation code 'L' = 'Low', given as 'low'})</span></p><p><b>bodySite</b>: Right arm <span>(Details : {SNOMED CT code '368209003' = 'Right upper arm', given as 'Right arm'})</span></p><blockquote><p><b>component</b></p><p><b>code</b>: Systolic blood pressure <span>(Details : {LOINC code '8480-6' = 'Systolic blood pressure', given as 'Systolic blood pressure'};)</span></p><p><b>value</b>: 107 mmHg<span> (Details: UCUM code mm[Hg] = 'mmHg')</span></p><p><b>interpretation</b>: Normal <span>(Details : {http://terminology.hl7.org/CodeSystem/v3-ObservationInterpretation code 'N' = 'Normal', given as 'normal'})</span></p></blockquote><blockquote><p><b>component</b></p><p><b>code</b>: Diastolic blood pressure <span>(Details : {LOINC code '8462-4' = 'Diastolic blood pressure', given as 'Diastolic blood pressure'})</span></p><p><b>value</b>: 60 mmHg<span> (Details: UCUM code mm[Hg] = 'mmHg')</span></p><p><b>interpretation</b>: Below low normal <span>(Details : {http://terminology.hl7.org/CodeSystem/v3-ObservationInterpretation code 'L' = 'Low', given as 'low'})</span></p></blockquote></div>"
		 * ); observation.addIdentifier(new Identifier().setSystem("urn:ietf:rfc:3986")
		 * .setValue("urn:uuid:187e0c12-8dd2-67e2-99b2-bf273c878281"));
		 */
		observation.setStatus(ObservationStatus.FINAL);
		observation.addCategory(new CodeableConcept(new Coding(
				"http://terminology.hl7.org/CodeSystem/observation-category", "vital-signs", "Vital Signs")));
		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getVitalSigns()) {

			observation.setSubject(new Reference().setReference(core.getSubjectId()));
			observation.setEffective(new DateTimeType(core.getEffectiveDate()));

			observation.addInterpretation(new CodeableConcept(
					new Coding("http://terminology.hl7.org/CodeSystem/v3-ObservationInterpretation", "L", "low"))
					.setText("Below low normal"));
			observation.getBodySite().addCoding(new Coding("http://snomed.info/sct", "368209003", "Right arm"));
			List<ObservationComponentComponent> componentList = observation.getComponent();

			if (core.getVitalCode().equals("SystolicBloodPressure")) {
				ObservationComponentComponent component = new ObservationComponentComponent();
				component.setCode(
						new CodeableConcept(new Coding("http://loinc.org", "8480-6", "Systolic blood pressure")));
				component.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue())).setUnit(core.getUnit())
						.setSystem("http://unitsofmeasure.org").setCode("mm[Hg]"));
				component.addInterpretation(new CodeableConcept(
						new Coding("http://terminology.hl7.org/CodeSystem/v3-ObservationInterpretation", "N", "normal"))
						.setText("Normal"));
				componentList.add(component);
				foundVital = true;
	            break; 
			}

			if (core.getVitalCode().equals("DiastolicBloodPressure")) {
				ObservationComponentComponent component1 = new ObservationComponentComponent();
				component1.setCode(
						new CodeableConcept(new Coding("http://loinc.org", "8462-4", "Diastolic blood pressure")));
				component1.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue()))
						.setUnit(core.getUnit()).setSystem("http://unitsofmeasure.org").setCode("mm[Hg]"));
				component1.addInterpretation(new CodeableConcept(
						new Coding("http://terminology.hl7.org/CodeSystem/v3-ObservationInterpretation", "L", "low"))
						.setText("Below low normal"));
				componentList.add(component1);
				foundVital = true;
	            break; 

			}
		}
		
		if (!foundVital) {
	        observation.setValue(new StringType("No BP data present"));
	    }
		return observation;
	}

	public static Observation populateSystolicBloodPressureResource(WellnessRecordDTO dto, String bpId) {

		Observation observation = new Observation();
		observation.setId(bpId);
		observation.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationVitalSigns");
		observation.getText().setStatus(NarrativeStatus.GENERATED);

		observation.addCategory(new CodeableConcept(new Coding(
				"http://terminology.hl7.org/CodeSystem/observation-category", "vital-signs", "Vital Signs")));

		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getVitalSigns()) {
			observation.setSubject(new Reference().setReference(core.getSubjectId()));
			observation.setEffective(new DateTimeType(core.getEffectiveDate()));

			// Check for systolic blood pressure
			if (core.getVitalCode().equals("SystolicBloodPressure")) {
				observation.setCode(
						new CodeableConcept(new Coding("http://loinc.org", "8480-6", "Systolic Blood Pressure")));
				observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue()))
						.setUnit(core.getUnit()).setSystem("http://unitsofmeasure.org").setCode("mm[Hg]"));
				foundVital = true;
	            break; 
			}
		}

		if (!foundVital) {
	        observation.setValue(new StringType("No Blood Pressure data present"));
	    }
		return observation;
	}

	public static Observation populateDiastolicBloodPressureResource(WellnessRecordDTO dto, String bpId) {

		Observation observation = new Observation();
		observation.setId(bpId);
		observation.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ObservationVitalSigns");
		observation.getText().setStatus(NarrativeStatus.GENERATED);

		observation.addCategory(new CodeableConcept(new Coding(
				"http://terminology.hl7.org/CodeSystem/observation-category", "vital-signs", "Vital Signs")));

		boolean foundVital = false;
		for (WellnessRecordCore core : dto.getVitalSigns()) {
			observation.setSubject(new Reference().setReference(core.getSubjectId()));
			observation.setEffective(new DateTimeType(core.getEffectiveDate()));

			// Check for diastolic blood pressure
			if (core.getVitalCode().equals("DiastolicBloodPressure")) {
				observation.setCode(
						new CodeableConcept(new Coding("http://loinc.org", "8462-4", "Diastolic Blood Pressure")));
				observation.setValue(new Quantity().setValue(new BigDecimal(core.getVitalValue()))
						.setUnit(core.getUnit()).setSystem("http://unitsofmeasure.org").setCode("mm[Hg]"));
				foundVital = true;
	            break; 
			}
		}
		
		if (!foundVital) {
	        observation.setValue(new StringType("No Blood Pressure data present"));
	    }

		return observation;
	}

	public static Resource populateAdmissionDateResource(CareContextData dto, String admissionId) {
		Observation observation = new Observation();
		observation.setId(admissionId);

		Observation admissionObservation = new Observation();
		admissionObservation.setId(admissionId);
		admissionObservation.addExtension(new Extension("http://example.org/fhir/StructureDefinition/date-of-admission",
				new DateTimeType(dto.getStartDate())));
		admissionObservation
				.setCode(new CodeableConcept(new Coding("http://loinc.org", "11883-8", "Date of Admission")));
		admissionObservation.setValue(new DateTimeType(dto.getStartDate()));
		return admissionObservation;
	}

	public static Resource populateDischargeDateResource(CareContextData dto, String dischargeId) {
		Observation observation = new Observation();
		observation.setId(dischargeId);

		// Create an Observation for Date of Discharge
		Observation dischargeObservation = new Observation();
		dischargeObservation.setId(dischargeId);
		dischargeObservation.addExtension(new Extension("http://example.org/fhir/StructureDefinition/date-of-discharge",
				new DateTimeType(dto.getEndDate())));
		dischargeObservation
				.setCode(new CodeableConcept(new Coding("http://loinc.org", "11768-0", "Date of Discharge")));
		dischargeObservation.setValue(new DateTimeType(dto.getEndDate()));

		return dischargeObservation;
	}

	public static Resource populateVitalResource(CareContextData dto, String vitalId) {
		Observation observation = new Observation();
		observation.setId(vitalId);
		StringBuilder vitalSummary = new StringBuilder();
		if (dto.getVitals() != null && !dto.getVitals().isEmpty()) {
			List<VitalsDTO> vitalsList = dto.getVitals();
			StringBuilder narrative = new StringBuilder("<div xmlns=\"http://www.w3.org/1999/xhtml\">");
			narrative.append("<h3>Vital Signs</h3><ul>");
			for (VitalsDTO vital : vitalsList) {

				vitalSummary.append(vital.getVitalCode()).append(" ").append(vital.getVitalValue()).append(" ")
						.append(vital.getUnit()).append(" ");

			}

			observation.setCode(new CodeableConcept(new Coding("http://loinc.org", "56036-5", "Vital Signs")));

			observation.setValue(new StringType(vitalSummary.toString()));

			narrative.append("</ul></div>");

			// Set the narrative text
			observation.getText().setStatus(NarrativeStatus.GENERATED).setDivAsString(narrative.toString());
		} else {
			StringBuilder narrative = new StringBuilder("<div xmlns=\"http://www.w3.org/1999/xhtml\">");
			narrative.append("<h3>Vital Signs</h3><ul>");
			vitalSummary = vitalSummary.append("NO VITALS RECORDED");
			observation.setValue(new StringType(vitalSummary.toString()));
			narrative.append("</ul></div>");
			observation.getText().setStatus(NarrativeStatus.GENERATED).setDivAsString(narrative.toString());
		}
		return observation;
	}

	public static Resource populateAdviceResource(CareContextData dto, String adviceId) {
		String advice = "";
		if (dto.getAdvice() != null && dto.getAdvice().getAdvice()!=null) {
			advice = dto.getAdvice().getAdvice();
		} else {
			advice = "No Advice Data Available";
		}

		Observation observation = new Observation();
		observation.setId(adviceId);
		observation.setStatus(Observation.ObservationStatus.FINAL);
		observation.setCode(new CodeableConcept(new Coding("http://loinc.org", "57018-4", "Discharge Advice")));
		observation.setValue(new StringType(advice));

		/*
		 * observation.addComponent(new Observation.ObservationComponentComponent()
		 * .setCode(new CodeableConcept().setText("Advice")).setValue(new
		 * StringType(advice)));
		 */

		String sanitizedAdvice = advice.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
				.replace("\"", "&quot;").replace("'", "&apos;");

		observation.getText().setStatus(NarrativeStatus.GENERATED)
				.setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\">" + sanitizedAdvice + "</div>");

		return observation;

	}

	public static Resource populateExaminationResource(CareContextData dto, String examinationId) {
	    Observation observation = new Observation();
	    observation.setId(examinationId);
	    observation.setStatus(Observation.ObservationStatus.FINAL); // Set observation status

	    StringBuilder narrative = new StringBuilder("<div xmlns=\"http://www.w3.org/1999/xhtml\">");
	    narrative.append("<h3>Physical Examination Findings</h3><ul>");
	    
	    // Check if physical exams exist
	    if (dto.getPhysicalExams() != null && !dto.getPhysicalExams().isEmpty()) {
	        StringBuilder examSummary = new StringBuilder();
	        
	        // Iterate over the physical exams list
	        for (PhysicalExamsDTO exam : dto.getPhysicalExams()) {
	            // Assuming `getPhysicalExamSummary` returns the string summary of each exam
	            examSummary.append(exam.getPhysicalExamSummary()).append(" ");
	            
	            // Append each exam finding to the narrative
	            narrative.append("<li>").append(exam.getPhysicalExamSummary()).append("</li>");
	        }

	        // Set the code for the observation, assuming this is the code for a physical examination
	        observation.setCode(
	                new CodeableConcept(new Coding("http://snomed.info/sct", "425044008", "Physical exam section")));
	        
	        // Set the combined summary from all exams
	        observation.setValue(new StringType(examSummary.toString()));
	        
	    } else {
	        // Handle case where there are no physical exams
	        narrative.append("<li>No physical examination findings available.</li>");
	    }
	    
	    narrative.append("</ul></div>");

	    // Set the narrative text
	    observation.getText().setStatus(NarrativeStatus.GENERATED).setDivAsString(narrative.toString());

	    System.out.println("Observation Narrative: " + narrative.toString());

	    return observation;
	}


	public static Resource populateDischargeResource(PrescriptionDTO dto, String medicationId) {
		MedicationRequest medicationRequest = new MedicationRequest();
		medicationRequest.setId(medicationId);

		medicationRequest.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/MedicationRequest");

		medicationRequest.setStatus(MedicationRequestStatus.fromCode(dto.getStatus().toLowerCase()));
		medicationRequest.setIntent(MedicationRequestIntent.fromCode(dto.getIntent().toLowerCase()));

		medicationRequest.setMedication(new CodeableConcept(new Coding("https://ahiresearch.in",
				dto.getDrug().getCode().getCode(),  dto.getDrug().getCode().getDisplay())));

		medicationRequest.setSubject(new Reference().setReference(fullUrl + dto.getSubject().getPatientId())
				.setDisplay(dto.getSubject().getFullName()));

		medicationRequest.setAuthoredOnElement(new DateTimeType(dto.getAuthoredOn()));

		medicationRequest.setRequester(new Reference().setReference(fullUrl + dto.getRequester().getId())
				.setDisplay(dto.getRequester().getFullName()));

		for (String reason : dto.getReasonReference()) {
			medicationRequest.getReasonReference().add(new Reference().setReference(fullUrl + reason));
		}

		Map<String, String> periodMapping = Map.of("day", "d", "month", "mo", "week", "wk", "hour", "h", "year", "a",
				"to continue", "a");
		String periodUnit = periodMapping.get(dto.getDosage().getPeriodUnit().toLowerCase());
		medicationRequest.addDosageInstruction(new Dosage().setText(dto.getDosage().getText())
				/*
				 * .addAdditionalInstruction( new CodeableConcept(new
				 * Coding("https://ahiresearch.in",
				 * dto.getDosage().getAdditionalInstruction().getCode(),
				 * dto.getDosage().getAdditionalInstruction().getDisplay())))
				 */
				.setTiming(new Timing().setRepeat(new TimingRepeatComponent()
						.setFrequency(dto.getDosage().getFrequency()).setPeriod(dto.getDosage().getPeriod())
						.setPeriodUnit(UnitsOfTime.fromCode(periodUnit))))
				.setRoute(new CodeableConcept(new Coding(dto.getDosage().getRoute().getSystem(),
						dto.getDosage().getRoute().getCode(), dto.getDosage().getRoute().getDisplay() + " Route"))));

		return medicationRequest;
	}

	/*public static Resource populateAllergyResource(CareContextData dto, String allergyId) {

		Observation observation = new Observation();
		observation.setId(allergyId);
		StringBuilder allergySummary = new StringBuilder();
		if (dto.getAllergiesData() != null && !dto.getAllergiesData().isEmpty()) {
			List<AllergiesDTO> allergyList = dto.getAllergiesData();

			// List<AllergiesDTO> allergyList = dto.getAllergiesData();
			StringBuilder narrative = new StringBuilder("<div xmlns=\"http://www.w3.org/1999/xhtml\">");
			narrative.append("<h3>Allergies</h3><ul>");

			for (AllergiesDTO allergy : allergyList) {

				allergySummary.append(allergy.getAllergyName()).append(" ").append(allergy.getAllergyReaction())
						.append(" ");

			}
			observation
					.setCode(new CodeableConcept(new Coding("http://snomed.info/sct", "722446000", "Allergy record")));

			observation.setValue(new StringType(allergySummary.toString()));

			narrative.append("</ul></div>");

			// Set the narrative text
			observation.getText().setStatus(NarrativeStatus.GENERATED).setDivAsString(narrative.toString());
		} else {
			StringBuilder narrative = new StringBuilder("<div xmlns=\"http://www.w3.org/1999/xhtml\">");
			narrative.append("<h3>Allergies</h3><ul>");
			allergySummary = allergySummary.append("NO ALLERGY FOUND");
			observation.setValue(new StringType(allergySummary.toString()));
			narrative.append("</ul></div>");
			observation.getText().setStatus(NarrativeStatus.GENERATED).setDivAsString(narrative.toString());
		}
		return observation;
	}

	public static Resource populateAllergyResource2(CareContextData dto, String allergyId) {
		AllergyIntolerance allergyIntolerance = new AllergyIntolerance();
		allergyIntolerance.setId(allergyId);

		StringBuilder allergySummary = new StringBuilder();
		List<AllergiesDTO> allergyList = dto.getAllergiesData();
		StringBuilder narrative = new StringBuilder("<div xmlns=\"http://www.w3.org/1999/xhtml\">");
		narrative.append("<h3>Allergies</h3><ul>");

		for (AllergiesDTO allergy : allergyList) {
			// Add allergy details to the summary
			allergySummary.append(allergy.getAllergyName()).append(" - Reaction: ").append(allergy.getAllergyReaction())
					.append("; ");

			// Add each allergy to the narrative
			narrative.append("<li>").append(allergy.getAllergyName()).append(" - Reaction: ")
					.append(allergy.getAllergyReaction()).append("</li>");

			// Create an AllergyIntoleranceReactionComponent for each allergy
			AllergyIntolerance.AllergyIntoleranceReactionComponent reaction = new AllergyIntolerance.AllergyIntoleranceReactionComponent();
			reaction.setDescription(allergy.getAllergyReaction());
			allergyIntolerance.addReaction(reaction);
		}

		narrative.append("</ul></div>");

		// Set the clinical status of the allergy
		allergyIntolerance.setClinicalStatus(new CodeableConcept().setText("active"));

		// Add the summary as a note or description field
		Annotation annotation = new Annotation();
		annotation.setText(allergySummary.toString()); // Use setText(String) to set the note
		allergyIntolerance.addNote(annotation);

		// Set the narrative text
		allergyIntolerance.getText().setStatus(NarrativeStatus.GENERATED).setDivAsString(narrative.toString());

		return allergyIntolerance;
	}*/

	public static Resource populateFollowUpDateResource(CareContextData dto, String followUpId) {
		Observation followUpObservation = new Observation();
		followUpObservation.setId(followUpId);

		// Add extension for follow-up date
		if (dto.getAdvice() != null && dto.getAdvice().getNextVisitDate()!=null) {
			followUpObservation
					.addExtension(new Extension("http://example.org/fhir/StructureDefinition/date-of-follow-up",

							new DateTimeType(dto.getAdvice().getNextVisitDate())));
			followUpObservation.setCode(
					new CodeableConcept(new Coding("http://snomed.info/sct", "390906007", "Follow-up encounter")));
			followUpObservation.setValue(new DateTimeType(dto.getAdvice().getNextVisitDate()));
		} else {

			followUpObservation
					.addExtension(new Extension("http://example.org/fhir/StructureDefinition/date-of-follow-up",

							new DateTimeType(dto.getEndDate())));
			followUpObservation.setCode(
					new CodeableConcept(new Coding("http://snomed.info/sct", "390906007", "Follow-up encounter")));
			followUpObservation.setValue(new DateTimeType(DateUtils.adjustDate2(dto.getEndDate())));

		}
		return followUpObservation;
	}

	public static Resource populateDischargeStatusResource(CareContextData dto, String dischargeStatusId) {
	    StringBuilder dischargeStatusSummary = new StringBuilder();
	    
	    // Check if discharge summaries exist
	    if (dto.getDischargesummaries() != null && !dto.getDischargesummaries().isEmpty()) {
	        // Iterate through the discharge summaries list
	        for (DischargeSummaryDTO dischargeSummary : dto.getDischargesummaries()) {
	            dischargeStatusSummary.append(dischargeSummary.getDischargeStatus()).append(" ");
	        }
	    } else {
	        dischargeStatusSummary.append("No Discharge Status Available");
	    }

	    // Create the observation object
	    Observation observation = new Observation();
	    observation.setId(dischargeStatusId);
	    observation.setStatus(Observation.ObservationStatus.FINAL);

	    // Set the LOINC code for discharge status
	    observation.setCode(new CodeableConcept(new Coding("http://loinc.org", "89205-8", "Discharge Status")));

	    // Set the concatenated discharge status summary
	    observation.setValue(new StringType(dischargeStatusSummary.toString()));

	    // Generate the narrative text for the discharge status
	    StringBuilder narrative = new StringBuilder("<div xmlns=\"http://www.w3.org/1999/xhtml\">");
	    narrative.append("<h3>Discharge Status</h3><ul>");
	    
	    if (dto.getDischargesummaries() != null && !dto.getDischargesummaries().isEmpty()) {
	        // Add each discharge status to the narrative
	        for (DischargeSummaryDTO dischargeSummary : dto.getDischargesummaries()) {
	            narrative.append("<li>").append(dischargeSummary.getDischargeStatus()).append("</li>");
	        }
	    } else {
	        narrative.append("<li>No discharge status available.</li>");
	    }
	    
	    narrative.append("</ul></div>");

	    // Set the narrative text in the observation
	    observation.getText().setStatus(NarrativeStatus.GENERATED).setDivAsString(narrative.toString());

	    return observation;
	}

	/*public static Resource populateMedicalHistoryResource(CareContextData dto, String medicalHistoryId) {
		String medicalHistory = "";
		if(Objects.nonNull(dto.getMedicalHistory())) {
			medicalHistory = dto.getMedicalHistory().getMedicalHistory();
		}else {
			medicalHistory = "No Medical History Recorded";
		}
		 
		Observation observation = new Observation();
		observation.setId(medicalHistoryId);
		observation.setStatus(Observation.ObservationStatus.FINAL);
		observation.setCode(
				new CodeableConcept(new Coding("http://snomed.info/sct", "371529009", "History and physical report")));
		observation.setValue(new StringType(medicalHistory));

		/*
		 * observation.addComponent(new Observation.ObservationComponentComponent()
		 * .setCode(new CodeableConcept().setText("Advice")).setValue(new
		 * StringType(advice)));
		

		observation.getText().setStatus(NarrativeStatus.GENERATED)
				.setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\">" + medicalHistory + "</div>");

		return observation;

	}

	public static Resource populateFamilyMedicalHistoryResource(CareContextData dto, String familyMedicalHistoryId) {

		String familyMedicalHistory = "";
		if(Objects.nonNull(dto.getFamilyMedicalHistory())) {
			familyMedicalHistory = dto.getFamilyMedicalHistory().getMedicalHistory();
		}else {
			familyMedicalHistory = "No Medical History Recorded";
		}
		Observation observation = new Observation();
		observation.setId(familyMedicalHistoryId);
		observation.setStatus(Observation.ObservationStatus.FINAL);
		observation.setCode(
				new CodeableConcept(new Coding("http://snomed.info/sct", "422432008", "Family history section")));
		observation.setValue(new StringType(familyMedicalHistory));

		/*
		 * observation.addComponent(new Observation.ObservationComponentComponent()
		 * .setCode(new CodeableConcept().setText("Advice")).setValue(new
		 * StringType(advice)));
		 

		observation.getText().setStatus(NarrativeStatus.GENERATED)
				.setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\">" + familyMedicalHistory + "</div>");

		return observation;

	}*/

	public static Invoice populateInvoiceResource(InvoiceRecordDTO invoiceDTO,String invoiceId) {
        Invoice invoice = new Invoice();

        // Set the logical ID of this artifact
        invoice.setId(invoiceId);

        // Set the identifier for the invoice
        Identifier identifier = new Identifier();
        identifier.setSystem(invoiceDTO.getIdentifier().getType().toString());
        identifier.setValue(invoiceDTO.getIdentifier().getValue());
        invoice.setIdentifier(Collections.singletonList(identifier));
        
        Meta meta = invoice.getMeta();
        meta.setVersionId("8");
        meta.setLastUpdatedElement(new InstantType(invoiceDTO.getIssuedDate()));
        meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/InvoiceRecord");
        
        Narrative text = invoice.getText();
     	text.setStatus((NarrativeStatus.GENERATED));

        // Set the status of the invoice
         
        invoice.setStatus(InvoiceStatus.ISSUED);
        
        

        // Set the subject (the patient related to the invoice)
        invoice.setSubject(new Reference(fullUrl + invoiceDTO.getSubjectId()).setDisplay("Patient"));
        
        List<Invoice.InvoiceParticipantComponent> participants = new ArrayList<>();
        
        Invoice.InvoiceParticipantComponent participant = new Invoice.InvoiceParticipantComponent();
        participant.setActor(new Reference(fullUrl + invoiceDTO.getPerformerId()));
        
        participants.add(participant);
        invoice.setParticipant(participants);

        // Set the date of the invoice
        invoice.setDate(invoiceDTO.getIssuedDate());

        // Set the total amount due on the invoice
        Money totalGrossAmount = new Money();
        totalGrossAmount.setCurrency("INR");  // Assuming INR, adjust if needed
        totalGrossAmount.setValue(invoiceDTO.getTotalGross().getAmount());
        invoice.setTotalGross(totalGrossAmount);
        
        Money totalNetAmount = new Money();
        totalNetAmount.setCurrency("INR");  // Assuming INR, adjust if needed
        totalNetAmount.setValue(invoiceDTO.getTotalNet().getAmount());
        invoice.setTotalNet(totalNetAmount);
        
       /* InvoiceLineItemComponent
        invoice.setLineItem(null)*/

        // Set the invoice type if available
        CodeableConcept type = new CodeableConcept();
        type.addCoding(new Coding(invoiceDTO.getType().getSystem(), invoiceDTO.getType().getCode(),invoiceDTO.getType().getDisplay()));
        type.setText("Invoice");
        invoice.setType(type);

        // Set the organization issuing the invoice
        
        invoice.setIssuer(new Reference(fullUrl + invoiceDTO.getIssuer()));
       

        // Set the practitioner who authorized the invoice if present
       
        invoice.setRecipient(new Reference(fullUrl + invoiceDTO.getPerformerId()));
        
        if (invoiceDTO.getLineItems() != null) {
            List<InvoiceLineItemComponent> lineItems = new ArrayList<>();
            for (LineItemInvoice itemDTO : invoiceDTO.getLineItems()) {
                InvoiceLineItemComponent lineItem = new InvoiceLineItemComponent();
                
                // Set the line item sequence
                lineItem.setSequence(itemDTO.getSequence());
                
                // Set the charge item, if available
                if (itemDTO.getChargeItem() != null) {
                    ChargeItemDTO chargeItemDTO = itemDTO.getChargeItem();
                    Reference chargeItemRef = new Reference().setReference(fullUrl+chargeItemDTO.getChargeItemFullUrl()).setDisplay("ChargeItem");

                    // If there is a displayable code, use it in a CodeableConcept
                    if (chargeItemDTO.getChargeItemCodeableConcept() != null) {
                        CodeableConcept codeableConcept = new CodeableConcept();
                        codeableConcept.addCoding(new Coding(
                                chargeItemDTO.getChargeItemCodeableConcept().getSystem(),
                                chargeItemDTO.getChargeItemCodeableConcept().getCode(),
                                chargeItemDTO.getChargeItemCodeableConcept().getDisplay()
                        ));
                        chargeItemRef.setDisplay(codeableConcept.getText());
                    }
                    lineItem.setChargeItem(chargeItemRef);
                }
                
                // Set price components, if available
                if (itemDTO.getPriceComponents() != null) {
                    List<InvoiceLineItemPriceComponentComponent> priceComponents = new ArrayList<>();
                    for (PriceComponent priceComponentDTO : itemDTO.getPriceComponents()) {
                        InvoiceLineItemPriceComponentComponent priceComponent = new InvoiceLineItemPriceComponentComponent();
                        
                        if (priceComponentDTO.getType() != null) {
                            priceComponent.setType(Invoice.InvoicePriceComponentType.fromCode(priceComponentDTO.getType()));
                        }
                        // Set the code for the price component if provided
                        if (priceComponentDTO.getCode() != null) {
                            CodeableConcept code = new CodeableConcept();
                            code.addCoding(new Coding(
                                    priceComponentDTO.getCode().getSystem(),
                                    priceComponentDTO.getCode().getCode(),
                                    priceComponentDTO.getCode().getDisplay()
                            ));
                            priceComponent.setCode(code);
                        }
                        
                        // Set the amount for the price component
                        if (priceComponentDTO.getAmount() != null) {
                            Money amount = new Money();
                            amount.setCurrency(priceComponentDTO.getAmount().getCurrency());
                            amount.setValue(priceComponentDTO.getAmount().getAmount());
                            priceComponent.setAmount(amount);
                        }
                        
                        priceComponents.add(priceComponent);
                    }
                    lineItem.setPriceComponent(priceComponents);
                }
                
                lineItems.add(lineItem);
            }
            invoice.setLineItem(lineItems);
        }



        return invoice;
    }

	 // Populate FHIR ChargeItem resource from custom ChargeItem model
    public static ChargeItem populateChargeItemResource(ChargeItemDTO chargeItem, String subjectId, String performerId) {
    	ChargeItem fhirChargeItem = new ChargeItem();

        // Set ID from charge item reference
        fhirChargeItem.setId(chargeItem.getChargeItemFullUrl());
        
        fhirChargeItem.setStatus(ChargeItemStatus.BILLED);

        // Map charge item codeable concept
        if (chargeItem.getChargeItemCodeableConcept() != null) {
            CodeableConcept codeableConcept = new CodeableConcept();
            codeableConcept.addCoding()
                    .setSystem(chargeItem.getChargeItemCodeableConcept().getSystem())
                    .setCode(chargeItem.getChargeItemCodeableConcept().getCode())
                    .setDisplay(chargeItem.getChargeItemCodeableConcept().getDisplay());
            fhirChargeItem.setCode(codeableConcept);
        }

     // Set subject (typically a reference to the Patient)
        fhirChargeItem.setSubject(new Reference().setReference(fullUrl + subjectId));

        // Set performer (reference to Practitioner)
        fhirChargeItem.addPerformer()
                  .setActor(new Reference().setReference(fullUrl + performerId));

        Quantity quantity = new Quantity();
        if(chargeItem.getInvoiceRecordType() == InvoiceRecordType.CONSULTATION) {
        	quantity.setValue(1);
            quantity.setUnit("Consultation");
            fhirChargeItem.setQuantity(quantity);
            fhirChargeItem.setProduct(new Reference().setReference(fullUrl + chargeItem.getChargeItemReference())
                    .setDisplay(chargeItem.getChargeItemCodeableConcept().getDisplay()));
        }else if(chargeItem.getInvoiceRecordType() == InvoiceRecordType.DIAGNOSTIC) {
        	quantity.setValue(1);
            quantity.setUnit("Investigation");
            fhirChargeItem.setQuantity(quantity);
            fhirChargeItem.setProduct(new Reference().setReference(fullUrl + chargeItem.getChargeItemReference())
                    .setDisplay(chargeItem.getChargeItemCodeableConcept().getDisplay()));
        }else if(chargeItem.getInvoiceRecordType() == InvoiceRecordType.PHARMACY) {
        	quantity.setValue(1);
            quantity.setUnit("Medication");
            fhirChargeItem.setQuantity(quantity);
            fhirChargeItem.setProduct(new Reference().setReference(fullUrl + chargeItem.getChargeItemReference())
                    .setDisplay(chargeItem.getChargeItemCodeableConcept().getDisplay()));
        }else if(chargeItem.getInvoiceRecordType() == InvoiceRecordType.SURGERY) {
        	quantity.setValue(1);
            quantity.setUnit("Surgery");
            fhirChargeItem.setQuantity(quantity);
            fhirChargeItem.setProduct(new Reference().setReference(fullUrl + chargeItem.getChargeItemReference())
                    .setDisplay(chargeItem.getChargeItemCodeableConcept().getDisplay()));
        }

        return fhirChargeItem;
    }
	public static Resource populateMedicationResource(PrescriptionDTO dto, String medicationId) {
		Medication medicationRequest = new Medication();
		medicationRequest.setId(medicationId);

		medicationRequest.getMeta().setVersionId("9");
		medicationRequest.getMeta().setLastUpdated(dto.getAuthoredOn());
		medicationRequest.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/Medication");

		Narrative text = medicationRequest.getText();
		text.setStatus((NarrativeStatus.GENERATED));

		Identifier identifier = new Identifier();
		CodeableConcept type = new CodeableConcept();
		type.addCoding(new Coding("https://ahiresearch.in",
				dto.getDrug().getCode().getCode(), dto.getDrug().getCode().getDisplay()).setDisplay(
						" ="+dto.getDrug().getCode().getDisplay())).setText(dto.getDrug().getCode().getDisplay()+" =");
		identifier.setValue("3004");
		identifier.setType(type);
		medicationRequest.setIdentifier(Collections.singletonList(identifier));

		CodeableConcept code = new CodeableConcept();
		code.addCoding(new Coding("https://ahiresearch.in", dto.getDrug().getCode().getCode(),
				dto.getDrug().getManufacturer()));

		medicationRequest.setCode(code);

		String medCode = dto.getDrug().getCode().getCode();

		String medForm = "Unknown";
		String medCode1 = "Unknown";

		if (medCode != null) {

			if (medCode.startsWith("TAB")) {
				medForm = "Tablet";
				medCode1 = "385055001";
			} else if (medCode.startsWith("INJ")) {
				medForm = "Injection";
				medCode1 = "413104004";
			} else if (medCode.startsWith("INF")) {
				medForm = "Infusion";
				medCode1 = "370135005";
			}
		}

		CodeableConcept form = new CodeableConcept();
		form.addCoding(new Coding("https://ahiresearch.in", dto.getDrug().getCode().getCode(),
				dto.getDrug().getManufacturer()));

		medicationRequest.setCode(form);

		return medicationRequest;
	}
	
	// Populate Care Plan Resource
		public static CarePlan populateCarePlanResource(CarePlanDTO carePlanDto , String id, String subjectname) {
			CarePlan carePlan = new CarePlan();
			carePlan.setId(id);
			carePlan.getMeta().addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/CarePlan");
			 // Add narrative text
		    Narrative narrative = new Narrative();
		    narrative.setStatus(Narrative.NarrativeStatus.ADDITIONAL);
		    narrative.setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\">Care Plan</div>");
		    carePlan.setText(narrative);
			carePlan.setStatus(CarePlanStatus.fromCode(carePlanDto.getStatus().toLowerCase()));
			carePlan.setIntent(CarePlanIntent.fromCode(carePlanDto.getIntent().toLowerCase()));
			carePlan.setTitle(carePlanDto.getTitle());
			carePlan.setDescription(carePlanDto.getCodeDescription());
			carePlan.setSubject(new Reference().setReference(carePlanDto.getSubjectId()).setDisplay(subjectname));
			
			 // Set category (List<CodeableConcept>)
		    List<CodeableConcept> categoryList = new ArrayList<>();
		    for (CodeableConceptDTO dto : carePlanDto.getCategory()) {
		        CodeableConcept concept = new CodeableConcept();
		        concept.addCoding(new Coding()
		            .setSystem(dto.getSystem())
		            .setCode(dto.getCode())
		            .setDisplay(dto.getDisplay()));
		        categoryList.add(concept);
		    }
		    carePlan.setCategory(categoryList);
		    
		    if (carePlanDto.getEncounterId() != null && !carePlanDto.getEncounterId().isEmpty()) {
		        List<CarePlan.CarePlanActivityComponent> activityList = new ArrayList<>();

		        CarePlan.CarePlanActivityComponent activity = new CarePlan.CarePlanActivityComponent();
		        List<Reference> outcomeRefs = new ArrayList<>();

		        // Use the Encounter reference
		        outcomeRefs.add(new Reference().setReference(fullUrl + carePlanDto.getEncounterId()));

		        activity.setOutcomeReference(outcomeRefs);
		        activityList.add(activity);
		        carePlan.setActivity(activityList);
		    }
			return carePlan;
		}
	
		// Populate Family Member History Resource
		public static FamilyMemberHistory populateFamilyMemberHistoryResource(FamilyMemberHistoryDTO history, String id) {
			FamilyMemberHistory familyMemberHistory = new FamilyMemberHistory();
			familyMemberHistory.setId(history.getId());
			familyMemberHistory.getMeta()
					.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/FamilyMemberHistory");
			familyMemberHistory.setStatus(FamilyHistoryStatus.COMPLETED);
			familyMemberHistory.setDate(history.getDate());
			
			int ageValue = history.getAge();
			
			Age age = new Age();
			age.setValue(ageValue);
			age.setUnit("years"); 
			age.setSystem("http://unitsofmeasure.org");
			age.setCode("a"); 
			familyMemberHistory.setAge(age);
			
			
			
			// Add narrative text
		    Narrative narrative = new Narrative();
		    narrative.setStatus(Narrative.NarrativeStatus.ADDITIONAL);
		    narrative.setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\">Care Plan</div>");
		    familyMemberHistory.setText(narrative);
			
		    familyMemberHistory.setRelationship(new CodeableConcept(new Coding("http://terminology.hl7.org/CodeSystem/v3-RoleCode",
					history.getRelationship().getCode(), history.getRelationship().getDisplay())).setText(
							history.getRelationship().getDisplay()));
		    
		    familyMemberHistory.setSex(new CodeableConcept(new Coding("http://hl7.org/fhir/administrative-gender",
					history.getRelationship().getCode(), history.getGender())).setText(
							history.getGender()));
		    //condition
		    familyMemberHistory.getCondition()
					.add(new FamilyMemberHistoryConditionComponent(new CodeableConcept(new Coding(history.getCondition().get(0).getCode().getSystem(),
							history.getCondition().get(0).getCode().getCode(), history.getCondition().get(0).getCode().getDisplay())).setText(
									history.getCondition().get(0).getCode().getDisplay()))
									.setContributedToDeath(history.isContributedToDeath()).setOnset(age));
		    
		    
			return familyMemberHistory;
		}

		
}