package com.hip.feedlistener.fhir.ddh;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Bundle.BundleEntryComponent;
import org.hl7.fhir.r4.model.Bundle.BundleType;
import org.hl7.fhir.r4.model.Composition;
import org.hl7.fhir.r4.model.Composition.CompositionStatus;
import org.hl7.fhir.r4.model.Composition.SectionComponent;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.Meta;
import org.hl7.fhir.r4.model.Narrative;
import org.hl7.fhir.r4.model.Narrative.NarrativeStatus;
import org.hl7.fhir.r4.model.Reference;

import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.integrator.ReportContent;

public class WellnessRecordDDHParser {

	static String compUUID = null;
	static String fullUrl = "urn:uuid:";
	static String respiratoryRateId = UUID.randomUUID().toString();
	static String heartRateId = UUID.randomUUID().toString();
	static String bodyTempId = UUID.randomUUID().toString();
	static String bodyHeightId = UUID.randomUUID().toString();
	static String bodyWeightId = UUID.randomUUID().toString();
	static String bmiId = UUID.randomUUID().toString();
	static String sbpId = UUID.randomUUID().toString();
	static String dbpId = UUID.randomUUID().toString();
	static String stepCountId = UUID.randomUUID().toString();
	static String caloriesId = UUID.randomUUID().toString();
	static String sleepDurationId = UUID.randomUUID().toString();
	static String bodyFatMassId = UUID.randomUUID().toString();
	static String bloodGlucoseId = UUID.randomUUID().toString();
	static String fluidIntakeId = UUID.randomUUID().toString();
	static String caloriesIntakeId = UUID.randomUUID().toString();
	static String ageOfMenarcheId = UUID.randomUUID().toString();
	static String lastMensturalPeriodId = UUID.randomUUID().toString();
	static String dietTypeId = UUID.randomUUID().toString();
	static String tobaccoSmokingStatusId = UUID.randomUUID().toString();
	static String oxygenSaturationId = UUID.randomUUID().toString();

	public static Bundle populateWellnessRecordBundle(CareContextData dto) {

		//dto.getOrganization().setId("AHI101");
		//dto.getReport().setId("Report123");

		Bundle wellnessRecordBundle = new Bundle();

		wellnessRecordBundle.setId(dto.getId());

		Meta meta = wellnessRecordBundle.getMeta();
		meta.setVersionId("5");
		meta.setLastUpdatedElement(new InstantType(dto.getCreatedAt()));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DocumentBundle");

		/*
		 * Set Confidentiality as defined by affinity domain meta.addSecurity( new
		 * Coding("http://terminology.hl7.org/CodeSystem/v3-Confidentiality", "V",
		 * "very restricted"));
		 */

		// Set version-independent identifier for the Composition
		Identifier identifier = wellnessRecordBundle.getIdentifier();
		identifier.setSystem("http://hip.in");
		identifier.setValue(dto.getId());

		wellnessRecordBundle.setType(BundleType.DOCUMENT);

		wellnessRecordBundle.setTimestampElement(new InstantType(dto.getCreatedAt()));

		// Add resources entries for bundle with Full URL

		List<BundleEntryComponent> listBundleEntries = wellnessRecordBundle.getEntry();

		BundleEntryComponent bundleEntry1 = new BundleEntryComponent();
		compUUID = UUID.randomUUID().toString();
		bundleEntry1.setFullUrl(fullUrl + compUUID);
		bundleEntry1.setResource(populateWellnessRecordCompositionResource(dto));

		BundleEntryComponent bundleEntry2 = new BundleEntryComponent();
		bundleEntry2.setFullUrl(fullUrl + dto.getPatient().getPatientReferenceNumber());
		bundleEntry2.setResource(DDHResourcePopulator.populatePatientResource(dto.getPatient()));

		BundleEntryComponent bundleEntry3 = new BundleEntryComponent();
		bundleEntry3.setFullUrl(fullUrl + dto.getDoctor().getId());
		bundleEntry3.setResource(DDHResourcePopulator.populatePractitionerResource(dto.getDoctor()));

		BundleEntryComponent bundleEntry4 = new BundleEntryComponent();
		bundleEntry4.setFullUrl(fullUrl + respiratoryRateId);
		bundleEntry4.setResource(
				DDHResourcePopulator.populateRespitaryRateResource(dto.getWellnessRecord(), respiratoryRateId));

		BundleEntryComponent bundleEntry5 = new BundleEntryComponent();
		bundleEntry5.setFullUrl(fullUrl + heartRateId);
		bundleEntry5.setResource(DDHResourcePopulator.populateHeartRateResource(dto.getWellnessRecord(), heartRateId));

		BundleEntryComponent bundleEntry6 = new BundleEntryComponent();
		bundleEntry6.setFullUrl(fullUrl + bodyTempId);
		bundleEntry6
				.setResource(DDHResourcePopulator.populateBodyTemperatureResource(dto.getWellnessRecord(), bodyTempId));

		BundleEntryComponent bundleEntry7 = new BundleEntryComponent();
		bundleEntry7.setFullUrl(fullUrl + bodyHeightId);
		bundleEntry7
				.setResource(DDHResourcePopulator.populateBodyHeightResource(dto.getWellnessRecord(), bodyHeightId));

		BundleEntryComponent bundleEntry8 = new BundleEntryComponent();
		bundleEntry8.setFullUrl(fullUrl + bodyWeightId);
		bundleEntry8
				.setResource(DDHResourcePopulator.populateBodyWeightResource(dto.getWellnessRecord(), bodyWeightId));

		BundleEntryComponent bundleEntry9 = new BundleEntryComponent();
		bundleEntry9.setFullUrl(fullUrl + bmiId);
		bundleEntry9.setResource(DDHResourcePopulator.populateBMIResource(dto.getWellnessRecord(), bmiId));

		BundleEntryComponent bundleEntry10 = new BundleEntryComponent();
		bundleEntry10.setFullUrl(fullUrl + sbpId);
		bundleEntry10.setResource(DDHResourcePopulator.populateSystolicBloodPressureResource(dto.getWellnessRecord(), sbpId));
		
		BundleEntryComponent bundleEntry25 = new BundleEntryComponent();
		bundleEntry25.setFullUrl(fullUrl + dbpId);
		bundleEntry25.setResource(DDHResourcePopulator.populateDiastolicBloodPressureResource(dto.getWellnessRecord(), dbpId));

		BundleEntryComponent bundleEntry11 = new BundleEntryComponent();
		bundleEntry11.setFullUrl(fullUrl + stepCountId);
		bundleEntry11.setResource(DDHResourcePopulator.populateStepCountResource(dto.getWellnessRecord(), stepCountId));

		BundleEntryComponent bundleEntry12 = new BundleEntryComponent();
		bundleEntry12.setFullUrl(fullUrl + caloriesId);
		bundleEntry12
				.setResource(DDHResourcePopulator.populateCaloriesBurnedResource(dto.getWellnessRecord(), caloriesId));

		BundleEntryComponent bundleEntry13 = new BundleEntryComponent();
		bundleEntry13.setFullUrl(fullUrl + sleepDurationId);
		bundleEntry13.setResource(
				DDHResourcePopulator.populateSleepDurationResource(dto.getWellnessRecord(), sleepDurationId));

		BundleEntryComponent bundleEntry16 = new BundleEntryComponent();
		bundleEntry16.setFullUrl(fullUrl + bodyFatMassId);
		bundleEntry16
				.setResource(DDHResourcePopulator.populateBodyFatMassResource(dto.getWellnessRecord(), bodyFatMassId));

		BundleEntryComponent bundleEntry17 = new BundleEntryComponent();
		bundleEntry17.setFullUrl(fullUrl + bloodGlucoseId);
		bundleEntry17.setResource(
				DDHResourcePopulator.populateBloodGlucoseResource(dto.getWellnessRecord(), bloodGlucoseId));

		BundleEntryComponent bundleEntry18 = new BundleEntryComponent();
		bundleEntry18.setFullUrl(fullUrl + fluidIntakeId);
		bundleEntry18
				.setResource(DDHResourcePopulator.populateFluidIntakeResource(dto.getWellnessRecord(), fluidIntakeId));

		BundleEntryComponent bundleEntry19 = new BundleEntryComponent();
		bundleEntry19.setFullUrl(fullUrl + caloriesIntakeId);
		bundleEntry19.setResource(
				DDHResourcePopulator.populateCalorieIntakeResource(dto.getWellnessRecord(), caloriesIntakeId));

		//if(dto.getPatient().getGender().equals("F") || dto.getPatient().getGender().equals("f")) {
		BundleEntryComponent bundleEntry20 = new BundleEntryComponent();
		bundleEntry20.setFullUrl(fullUrl + ageOfMenarcheId);
		bundleEntry20.setResource(
				DDHResourcePopulator.populateAgeOfMenarcheResource(dto.getWellnessRecord(), ageOfMenarcheId));
		//}

		/*
		 * BundleEntryComponent bundleEntry21 = new BundleEntryComponent();
		 * bundleEntry21.setFullUrl(fullUrl + lastMensturalPeriodId);
		 * bundleEntry21.setResource(DDHResourcePopulator.
		 * populateLastMenstrualPeriodResource(dto.getWellnessRecord(),
		 * lastMensturalPeriodId));
		 * 
		 * BundleEntryComponent bundleEntry22 = new BundleEntryComponent();
		 * bundleEntry22.setFullUrl(fullUrl + dietTypeId);
		 * bundleEntry22.setResource(DDHResourcePopulator.populateDietTypeResource(dto.
		 * getWellnessRecord(), dietTypeId));
		 */

		BundleEntryComponent bundleEntry23 = new BundleEntryComponent();
		bundleEntry23.setFullUrl(fullUrl + tobaccoSmokingStatusId);
		bundleEntry23.setResource(DDHResourcePopulator.populateTobaccoSmokingStatusResource(dto.getWellnessRecord(),
				tobaccoSmokingStatusId));

		BundleEntryComponent bundleEntry24 = new BundleEntryComponent();
		bundleEntry24.setFullUrl(fullUrl + oxygenSaturationId);
		bundleEntry24.setResource(
				DDHResourcePopulator.populateOxygenSaturationResource(dto.getWellnessRecord(), oxygenSaturationId));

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
		listBundleEntries.add(bundleEntry12);
		listBundleEntries.add(bundleEntry13);
		listBundleEntries.add(bundleEntry16);
		listBundleEntries.add(bundleEntry17);
		listBundleEntries.add(bundleEntry18);
		listBundleEntries.add(bundleEntry19);
		listBundleEntries.add(bundleEntry20);
		// listBundleEntries.add(bundleEntry21);
		// listBundleEntries.add(bundleEntry22);
		listBundleEntries.add(bundleEntry23);
		listBundleEntries.add(bundleEntry24);
		listBundleEntries.add(bundleEntry25);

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

		return wellnessRecordBundle;

	}

	static Composition populateWellnessRecordCompositionResource(final CareContextData dto) {
		Composition composition = new Composition();

		// Set logical id of this artifact
		composition.setId(compUUID);

		// Set metadata about the resource - Version Id, Lastupdated Date, Profile
		Meta meta = composition.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType(dto.getCreatedAt()));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/WellnessRecord");

		// Set language of the resource content
		composition.setLanguage("en-IN");

		// Plain text representation of the concept
		Narrative text = composition.getText();
		text.setStatus(NarrativeStatus.GENERATED);
		text.setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\"><h4>Narrative with Details</h4></div>");

		// Set version-independent identifier for the Composition
		Identifier identifier = composition.getIdentifier();
		identifier.setSystem("https://ndhm.in/phr");
		identifier.setValue(dto.getId());

		// Status can be preliminary | final | amended | entered-in-error
		composition.setStatus(CompositionStatus.FINAL);

		// Kind of composition ("Wellness record")
		/*
		 * CodeableConcept type = composition.getType(); type.addCoding(new
		 * Coding("http://snomed.info/sct", "373942005", "Discharge summary"));
		 * type.setText("Wellness record");
		 */

		composition.getType().setText("Wellness Record");

		// Set subject - Who and/or what the composition/Wellness record is about
		composition.setSubject(new Reference().setReference(fullUrl + dto.getPatient().getPatientReferenceNumber())
				.setDisplay("Patient"));

		// Set Timestamp
		composition.setDateElement(new DateTimeType(dto.getCreatedAt()));

		// Set author - Who and/or what authored the composition/Wellness record
		composition.addAuthor(new Reference().setReference(fullUrl + dto.getDoctor().getId()));

		// Set a Human Readable name/title
		composition.setTitle("Wellness Record");

		SectionComponent section1 = new SectionComponent();
		section1.setTitle("Vital Signs");
		section1.addEntry(new Reference().setReference(respiratoryRateId))
				.addEntry(new Reference().setReference(heartRateId))
				.addEntry(new Reference().setReference(oxygenSaturationId))
				.addEntry(new Reference().setReference(bodyTempId))
				.addEntry(new Reference().setReference(sbpId))
		        .addEntry(new Reference().setReference(dbpId));

		SectionComponent section2 = new SectionComponent();
		section2.setTitle("Body Measurement");
		section2.addEntry(new Reference().setReference(bodyHeightId))
				.addEntry(new Reference().setReference(bodyWeightId)).addEntry(new Reference().setReference(bmiId));

		SectionComponent section3 = new SectionComponent();
		section3.setTitle("Physical Activity");
		section3.addEntry(new Reference().setReference(stepCountId)).addEntry(new Reference().setReference(caloriesId))
				.addEntry(new Reference().setReference(sleepDurationId));

		SectionComponent section4 = new SectionComponent();
		section4.setTitle("General Assessment");
		section4.addEntry(new Reference().setReference(bodyFatMassId))
				.addEntry(new Reference().setReference(bloodGlucoseId))
				.addEntry(new Reference().setReference(fluidIntakeId))
				.addEntry(new Reference().setReference(caloriesIntakeId));

		SectionComponent section5 = new SectionComponent();
		section5.setTitle("Women Health");
		section5.addEntry(new Reference().setReference(ageOfMenarcheId));
		// .addEntry(new Reference().setReference(lastMensturalPeriodId));

		SectionComponent section6 = new SectionComponent();
		section6.setTitle("Lifestyle");
		section6// .addEntry(new Reference().setReference(dietTypeId))
				.addEntry(new Reference().setReference(tobaccoSmokingStatusId));

		/*
		 * SectionComponent section7 = new SectionComponent();
		 * section7.setTitle("Document Reference"); section7.addEntry(new
		 * Reference().setReference(fullUrl + ));
		 */

		composition.addSection(section1);
		composition.addSection(section2);
		composition.addSection(section3);
		composition.addSection(section4);
		composition.addSection(section5);
		composition.addSection(section6);

		if (Objects.nonNull(dto.getReport().getContents())) {
			if (dto.getReport().getContents().size() > 0) {
				for (ReportContent obj : dto.getReport().getContents()) {
					SectionComponent section7 = new SectionComponent();
					section7.setTitle("Document Reference");
					section7.setCode(
							new CodeableConcept(new Coding("http://snomed.info/sct", "373942005", "Discharge summary")))
							.addEntry(new Reference().setReference(fullUrl + obj.getId()));
					composition.addSection(section7);
				}
			}
		}
		// composition.addSection(section7);

		return composition;

	}

}
