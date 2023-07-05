package com.hip.feedlistener.fhir.parser;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.filefilter.WildcardFileFilter;
import org.hl7.fhir.common.hapi.validation.support.CommonCodeSystemsTerminologyService;
import org.hl7.fhir.common.hapi.validation.support.InMemoryTerminologyServerValidationSupport;
import org.hl7.fhir.common.hapi.validation.support.PrePopulatedValidationSupport;
import org.hl7.fhir.common.hapi.validation.support.SnapshotGeneratingValidationSupport;
import org.hl7.fhir.common.hapi.validation.support.ValidationSupportChain;
import org.hl7.fhir.common.hapi.validation.validator.FhirInstanceValidator;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Bundle.BundleEntryComponent;
import org.hl7.fhir.r4.model.Bundle.BundleType;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Composition;
import org.hl7.fhir.r4.model.Composition.CompositionStatus;
import org.hl7.fhir.r4.model.Composition.SectionComponent;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.Meta;
import org.hl7.fhir.r4.model.Narrative;
import org.hl7.fhir.r4.model.Narrative.NarrativeStatus;

import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.integrator.ReportContent;

import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.StructureDefinition;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.support.DefaultProfileValidationSupport;
import ca.uhn.fhir.parser.DataFormatException;
import ca.uhn.fhir.parser.IParser;
import ca.uhn.fhir.validation.FhirValidator;
import ca.uhn.fhir.validation.SingleValidationMessage;
import ca.uhn.fhir.validation.ValidationResult;

public class WellnessRecordSample {

	// The FHIR context is the central starting point for the use of the HAPI FHIR
	// API
	// It should be created once, and then used as a factory for various other types
	// of objects (parsers, clients, etc.)
	static FhirContext ctx = FhirContext.forR4();
	static FhirInstanceValidator instanceValidator;
	static FhirValidator validator;
	
	/*public static void main(String[] args) throws DataFormatException, IOException {
	public void main(String[] args) throws DataFormatException, IOException {
		// Initialize validation support and loads all required profiles
		init();

		Bundle WellnessRecordBundle = populateWellnessRecordBundle();

		if (validate(WellnessRecordBundle)) {
			System.out.println("Validated populated WellnessRecord bundle successfully");

			// Instantiate a new parser
			IParser parser;

			// Enter file path (Eg: C://generatedexamples//bundle-prescriptionrecord.json)
			// Depending on file type xml/json instantiate the parser
			File file;
			Scanner scanner = new Scanner(System.in);
			System.out.println("\nEnter file path to write bundle");
			String filePath = scanner.nextLine();
			if (FilenameUtils.getExtension(filePath).equals("json")) {
				parser = ctx.newJsonParser();
			} else if (FilenameUtils.getExtension(filePath).equals("xml")) {
				parser = ctx.newXmlParser();
			} else {
				System.out.println("Invalid file extention!");
				if (scanner != null)
					scanner.close();
				return;
			}

			// Indent the output
			parser.setPrettyPrint(true);

			// Serialize populated bundle
			String serializeBundle = parser.encodeResourceToString(WellnessRecordBundle);

			// Write serialized bundle in xml/json file
			file = new File(filePath);
			file.createNewFile();
			FileWriter writer = new FileWriter(file);
			writer.write(serializeBundle);
			writer.flush();
			writer.close();
			scanner.close();
			
			// Parse the xml/json file
			IBaseResource resource = parser.parseResource(new FileReader(new File(filePath)));

			// Validate Parsed file
			if (validate(resource)) {
				System.out.println("Validated parsed file successfully");
			} else {
				System.out.println("Failed to validate parsed file");
			}
		} else {
			System.out.println("Failed to validate populate Wellness Record bundle");
		}
	}*/
	

	static Composition populateWellnessRecordCompositionResource() {
		Composition composition = new Composition();

		// Set logical id of this artifact
		composition.setId("Composition/1");

		// Set metadata about the resource - Version Id, Lastupdated Date, Profile
		Meta meta = composition.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType("2020-07-09T15:32:26.605+05:30"));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/WellnessRecord");

		// Set language of the resource content
		composition.setLanguage("en-IN");

		// Plain text representation of the concept
		Narrative text = composition.getText();
		text.setStatus(NarrativeStatus.GENERATED);
		text.setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\"><h4>Narrative with Details</h4><p>This is a Wellness Record of Patient ABC. Generated Summary: id: 1; Medical Record Number = 1234 (System : {https://healthid.ndhm.gov.in}); active; ABC ; ph: +919818512600(HOME); gender: female; birthDate: 1981-01-12</p><p><b>Observation Details:</b><table><tr><td><b>Observation</b></td><td><b>Value</b></td></tr><tr><td>Respiratory rate</td><td>26 breaths/minute</td></tr><tr><td>Heart rate</td><td>44 beats/minute</td></tr><tr><td>Oxygen saturation in Arterial blood</td><td>99 %</td></tr><tr><td>Body surface temperature</td><td>36.5 Cel</td></tr><tr><td>Body height</td><td>66.899999999999991 in</td></tr><tr><td>Body Weight</td><td>185 lbs</td></tr><tr><td>Body mass index (BMI) [Ratio]</td><td>16.2 kg/m2</td></tr><tr><td>Blood pressure panel with all children optional</td><td><ul><li>Systolic blood pressure : 107 mmHg</li><li>Diastolic blood pressure : 60 mmHg</li></ul></td></tr><tr><td>Number of steps in unspecified time Pedometer</td><td>10000 steps</td></tr><tr><td>Calories burned</td><td>800 kcal</td></tr><tr><td>Sleep duration</td><td>8 h</td></tr><tr><td>Body fat [Mass] Calculated</td><td>11 kg</td></tr><tr><td>Glucose [Mass/volume] in Blood</td><td>142 mg/dL</td></tr><tr><td>Fluid intake oral Estimated</td><td>3 Litres</td></tr><tr><td>Calorie intake total</td><td>1750 kcal</td></tr><tr><td>Age at menarche</td><td>14 age</td></tr><tr><td>Last menstrual period start date</td><td>110120 MMDDYY</td></tr><tr><td>Diet [Type]</td><td>Vegan</td></tr><tr><td>Finding of tobacco smoking behavior</td><td>Never smoked tobacco</td></tr></table></p></div>");

		// Set version-independent identifier for the Composition
		Identifier identifier = composition.getIdentifier();
		identifier.setSystem("https://ndhm.in/phr");
		identifier.setValue("645bb0c3-ff7e-4123-bef5-3852a4784813");

		// Status can be preliminary | final | amended | entered-in-error
		composition.setStatus(CompositionStatus.FINAL);

		// Kind of composition ("Wellness record")
		composition.getType().setText("Wellness Record");

		// Set subject - Who and/or what the composition/Wellness record is about
		composition.setSubject(new Reference().setReference("Patient/Patient-01").setDisplay("ABC"));

		// Set Timestamp
		composition.setDateElement(new DateTimeType("2020-07-09T15:32:26.605+05:30"));

		// Set author - Who and/or what authored the composition/Wellness record
		composition.addAuthor(new Reference().setReference("Practitioner/Practitioner-01").setDisplay("Dr DEF"));

		// Set a Human Readable name/title
		composition.setTitle("Wellness Record");

		
		SectionComponent section1 = new SectionComponent();
		section1.setTitle("Vital Signs");
		section1.addEntry(new Reference().setReference("Observation/respiratory-rate")).addEntry(new Reference().setReference("Observation/heart-rate")).addEntry(new Reference().setReference("Observation/oxygen-saturation")).addEntry(new Reference().setReference("Observation/body-temperature")).addEntry(new Reference().setReference("Observation/blood-pressure"));
		
		
		SectionComponent section2 = new SectionComponent();
		section2.setTitle("Body Measurement");
		section2.addEntry(new Reference().setReference("Observation/body-height")).addEntry(new Reference().setReference("Observation/body-weight")).addEntry(new Reference().setReference("Observation/bmi"));
		
		
		SectionComponent section3 = new SectionComponent();
		section3.setTitle("Physical Activity");
		section3.addEntry(new Reference().setReference("Observation/StepCount")).addEntry(new Reference().setReference("Observation/CaloriesBurned")).addEntry(new Reference().setReference("Observation/SleepDuration"));
		
		
		SectionComponent section4 = new SectionComponent();
		section4.setTitle("General Assessment");
		section4.addEntry(new Reference().setReference("Observation/BodyFatMass")).addEntry(new Reference().setReference("Observation/BloodGlucose")).addEntry(new Reference().setReference("Observation/FluidIntake")).addEntry(new Reference().setReference("Observation/CalorieIntake"));
		

		SectionComponent section5 = new SectionComponent();
		section5.setTitle("Women Health");
		section5.addEntry(new Reference().setReference("Observation/AgeOfMenarche")).addEntry(new Reference().setReference("Observation/LastMenstrualPeriod"));
		
		SectionComponent section6 = new SectionComponent();
		section6.setTitle("Lifestyle");
		section6.addEntry(new Reference().setReference("Observation/DietType")).addEntry(new Reference().setReference("Observation/TobaccoSmokingStatus"));
		
		SectionComponent section7 = new SectionComponent();
		section7.setTitle("Document Reference");
		section7.addEntry(new Reference().setReference("DocumentReference/DocumentReference-01"));
		
		
		
		
		
		
		composition.addSection(section1);
		composition.addSection(section2);
		composition.addSection(section3);
		composition.addSection(section4);
		composition.addSection(section5);
		composition.addSection(section6);
		composition.addSection(section7);

		return composition;

	}
	
	

	public static Bundle populateWellnessRecordBundle(CareContextData dto) {
		
		dto.getOrganization().setId("AHI101");
		//dto.getReport().setId("diagnosticReport123");
		String compositionId= UUID.randomUUID().toString();

		Bundle WellnessRecordBundle = new Bundle();

		// Set logical id of this artifact
		WellnessRecordBundle.setId("WellnessRecord-example-01");

		// Set metadata about the resource - Version Id, Lastupdated Date, Profile
		Meta meta = WellnessRecordBundle.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType("2020-07-09T15:32:26.605+05:30"));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DocumentBundle");

		// Set Confidentiality as defined by affinity domain
		meta.addSecurity(new Coding("http://terminology.hl7.org/CodeSystem/v3-Confidentiality", "V", "very restricted"));

		// Set version-independent identifier for the Composition
		Identifier identifier = WellnessRecordBundle.getIdentifier();
		identifier.setSystem("http://hip.in");
		identifier.setValue("305fecc2-4ba2-46cc-9ccd-efa755aff51d");

		// Set Bundle Type
		WellnessRecordBundle.setType(BundleType.DOCUMENT);

		// Set Timestamp
		WellnessRecordBundle.setTimestampElement(new InstantType(new Date(dto.getCreatedAt())));

		// Add resources entries for bundle with Full URL

		List<BundleEntryComponent> listBundleEntries = WellnessRecordBundle.getEntry();

		BundleEntryComponent bundleEntry1 = new BundleEntryComponent();
		bundleEntry1.setFullUrl("Composition/" + compositionId);
		bundleEntry1.setResource(populateWellnessRecordCompositionResource());

		BundleEntryComponent bundleEntry2 = new BundleEntryComponent();
		bundleEntry2.setFullUrl("Practitioner/" + dto.getDoctor().getId());
		bundleEntry2.setResource(ResourcePopulator.populatePractitionerResource(dto.getDoctor()));
		
		BundleEntryComponent bundleEntry3 = new BundleEntryComponent();
		bundleEntry3.setFullUrl("Patient/" + dto.getPatient().getPatientReferenceNumber());
		bundleEntry3.setResource(ResourcePopulator.populatePatientResource(dto.getPatient()));
		
		BundleEntryComponent bundleEntry4=new BundleEntryComponent();
		bundleEntry4.setFullUrl("Observation/respiratory-rate");
		bundleEntry4.setResource(ResourcePopulator.populateRespitaryRateResource());
		
		BundleEntryComponent bundleEntry5=new BundleEntryComponent();
		bundleEntry5.setFullUrl("Observation/heart-rate");
		bundleEntry5.setResource(ResourcePopulator.populateHeartRateResource());
		

		BundleEntryComponent bundleEntry25=new BundleEntryComponent();
		bundleEntry25.setFullUrl("Observation/oxygen-saturation");
		bundleEntry25.setResource(ResourcePopulator.populateOxygenSaturationResource());
		

		BundleEntryComponent bundleEntry6=new BundleEntryComponent();
		bundleEntry6.setFullUrl("Observation/body-temperature");
		bundleEntry6.setResource(ResourcePopulator.populateBodyTemperatureResource());
		

		BundleEntryComponent bundleEntry7=new BundleEntryComponent();
		bundleEntry7.setFullUrl("Observation/body-height");
		bundleEntry7.setResource(ResourcePopulator.populateBodyHeightResource());
		

		BundleEntryComponent bundleEntry8=new BundleEntryComponent();
		bundleEntry8.setFullUrl("Observation/body-weight");
		bundleEntry8.setResource(ResourcePopulator.populateBodyWeightResource());
		

		BundleEntryComponent bundleEntry9=new BundleEntryComponent();
		bundleEntry9.setFullUrl("Observation/bmi");
		bundleEntry9.setResource(ResourcePopulator.populateBMIResource());
		
		
		 BundleEntryComponent bundleEntry10=new BundleEntryComponent();
		 bundleEntry10.setFullUrl("Observation/blood-pressure");
		 bundleEntry10.setResource(ResourcePopulator.populateBloodPressureResource());
	
		 

		BundleEntryComponent bundleEntry11=new BundleEntryComponent();
		bundleEntry11.setFullUrl("Observation/StepCount");
		bundleEntry11.setResource(ResourcePopulator.populateStepCountResource());
		

		BundleEntryComponent bundleEntry12=new BundleEntryComponent();
		bundleEntry12.setFullUrl("Observation/CaloriesBurned");
		bundleEntry12.setResource(ResourcePopulator.populateCaloriesBurnedResource());
		
		

		BundleEntryComponent bundleEntry13=new BundleEntryComponent();
		bundleEntry13.setFullUrl("Observation/SleepDuration");
		bundleEntry13.setResource(ResourcePopulator.populateSleepDurationResource());
		


		BundleEntryComponent bundleEntry16=new BundleEntryComponent();
		bundleEntry16.setFullUrl("Observation/BodyFatMass");
		bundleEntry16.setResource(ResourcePopulator.populateBodyFatMassResource());
		

		BundleEntryComponent bundleEntry17=new BundleEntryComponent();
		bundleEntry17.setFullUrl("Observation/BloodGlucose");
		bundleEntry17.setResource(ResourcePopulator.populateBloodGlucoseResource());
		

		BundleEntryComponent bundleEntry18=new BundleEntryComponent();
		bundleEntry18.setFullUrl("Observation/FluidIntake");
		bundleEntry18.setResource(ResourcePopulator.populateFluidIntakeResource());
		

		BundleEntryComponent bundleEntry19=new BundleEntryComponent();
		bundleEntry19.setFullUrl("Observation/CalorieIntake");
		bundleEntry19.setResource(ResourcePopulator.populateCalorieIntakeResource());
		

		BundleEntryComponent bundleEntry20=new BundleEntryComponent();
		bundleEntry20.setFullUrl("Observation/AgeOfMenarche");
		bundleEntry20.setResource(ResourcePopulator.populateAgeOfMenarcheResource());
		

		BundleEntryComponent bundleEntry21=new BundleEntryComponent();
		bundleEntry21.setFullUrl("Observation/LastMenstrualPeriod");
		bundleEntry21.setResource(ResourcePopulator.populateLastMenstrualPeriodResource());
		

		BundleEntryComponent bundleEntry22=new BundleEntryComponent();
		bundleEntry22.setFullUrl("Observation/DietType");
		bundleEntry22.setResource(ResourcePopulator.populateDietTypeResource());
		

		BundleEntryComponent bundleEntry23=new BundleEntryComponent();
		bundleEntry23.setFullUrl("Observation/TobaccoSmokingStatus");
		bundleEntry23.setResource(ResourcePopulator.populateTobaccoSmokingStatusResource());
		

		listBundleEntries.add(bundleEntry1);
		listBundleEntries.add(bundleEntry2);
		listBundleEntries.add(bundleEntry3);
		listBundleEntries.add(bundleEntry4);
		listBundleEntries.add(bundleEntry5);
		listBundleEntries.add(bundleEntry25);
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
		listBundleEntries.add(bundleEntry21);


		listBundleEntries.add(bundleEntry22);
		listBundleEntries.add(bundleEntry23);
		
		  if(dto.getReport().getContents().size()>0) {
				
				for (ReportContent obj : dto.getReport().getContents()) {
					BundleEntryComponent bundleEntry24 = new BundleEntryComponent();
					bundleEntry24.setFullUrl("DocumentReference/" + obj.getId());
					bundleEntry24.setResource(ResourcePopulator.populateDocumentReferenceResource(obj,dto.getPatient()));
					listBundleEntries.add(bundleEntry24);
				}	
			}
		
		return WellnessRecordBundle;

	}
	
	
	
	

	/**
	 * This method initiates loading of FHIR default profiles and NDHM profiles for
	 * validation
	 */
	static void init() throws DataFormatException, FileNotFoundException {

		// Create xml parser object for reading profiles
		IParser parser = ctx.newXmlParser();

		// Create a chain that will hold our modules
		ValidationSupportChain supportChain = new ValidationSupportChain();

		// Add Default Profile Support
		// DefaultProfileValidationSupport supplies base FHIR definitions. This is
		// generally required
		// even if you are using custom profiles, since those profiles will derive from
		// the base
		// definitions.
		DefaultProfileValidationSupport defaultSupport = new DefaultProfileValidationSupport(ctx);

		// Create a PrePopulatedValidationSupport which can be used to load custom
		// definitions.
		// In this example we're loading all the custom Profile Structure Definitions,
		// in other scenario we might
		// load many StructureDefinitions, ValueSets, CodeSystems, etc.
		PrePopulatedValidationSupport prePopulatedSupport = new PrePopulatedValidationSupport(ctx);
		StructureDefinition sd;

		/** LOADING PROFILES **/
		// Read all Profile Structure Definitions
		String[] fileList = new File("<path for folder where all profiles are copied>")
				.list(new WildcardFileFilter("*.xml"));
		for (String file : fileList) {
			// Parse All Profiles and add to prepopulated support
			sd = parser.parseResource(StructureDefinition.class,
					new FileReader("<path for folder where all profiles are copied>" + file));
			prePopulatedSupport.addStructureDefinition(sd);
		}

		// Add Snapshot Generation Support
		SnapshotGeneratingValidationSupport snapshotGenerator = new SnapshotGeneratingValidationSupport(ctx);

		// Add prepopulated support consisting all structure definitions and Terminology
		// support
		supportChain.addValidationSupport(defaultSupport);
		supportChain.addValidationSupport(prePopulatedSupport);
		supportChain.addValidationSupport(snapshotGenerator);
		supportChain.addValidationSupport(new InMemoryTerminologyServerValidationSupport(ctx));
		supportChain.addValidationSupport(new CommonCodeSystemsTerminologyService(ctx));

		// Create a validator using the FhirInstanceValidator module and register.
		instanceValidator = new FhirInstanceValidator(supportChain);
		validator = ctx.newValidator().registerValidatorModule(instanceValidator);

	}

	/**
	 * This method validates the FHIR resources
	 */
	static boolean validate(IBaseResource resource) {
		// Validate
		ValidationResult result = validator.validateWithResult(resource);

		// The result object now contains the validation results
		for (SingleValidationMessage next : result.getMessages()) {
			System.out.println(next.getSeverity().name() + " : " + next.getLocationString() + " " + next.getMessage());
		}

		return result.isSuccessful();
	}

}
