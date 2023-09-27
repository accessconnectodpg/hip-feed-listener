package com.hip.feedlistener.fhir.hiTypeParser;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Composition;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.Meta;
import org.hl7.fhir.r4.model.Narrative;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.Resource;
import org.hl7.fhir.r4.model.Bundle.BundleEntryComponent;
import org.hl7.fhir.r4.model.Bundle.BundleType;
import org.hl7.fhir.r4.model.Composition.CompositionStatus;
import org.hl7.fhir.r4.model.Composition.DocumentConfidentiality;
import org.hl7.fhir.r4.model.Composition.SectionComponent;
import org.hl7.fhir.r4.model.Narrative.NarrativeStatus;

import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.integrator.ConditionDTO;
import com.ahi.fhir.model.integrator.DiagnosticReportDTO;
import com.ahi.fhir.model.integrator.ObservationDTO;
import com.ahi.fhir.model.integrator.PrescriptionDTO;
import com.ahi.fhir.model.integrator.ProcedureDTO;
import com.ahi.fhir.model.integrator.ReportContent;

public class HealthDocumentRecordFHIRParser {

	public static Bundle populateHealthDocumentRecordBundle(CareContextData dto) {

		dto.getOrganization().setId("AHI101");
		dto.getReport().setId("Report123");

		Bundle healthDocumentRecordBundle = new Bundle();

		// Set logical id of this artifact
		healthDocumentRecordBundle.setId(dto.getId());

		// Set metadata about the resource - Version Id, Last updated Date, Profile
		Meta meta = healthDocumentRecordBundle.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType(new Date(dto.getCreatedAt())));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DocumentBundle");

		// Set Confidentiality as defined by affinity domain
		// meta.addSecurity(new
		// Coding("http://terminology.hl7.org/CodeSystem/v3-Confidentiality", "V", "very
		// restricted"));

		// Set version-independent identifier for the Composition
		Identifier identifier = healthDocumentRecordBundle.getIdentifier();
		identifier.setValue(dto.getId());
		identifier.setSystem("http://hip.in");

		// Set Bundle Type
		healthDocumentRecordBundle.setType(BundleType.DOCUMENT);

		// Set Time stamp
		healthDocumentRecordBundle.setTimestampElement(new InstantType(new Date(dto.getCreatedAt())));

		// Add resources entries for bundle with Full URL
		List<BundleEntryComponent> listBundleEntries = healthDocumentRecordBundle.getEntry();

		BundleEntryComponent bundleEntry1 = new BundleEntryComponent();
		bundleEntry1.setFullUrl("Composition/" + dto.getId());
		bundleEntry1.setResource(populateHealthDocumentRecordCompositionResource(dto));

		BundleEntryComponent bundleEntry2 = new BundleEntryComponent();
		bundleEntry2.setFullUrl("Patient/" + dto.getPatient().getPatientReferenceNumber());
		bundleEntry2.setResource(ResourcePopulator.populatePatientResource(dto.getPatient()));

		BundleEntryComponent bundleEntry3 = new BundleEntryComponent();
		bundleEntry3.setFullUrl("Practitioner/" + dto.getDoctor().getId());
		bundleEntry3.setResource(ResourcePopulator.populatePractitionerResource(dto.getDoctor()));

		BundleEntryComponent bundleEntry4 = new BundleEntryComponent();
		bundleEntry4.setFullUrl("Organization/" + dto.getOrganization().getId());
		bundleEntry4.setResource(ResourcePopulator.populateOrganizationResource(dto.getOrganization()));

		listBundleEntries.add(bundleEntry1);
		listBundleEntries.add(bundleEntry2);
		listBundleEntries.add(bundleEntry3);
		listBundleEntries.add(bundleEntry4);

		if (Objects.nonNull(dto.getReport().getContents())) {
			if (dto.getReport().getContents().size() > 0) {
				for (ReportContent obj : dto.getReport().getContents()) {
					BundleEntryComponent bundleEntry = new BundleEntryComponent();
					bundleEntry.setFullUrl("DocumentReference/" + obj.getId());
					bundleEntry.setResource(ResourcePopulator.populateDocumentReferenceResource(obj, dto.getPatient()));
					listBundleEntries.add(bundleEntry);
				}
			}
		}

		return healthDocumentRecordBundle;
	}

	// Populate Composition for HealthDocument
	static Composition populateHealthDocumentRecordCompositionResource(final CareContextData dto) {
		Composition composition = new Composition();

		// Set logical id of this artifact
		composition.setId(dto.getId());

		// Set metadata about the resource - Version Id, Last updated Date, Profile
		Meta meta = composition.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType(new Date(dto.getCreatedAt())));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/HealthDocumentRecord");

		// Set language of the resource content
		composition.setLanguage("en-IN");

		// Plain text representation of the concept
		Narrative text = composition.getText();
		text.setStatus((NarrativeStatus.GENERATED));
		// text.setDivAsString(
		// "<div xmlns=\"http://www.w3.org/1999/xhtml\"><h4>Narrative with
		// Details</h4><p>This is a Discharge Summary record for Patient ABC. Generated
		// Summary: id: 1; Medical Record Number = 1234 (System :
		// {https://healthid.ndhm.gov.in}); active; ABC ; ph: +919818512600(HOME);
		// gender: male; birthDate: 1981-01-12</p></div>");

		// Set version-independent identifier for the Composition
		Identifier identifier = composition.getIdentifier();
		identifier.setSystem("https://ndhm.in/phr");
		identifier.setValue(dto.getId());

		// Status can be preliminary | final | amended | entered-in-error
		composition.setStatus(CompositionStatus.FINAL);

		// Kind of composition ("HealthDocument record")
		CodeableConcept type = composition.getType();
		type.addCoding(new Coding("http://snomed.info/sct", "419891008", "Record artifact"));
		type.setText("Record artifact");

		// Set subject - Who and/or what the composition/HealthDocument record is
		// about
		composition.setSubject(new Reference().setReference("Patient/" + dto.getPatient().getPatientReferenceNumber()));

		// Set Context of the Composition
		composition.setEncounter(new Reference().setReference("Encounter/" + dto.getVisitId()));

		// Set Time stamp
		composition.setDateElement(new DateTimeType(new Date(dto.getCreatedAt())));

		// Set author - Who and/or what authored the composition/HealthDocument record
		composition.addAuthor(new Reference().setReference("Practitioner/" + dto.getDoctor().getId()));

		// Set a Human Readable name/title
		composition.setTitle("Health Document");

		// Set confidentiality as defined by affinity domain
		composition.setConfidentiality(DocumentConfidentiality.N);

		// Set Custodian - Organization which maintains the composition
		composition.setCustodian(new Reference().setReference("Organization/" + dto.getOrganization().getId()));

		// Entry is a reference to data that supports this section

		List<SectionComponent> sectionList = new ArrayList<SectionComponent>();

		if (Objects.nonNull(dto.getReport().getContents())) {
			if (dto.getReport().getContents().size() > 0) {
				for (ReportContent obj : dto.getReport().getContents()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Heath Document record");
					section.addEntry(new Reference().setReference("DocumentReference/" + obj.getId()));
					sectionList.add(section);
				}
			}
		}
		composition.setSection(sectionList);

		return composition;
	}

}
