package com.hip.feedlistener.fhir.hiTypeParser;

import java.util.Date;
import java.util.List;

import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.Meta;
import org.hl7.fhir.r4.model.Resource;
import org.hl7.fhir.r4.model.Bundle.BundleEntryComponent;
import org.hl7.fhir.r4.model.Bundle.BundleType;

import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.integrator.ConditionDTO;
import com.ahi.fhir.model.integrator.DiagnosticReportDTO;
import com.ahi.fhir.model.integrator.ObservationDTO;
import com.ahi.fhir.model.integrator.PrescriptionDTO;
import com.ahi.fhir.model.integrator.ProcedureDTO;
import com.ahi.fhir.model.integrator.ReportContent;

public class DischargeSummaryFHIRParser {

	public static Bundle populateDischargeSummaryBundle(CareContextData dto) {
		dto.getOrganization().setId("AHI101");
		dto.getReport().setId("Report123");

		Bundle dischargeSummaryBundle = new Bundle();

		// Set logical id of this artifact
		dischargeSummaryBundle.setId("diagnostic-bundle-01");

		// Set metadata about the resource - Version Id, Last updated Date, Profile
		Meta meta = dischargeSummaryBundle.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType(new Date(dto.getCreatedAt())));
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
		dischargeSummaryBundle.setTimestampElement(new InstantType(new Date(dto.getCreatedAt())));

		// Add resources entries for bundle with Full URL
		List<BundleEntryComponent> listBundleEntries = dischargeSummaryBundle.getEntry();

		BundleEntryComponent bundleEntry1 = new BundleEntryComponent();
		bundleEntry1.setFullUrl("Composition/" + dto.getId());
		bundleEntry1.setResource(populateDischargeSummaryCompositionResource(dto));

		BundleEntryComponent bundleEntry2 = new BundleEntryComponent();
		bundleEntry2.setFullUrl("Patient/" + dto.getPatient().getPatientReferenceNumber());
		bundleEntry2.setResource(ResourcePopulator.populatePatientResource(dto.getPatient()));

		BundleEntryComponent bundleEntry3 = new BundleEntryComponent();
		bundleEntry3.setFullUrl("Practitioner/" + dto.getDoctor().getId());
		bundleEntry3.setResource(ResourcePopulator.populatePractitionerResource(dto.getDoctor()));

		BundleEntryComponent bundleEntry4 = new BundleEntryComponent();
		bundleEntry4.setFullUrl("Organization/" + dto.getOrganization().getId());
		bundleEntry4.setResource(ResourcePopulator.populateOrganizationResource(dto.getOrganization()));

		BundleEntryComponent bundleEntry5 = new BundleEntryComponent();
		bundleEntry5.setFullUrl("Encounter/" + dto.getVisitId());
		bundleEntry5.setResource(ResourcePopulator.populateEncounterResource(dto));

		BundleEntryComponent bundleEntry6 = new BundleEntryComponent();
		bundleEntry6.setFullUrl("Appointment/" + dto.getVisitId());
		bundleEntry6.setResource(ResourcePopulator.populateAppointmentResource(dto));

		listBundleEntries.add(bundleEntry1);
		listBundleEntries.add(bundleEntry2);
		listBundleEntries.add(bundleEntry3);
		listBundleEntries.add(bundleEntry4);
		listBundleEntries.add(bundleEntry5);
		listBundleEntries.add(bundleEntry6);

		if (dto.getConditions().size() > 0) {
			for (ConditionDTO obj : dto.getConditions()) {
				BundleEntryComponent bundleEntry = new BundleEntryComponent();
				bundleEntry.setFullUrl("Condition/" + obj.getId());
				bundleEntry.setResource(ResourcePopulator.populateConditionResource(obj));
				listBundleEntries.add(bundleEntry);
			}

		}

		if (dto.getDiagnosticReports().size() > 0) {
			for (DiagnosticReportDTO obj : dto.getDiagnosticReports()) {
				BundleEntryComponent bundleEntry = new BundleEntryComponent();
				bundleEntry.setFullUrl("DiagnosticReport/" + obj.getId());
				bundleEntry.setResource(ResourcePopulator.populateDiagonosticReportResource(obj));
				listBundleEntries.add(bundleEntry);
			}

		}

		if (dto.getObservations().size() > 0) {
			for (ObservationDTO obj : dto.getObservations()) {
				BundleEntryComponent bundleEntry = new BundleEntryComponent();
				bundleEntry.setFullUrl("Observation/" + obj.getId());
				bundleEntry.setResource(ResourcePopulator.populateObservationResource(obj));
				listBundleEntries.add(bundleEntry);
			}

		}

		if (dto.getProcedures().size() > 0) {
			for (ProcedureDTO obj : dto.getProcedures()) {
				BundleEntryComponent bundleEntry = new BundleEntryComponent();
				bundleEntry.setFullUrl("Procedure/" + obj.getId());
				bundleEntry.setResource(ResourcePopulator.populateProcedureResource(obj));
				listBundleEntries.add(bundleEntry);
			}

		}

		if (dto.getPrescriptions().size() > 0) {
			for (PrescriptionDTO obj : dto.getPrescriptions()) {
				BundleEntryComponent bundleEntry = new BundleEntryComponent();
				bundleEntry.setFullUrl("MedicationRequest/" + obj.getId());
				bundleEntry.setResource(ResourcePopulator.populateMedicationRequestResource(obj));
				listBundleEntries.add(bundleEntry);
			}

		}

		if (dto.getReport().getContents().size() > 0) {
			for (ReportContent obj : dto.getReport().getContents()) {
				BundleEntryComponent bundleEntry = new BundleEntryComponent();
				bundleEntry.setFullUrl("DocumentReference/" + obj.getId());
				bundleEntry.setResource(ResourcePopulator.populateDocumentReferenceResource(obj, dto.getPatient()));
				listBundleEntries.add(bundleEntry);
			}
		}

		return dischargeSummaryBundle;
	}

	private static Resource populateDischargeSummaryCompositionResource(CareContextData dto) {
		// TODO Auto-generated method stub
		return null;
	}

}
