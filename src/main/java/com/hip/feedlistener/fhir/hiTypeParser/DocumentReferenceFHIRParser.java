package com.hip.feedlistener.fhir.hiTypeParser;

import java.util.Date;
import java.util.List;

import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Bundle.BundleEntryComponent;
import org.hl7.fhir.r4.model.Bundle.BundleType;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.Meta;

import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.integrator.ReportContent;

public class DocumentReferenceFHIRParser{

	public static Bundle populateDocumentReferenceBundle(CareContextData dto) {
		
		dto.getOrganization().setId("AHI101");
		dto.getReport().setId("Report123");

		Bundle documentReferenceBundle = new Bundle();

		// Set logical id of this artifact
		documentReferenceBundle.setId(dto.getId());

		// Set metadata about the resource - Version Id, Last updated Date, Profile
		Meta meta = documentReferenceBundle.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType(new Date(dto.getCreatedAt())));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DocumentBundle");

		// Set Confidentiality as defined by affinity domain
		// meta.addSecurity(new
		// Coding("http://terminology.hl7.org/CodeSystem/v3-Confidentiality", "V", "very
		// restricted"));

		// Set version-independent identifier for the Composition
		Identifier identifier = documentReferenceBundle.getIdentifier();
		identifier.setValue(dto.getId());
		identifier.setSystem("http://hip.in");

		// Set Bundle Type
		documentReferenceBundle.setType(BundleType.DOCUMENT);

		// Set Time stamp
		documentReferenceBundle.setTimestampElement(new InstantType(new Date(dto.getCreatedAt())));

		// Add resources entries for bundle with Full URL
		List<BundleEntryComponent> listBundleEntries = documentReferenceBundle.getEntry();

		if (dto.getReport().getContents().size() > 0) {
			for (ReportContent obj : dto.getReport().getContents()) {
				BundleEntryComponent bundleEntry = new BundleEntryComponent();
				bundleEntry.setFullUrl("DocumentReference/" + obj.getId());
				bundleEntry.setResource(ResourcePopulator.populateDocumentReferenceResource(obj, dto.getPatient()));
				listBundleEntries.add(bundleEntry);
			}
		}

		return documentReferenceBundle;
	}
}
