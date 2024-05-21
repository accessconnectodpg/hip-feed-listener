package com.hip.feedlistener.fhir.ddh;

import java.util.ArrayList;
import java.util.Date;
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

import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.integrator.ConditionDTO;
import com.ahi.fhir.model.integrator.DiagnosticReportDTO;
import com.ahi.fhir.model.integrator.ObservationDTO;
import com.ahi.fhir.model.integrator.PrescriptionDTO;
import com.ahi.fhir.model.integrator.ProcedureDTO;
import com.ahi.fhir.model.integrator.ReportContent;

public class DischargeSummaryDdhParser {

	private static final Logger logger = LoggerFactory.getLogger(DischargeSummaryDdhParser.class);
	
	static String compUUID = null;
	static String patientUUID=null;
	static String obsUUID=null;
	static String diaUUID=null;
	static String encUUID=null;
	static String practUUID=null;
	static String orgUUID=null;
	
	static String fullUrl="urn:uuid:";

	public static Bundle populateDischargeSummaryBundle(CareContextData dto) {
		
		//String fullUrl="https://ahiresearch.in/";

		Bundle dischargeSummaryBundle = new Bundle();

		// Set logical id of this artifact
		dischargeSummaryBundle.setId(dto.getVisitId());

		// Set metadata about the resource - Version Id, Last updated Date, Profile
		Meta meta = dischargeSummaryBundle.getMeta();
		meta.setVersionId("1");
		//meta.setLastUpdatedElement(new InstantType(new Date(dto.getCreatedAt())));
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

		// Set Time stamp
		//dischargeSummaryBundle.setTimestampElement(new InstantType(new Date(dto.getCreatedAt())));
		
		dischargeSummaryBundle.setTimestampElement(new InstantType((dto.getStartDate())));

		// Add resources entries for bundle with Full URL
		List<BundleEntryComponent> listBundleEntries = dischargeSummaryBundle.getEntry();

		BundleEntryComponent bundleEntry1 = new BundleEntryComponent();
		//bundleEntry1.setFullUrl(fullUrl+"Composition/" + dto.getVisitId());
		compUUID = UUID.randomUUID().toString();
		bundleEntry1.setFullUrl(fullUrl+compUUID);
		bundleEntry1.setResource(populateDischargeSummaryCompositionResource(dto));

		BundleEntryComponent bundleEntry2 = new BundleEntryComponent();
	//	bundleEntry2.setFullUrl(fullUrl+"Patient/" + dto.getPatient().getPatientReferenceNumber());
		patientUUID= UUID.randomUUID().toString();
		bundleEntry2.setFullUrl(fullUrl+ patientUUID);
		bundleEntry2.setResource(DDHResourcePopulator.populatePatientResource(dto.getPatient()));

		BundleEntryComponent bundleEntry3 = new BundleEntryComponent();
		//bundleEntry3.setFullUrl(fullUrl+"Practitioner/" + dto.getDoctor().getId());
		practUUID= UUID.randomUUID().toString();
		bundleEntry3.setFullUrl(fullUrl+ practUUID);
		bundleEntry3.setResource(DDHResourcePopulator.populatePractitionerResource(dto.getDoctor()));

		BundleEntryComponent bundleEntry4 = new BundleEntryComponent();
		//bundleEntry4.setFullUrl(fullUrl+"Organization/" + dto.getOrganization().getId());
		orgUUID=UUID.randomUUID().toString();
		bundleEntry4.setFullUrl(fullUrl+ orgUUID);
		bundleEntry4.setResource(DDHResourcePopulator.populateOrganizationResource(dto.getOrganization()));

		BundleEntryComponent bundleEntry5 = new BundleEntryComponent();
		//bundleEntry5.setFullUrl(fullUrl+"Encounter/" + dto.getVisitId());
		encUUID=UUID.randomUUID().toString();
		bundleEntry5.setFullUrl(fullUrl+ encUUID);
		bundleEntry5.setResource(DDHResourcePopulator.populateEncounterResource(dto));

		/*BundleEntryComponent bundleEntry6 = new BundleEntryComponent();
		bundleEntry6.setFullUrl(fullUrl+"Appointment/" + dto.getVisitId());
		bundleEntry6.setResource(DDHResourcePopulator.populateAppointmentResource(dto));*/

		listBundleEntries.add(bundleEntry1);
		listBundleEntries.add(bundleEntry2);
		listBundleEntries.add(bundleEntry3);
		listBundleEntries.add(bundleEntry4);
		listBundleEntries.add(bundleEntry5);
		//listBundleEntries.add(bundleEntry6);

		if (Objects.nonNull(dto.getConditions())) {
			if (dto.getConditions().size() > 0) {
				for (ConditionDTO obj : dto.getConditions()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					//bundleEntry.setFullUrl(fullUrl+"Condition/" + obj.getId());
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(DDHResourcePopulator.populateConditionResource(obj));
					listBundleEntries.add(bundleEntry);
				}
			}
		}

		if (Objects.nonNull(dto.getDiagnosticReports())) {
			if (dto.getDiagnosticReports().size() > 0) {
				for (DiagnosticReportDTO obj : dto.getDiagnosticReports()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					//bundleEntry.setFullUrl(fullUrl+"DiagnosticReport/" + obj.getId());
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
					//bundleEntry.setFullUrl(fullUrl+"Observation/" + obj.getId());
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(DDHResourcePopulator.populateObservationResource(obj));
					listBundleEntries.add(bundleEntry);
				}
			}
		}

		if (Objects.nonNull(dto.getProcedures())) {
			if (dto.getProcedures().size() > 0) {
				for (ProcedureDTO obj : dto.getProcedures()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					//bundleEntry.setFullUrl(fullUrl+"Procedure/" + obj.getId());
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(DDHResourcePopulator.populateProcedureResource(obj));
					listBundleEntries.add(bundleEntry);
				}
			}
		}

		if (Objects.nonNull(dto.getPrescriptions())) {
			if (dto.getPrescriptions().size() > 0) {
				for (PrescriptionDTO obj : dto.getPrescriptions()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					//bundleEntry.setFullUrl(fullUrl+"MedicationRequest/" + obj.getId());
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(DDHResourcePopulator.populateMedicationRequestResource(obj));
					listBundleEntries.add(bundleEntry);
				}
			}
		}

		if (Objects.nonNull(dto.getReport().getContents())) {
			if (dto.getReport().getContents().size() > 0) {
				for (ReportContent obj : dto.getReport().getContents()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					//bundleEntry.setFullUrl(fullUrl+"DocumentReference/" + obj.getId());
					bundleEntry.setFullUrl(fullUrl + obj.getId());
					bundleEntry.setResource(DDHResourcePopulator.populateDocumentReferenceResource(obj, dto.getPatient()));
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
		//composition.setId(dto.getVisitId());
		composition.setId(compUUID);

		// Set metadata about the resource - Version Id, Last updated Date, Profile
		Meta meta = composition.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType(new Date(dto.getCreatedAt())));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DischargeSummaryRecord");

		// Set language of the resource content
		composition.setLanguage("en-IN");

		// Plain text representation of the concept
		Narrative text = composition.getText();
		text.setStatus((NarrativeStatus.GENERATED));
         
		text.setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\">" + dto.getDischargesummaries().get(0).getSummary().trim() + "</div>");
        //text.setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\">Test Div For Discharhge Summary</div>");
		// Set version-independent identifier for the Composition
		Identifier identifier = composition.getIdentifier();
		identifier.setSystem("https://ndhm.in/phr");
		identifier.setValue(dto.getVisitId());

		// Status can be preliminary | final | amended | entered-in-error
		composition.setStatus(CompositionStatus.FINAL);

		// Kind of composition ("Discharge summary")
		CodeableConcept type = composition.getType();
		type.addCoding(new Coding("http://snomed.info/sct", "373942005", "Discharge summary"));
		type.setText("Discharge Summary");

		// Set subject - Who and/or what the composition/DischargeSummary record is
		// about
		//composition.setSubject(new Reference().setReference("Patient/" + dto.getPatient().getPatientReferenceNumber()));

		composition.setSubject(new Reference().setReference(fullUrl + patientUUID)
				.setDisplay("Patient"));
		
		// Set Context of the Composition
		//composition.setEncounter(new Reference().setReference("Encounter/" + dto.getVisitId()));
		
		composition.setEncounter(new Reference().setReference(fullUrl + dto.getVisitId())
				.setDisplay("Encounter"));

		// Set Time stamp
		composition.setDateElement(new DateTimeType(new Date(dto.getCreatedAt())));

		// Set author - Who and/or what authored the composition/DischargeSummary record
		//composition.addAuthor(new Reference().setReference("Practitioner/" + dto.getDoctor().getId()));

		composition.addAuthor(new Reference().setReference(fullUrl + practUUID)
				.setDisplay("Practitioner"));
		
		// Set a Human Readable name/title
		composition.setTitle("Discharge summary");

		// Set confidentiality as defined by affinity domain
		composition.setConfidentiality(DocumentConfidentiality.N);

		// Set Custodian - Organization which maintains the composition
		//composition.setCustodian(new Reference().setReference("Organization/" + dto.getOrganization().getId()));
		
		composition.setCustodian(new Reference().setReference(fullUrl + dto.getOrganization().getId()));

		// Composition is broken into sections / DischargeSummary record contains single
		// section to define the relevant
		// medication requests
		// Entry is a reference to data that supports this section

		List<SectionComponent> sectionList = new ArrayList<SectionComponent>();

		if (Objects.nonNull(dto.getConditions())) {
			if (dto.getConditions().size() > 0) {
				for (ConditionDTO obj : dto.getConditions()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Chief complaints");
					/*section.setCode(new CodeableConcept(new Coding()))
							.addEntry(new Reference().setReference("Condition/" + obj.getId()));*/
					section.setCode(new CodeableConcept(new Coding()).addCoding(null))
					.addEntry(new Reference().setReference(fullUrl + obj.getId())
							.setDisplay("Condition"));
					sectionList.add(section);
				}
			}
		}
		
		if (Objects.nonNull(dto.getPrescriptions())) {
			if (dto.getPrescriptions().size() > 0) {
				for (PrescriptionDTO obj : dto.getPrescriptions()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Medications");
					section.setCode(new CodeableConcept(new Coding()))
							//.addEntry(new Reference().setReference("MedicationRequest/" + obj.getId()));
					.addEntry(new Reference().setReference(fullUrl + obj.getId()));
					sectionList.add(section);
				}
			}
		}

		if (Objects.nonNull(dto.getDiagnosticReports())) {
			if (dto.getDiagnosticReports().size() > 0) {
				for (DiagnosticReportDTO obj : dto.getDiagnosticReports()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Investigations");
					section.setCode(new CodeableConcept(new Coding()))
							//.addEntry(new Reference().setReference("DiagnosticReport/" + obj.getId()));
					.addEntry(new Reference().setReference(fullUrl + obj.getId()));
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
							//.addEntry(new Reference().setReference("Procedure/" + obj.getId()));
					.addEntry(new Reference().setReference(fullUrl + obj.getId()));
					sectionList.add(section);
				}
			}
		}

		if (Objects.nonNull(dto.getReport().getContents())) {
			if (dto.getReport().getContents().size() > 0) {
				for (ReportContent obj : dto.getReport().getContents()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Document Reference");
					section.setCode(
							new CodeableConcept(new Coding("http://snomed.info/sct", "373942005", "Discharge summary")))
							//.addEntry(new Reference().setReference("DocumentReference/" + obj.getId()));
					.addEntry(new Reference().setReference(fullUrl + obj.getId()));
					sectionList.add(section);
				}
			}
		}

		composition.setSection(sectionList);

		return composition;
	}

}
