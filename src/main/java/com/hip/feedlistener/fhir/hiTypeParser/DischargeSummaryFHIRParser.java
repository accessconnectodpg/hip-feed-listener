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
import com.ahi.fhir.model.integrator.ReportContent;
import com.hip.feedlistener.fhir.hiTypeParser.ResourcePopulator;


public class DischargeSummaryFHIRParser {
	
	public static Bundle populateDischargeSummaryBundle(CareContextData dto)
	{
		dto.getOrganization().setId("AHI101");
		dto.getReport().setId("Report123");
		
		Bundle dischargeSummaryBundle = new Bundle();

		// Set logical id of this artifact
		dischargeSummaryBundle.setId("diagnostic-bundle-01");

		// Set metadata about the resource - Version Id, Las tupdated Date, Profile
		Meta meta = dischargeSummaryBundle.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType(new Date(dto.getCreatedAt())));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DocumentBundle");

		// Set Confidentiality as defined by affinity domain
		//meta.addSecurity(new Coding("http://terminology.hl7.org/CodeSystem/v3-Confidentiality", "V", "very restricted"));

		// Set version-independent identifier for the Composition
		Identifier identifier = dischargeSummaryBundle.getIdentifier();
		identifier.setValue(dto.getId());
		identifier.setSystem("http://hip.in");

		// Set Bundle Type
		dischargeSummaryBundle.setType(BundleType.DOCUMENT);

		// Set Timestamp
		dischargeSummaryBundle.setTimestampElement(new InstantType(new Date(dto.getCreatedAt())));

		// Add resources entries for bundle with Full URL
		List<BundleEntryComponent> listBundleEntries = dischargeSummaryBundle.getEntry();

		BundleEntryComponent bundleEntry1 = new BundleEntryComponent();
		bundleEntry1.setFullUrl("Composition/" + dto.getId());
		bundleEntry1.setResource(populateDischargeSummaryCompositionResource(dto));
		
		BundleEntryComponent bundleEntry2 = new BundleEntryComponent();
		bundleEntry2.setFullUrl("Patient/"+ dto.getPatient().getPatientReferenceNumber());
		bundleEntry2.setResource(ResourcePopulator.populatePatientResource(dto.getPatient()));

		BundleEntryComponent bundleEntry3 = new BundleEntryComponent();
		bundleEntry3.setFullUrl("Practitioner/"+ dto.getDoctor().getId());
		bundleEntry3.setResource(ResourcePopulator.populatePractitionerResource(dto.getDoctor()));

		BundleEntryComponent bundleEntry3 = new BundleEntryComponent();
		bundleEntry3.setFullUrl("Organization/"+ dto.getOrganization().getId());
		bundleEntry3.setResource(ResourcePopulator.populateOrganizationResource(dto.getOrganization()));

		BundleEntryComponent bundleEntry4 = new BundleEntryComponent();
		//bundleEntry4.setFullUrl("Organization/Organization-02");
		//bundleEntry4.setResource(ResourcePopulator.populateSecondOrganizationResource());

		

		BundleEntryComponent bundleEntry6 = new BundleEntryComponent();
		bundleEntry6.setFullUrl("Encounter/"+dto.getVisitId());
		bundleEntry6.setResource(ResourcePopulator.populateEncounterResource(dto));

		BundleEntryComponent bundleEntry7 = new BundleEntryComponent();
		bundleEntry7.setFullUrl("Appointment/" + dto.getVisitId());
		bundleEntry7.setResource(ResourcePopulator.populateAppointmentResource(dto));

		BundleEntryComponent bundleEntry8 = new BundleEntryComponent();
		bundleEntry8.setFullUrl("Condition/Condition-01");
		bundleEntry8.setResource(ResourcePopulator.populateConditionResource(dto));

		BundleEntryComponent bundleEntry9 = new BundleEntryComponent();
		bundleEntry9.setFullUrl("Condition/Condition-02");
		bundleEntry9.setResource(ResourcePopulator.populateSecondConditionResource(dto));

		BundleEntryComponent bundleEntry10 = new BundleEntryComponent();
		bundleEntry10.setFullUrl("DiagnosticReport/DiagnosticReport-01");
		bundleEntry10.setResource(ResourcePopulator.populateDiagonosticReportLabResource(dto));

		BundleEntryComponent bundleEntry11 = new BundleEntryComponent();
		bundleEntry11.setFullUrl("Observation/Observation-cholesterol");
		bundleEntry11.setResource(ResourcePopulator.populateCholesterolObservationResource(dto));

		BundleEntryComponent bundleEntry12 = new BundleEntryComponent();
		bundleEntry12.setFullUrl("Observation/Observation-triglyceride");
		bundleEntry12.setResource(ResourcePopulator.populateTriglycerideObservationResource(dto));

		BundleEntryComponent bundleEntry13 = new BundleEntryComponent();
		bundleEntry13.setFullUrl("Procedure/Procedure-01");
		bundleEntry13.setResource(ResourcePopulator.populateProcedureResource(dto));

		BundleEntryComponent bundleEntry14 = new BundleEntryComponent();
		bundleEntry14.setFullUrl("Procedure/Procedure-02");
		bundleEntry14.setResource(ResourcePopulator.populateSecondProcedureResource(dto));

		BundleEntryComponent bundleEntry15 = new BundleEntryComponent();
		bundleEntry15.setFullUrl("MedicationRequest/MedicationRequest-01");
		bundleEntry15.setResource(ResourcePopulator.populateMedicationRequestResource(dto));

		BundleEntryComponent bundleEntry16 = new BundleEntryComponent();
		bundleEntry16.setFullUrl("CarePlan/CarePlan-01");
		bundleEntry16.setResource(ResourcePopulator.populateCarePlanResource(dto));

		listBundleEntries.add(bundleEntry1);
		listBundleEntries.add(bundleEntry2);
		listBundleEntries.add(bundleEntry3);
		listBundleEntries.add(bundleEntry4);
		listBundleEntries.add(bundleEntry5);
		listBundleEntries.add(bundleEntry6);
		listBundleEntries.add(bundleEntry7);
		//listBundleEntries.add(bundleEntry8);
		//listBundleEntries.add(bundleEntry9);
		//listBundleEntries.add(bundleEntry10);
		//listBundleEntries.add(bundleEntry11);
		//listBundleEntries.add(bundleEntry12);
		//listBundleEntries.add(bundleEntry13);
		//listBundleEntries.add(bundleEntry14);
		//listBundleEntries.add(bundleEntry15);
		//listBundleEntries.add(bundleEntry16);
		
		 if(dto.getReport().getContents().size()>0) {
			 for (ReportContent obj : dto.getReport().getContents()) {
				 BundleEntryComponent bundleEntry17 = new BundleEntryComponent();
				 bundleEntry17.setFullUrl("DocumentReference/" +  obj.getId());
			     bundleEntry17.setResource(ResourcePopulator.populateDocumentReferenceResource(obj,dto.getPatient()));
			     listBundleEntries.add(bundleEntry17);
			 }
			 }
		

		return dischargeSummaryBundle;
	}

	private static Resource populateDischargeSummaryCompositionResource(CareContextData dto) {
		// TODO Auto-generated method stub
		return null;
	}

}
