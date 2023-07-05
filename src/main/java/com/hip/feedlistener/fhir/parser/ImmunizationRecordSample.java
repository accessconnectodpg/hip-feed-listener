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
import org.hl7.fhir.r4.model.CodeableConcept;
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

public class ImmunizationRecordSample {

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

		Bundle immunizationRecordBundle = populateImmunizationRecordBundle();

		if (validate(immunizationRecordBundle)) {
			System.out.println("Validated populated ImmunizationRecord bundle successfully");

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
			String serializeBundle = parser.encodeResourceToString(immunizationRecordBundle);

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
			System.out.println("Failed to validate populate Immunization Record bundle");
		}
	}*/

	static Composition populateImmunizationRecordCompositionResource() {
		Composition composition = new Composition();

		// Set logical id of this artifact
		composition.setId("Composition-01");

		// Set metadata about the resource - Version Id, Lastupdated Date, Profile
		Meta meta = composition.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType("2020-07-09T15:32:26.605+05:30"));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/ImmunizationRecord");

		// Set language of the resource content
		composition.setLanguage("en-IN");

		// Plain text representation of the concept
		Narrative text = composition.getText();
		text.setStatus(NarrativeStatus.GENERATED);
		text.setDivAsString(
				"<div xmlns=\"http://www.w3.org/1999/xhtml\"><h4>Narrative with Details</h4><p>This is a Immunization record for Patient ABC. <b>Generated Narrative with Details</b></p><p><b>Patient Summary: </b><p>Id: 1; Patient Identifier = 22-7225-4829-5255 (System : {https://healthid.ndhm.gov.in}); active; ABC ; ph: +919818512600(HOME); gender: male; birthDate: 12-01-1981</p></p><p> <b>Immunization summary:</b><p><b>Id</b>: ImmunizationRecord-example-07</p><p><b>Identifier</b>: 645bb0c3-ff7e-4123-bef5-3852a4784813</p><p>Immunization 1:</p><p><p><b>VaccineCode</b>: COVID-19 antigen vaccine <span>(Details : (http://snomed.info/sct code '1119305005' = 'COVID-19 antigen vaccine')</span></p><p><b>Occurrence</b>: 21-02-2021</p><p><b>Primary Source</b>: true</p><p><b>Lot Number</b>: BSCD12344SS</p></p><p><b>Immunization Recommendation:</b> This is Immunization Recommendation for COVID-19 antigen vaccine to be taken on 22-03-2021. <p><b>Description:</b> Second sequence in protocol</p><p><b>Series:</b>Vaccination series 2</p><p><b>Dose number positive int:</b> 1</p><p><b>Date Criterion:</b>Date vaccine due <span>(Details : (http://loinc.org code '30980-7' = 'Date vaccine due') <b>Value:</b> 22-03-2021</span></p><p><b>Recommended Vaccine:</b> COVID-19 antigen vaccine <span>(Details : (http://snomed.info/sct code '1119305005' = 'COVID-19 antigen vaccine')</span></p><p><b>Forcast Status:</b> Due <span>(Details : (http://terminology.hl7.org/CodeSystem/immunization-recommendation-status code 'due' = 'Due')</span></p><p><b>Supporting Immunization:</b> Immunization/1</p></p></p></div>");

		// Set version-independent identifier for the Composition
		Identifier identifier = composition.getIdentifier();
		identifier.setSystem("https://ndhm.in/phr");
		identifier.setValue("645bb0c3-ff7e-4123-bef5-3852a4784813");

		// Status can be preliminary | final | amended | entered-in-error
		composition.setStatus(CompositionStatus.FINAL);

		// Kind of composition ("Immunization record")
		CodeableConcept type = composition.getType();
		type.addCoding(new Coding("http://snomed.info/sct", "41000179103", "Immunization record"));
		type.setText("Immunization record");

		// Set subject - Who and/or what the composition/Immunization record is about
		composition.setSubject(new Reference().setReference("Patient/Patient-01").setDisplay("ABC"));

		// Set Timestamp
		composition.setDateElement(new DateTimeType("2020-07-09T15:32:26.605+05:30"));

		// Set author - Who and/or what authored the composition/Immunization record
		composition.addAuthor(new Reference().setReference("Practitioner/Practitioner-01").setDisplay("Dr DEF"));

		// Set a Human Readable name/title
		composition.setTitle("Immunization record");

		// Set Custodian - Organization which maintains the composition
		composition.setCustodian(new Reference().setReference("Organization/Organization-01").setDisplay("UVW Hospital"));

		Reference reference1 = new Reference();
		reference1.setReference("Immunization/Immunization-01");
		reference1.setType("Immunization");

		Reference reference2 = new Reference();
		reference2.setReference("ImmunizationRecommendation/ImmunizationRecommendation-01");
		reference2.setType("ImmunizationRecommendation");

		Reference reference3 = new Reference();
		reference3.setReference("DocumentReference/DocumentReference-01");
		reference3.setType("DocumentReference");

		SectionComponent section = new SectionComponent();
		section.setTitle("Immunization record");
		section.setCode(new CodeableConcept(new Coding("http://snomed.info/sct", "41000179103", "Immunization record"))).addEntry(reference1).addEntry(reference2).addEntry(reference3);

		composition.addSection(section);

		return composition;

	}

	public static Bundle populateImmunizationRecordBundle(CareContextData dto) {
		
		dto.getOrganization().setId("AHI101");
		//dto.getReport().setId("diagnosticReport123");
		String compositionId= UUID.randomUUID().toString();

		Bundle ImmunizationRecordBundle = new Bundle();

		// Set logical id of this artifact
		ImmunizationRecordBundle.setId("ImmunizationRecord-example-07");

		// Set metadata about the resource - Version Id, Lastupdated Date, Profile
		Meta meta = ImmunizationRecordBundle.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType("2020-07-09T15:32:26.605+05:30"));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DocumentBundle");

		// Set Confidentiality as defined by affinity domain
		meta.addSecurity(new Coding("http://terminology.hl7.org/CodeSystem/v3-Confidentiality", "V", "very restricted"));

		// Set version-independent identifier for the Composition
		Identifier identifier = ImmunizationRecordBundle.getIdentifier();
		identifier.setSystem("http://hip.in");
		identifier.setValue("305fecc2-4ba2-46cc-9ccd-efa755aff51d");

		// Set Bundle Type
		ImmunizationRecordBundle.setType(BundleType.DOCUMENT);

		// Set Timestamp
		ImmunizationRecordBundle.setTimestampElement(new InstantType(new Date(dto.getCreatedAt())));

		// Add resources entries for bundle with Full URL

		List<BundleEntryComponent> listBundleEntries = ImmunizationRecordBundle.getEntry();

		BundleEntryComponent bundleEntry1 = new BundleEntryComponent();
		bundleEntry1.setFullUrl("Composition/" + compositionId);
		bundleEntry1.setResource(populateImmunizationRecordCompositionResource());

		BundleEntryComponent bundleEntry2 = new BundleEntryComponent();
		bundleEntry2.setFullUrl("Practitioner/" + dto.getDoctor().getId());
		bundleEntry2.setResource(ResourcePopulator.populatePractitionerResource(dto.getDoctor()));

		BundleEntryComponent bundleEntry3 = new BundleEntryComponent();
		bundleEntry3.setFullUrl("Organization/" + dto.getOrganization().getId());
		bundleEntry3.setResource(ResourcePopulator.populateOrganizationResource(dto.getOrganization()));

		BundleEntryComponent bundleEntry4 = new BundleEntryComponent();
		bundleEntry4.setFullUrl("Immunization/Immunization-01");
		bundleEntry4.setResource(ResourcePopulator.populateImmunizationResource(dto));

		BundleEntryComponent bundleEntry7 = new BundleEntryComponent();
		bundleEntry7.setFullUrl("ImmunizationRecommendation/ImmunizationRecommendation-01");
		bundleEntry7.setResource(ResourcePopulator.populateImmunizationRecommendation(dto));

		BundleEntryComponent bundleEntry5 = new BundleEntryComponent();
		bundleEntry5.setFullUrl("Patient/" + dto.getPatient().getPatientReferenceNumber());
		bundleEntry5.setResource(ResourcePopulator.populatePatientResource(dto.getPatient()));

		listBundleEntries.add(bundleEntry1);
		listBundleEntries.add(bundleEntry2);
		listBundleEntries.add(bundleEntry3);
		listBundleEntries.add(bundleEntry4);
		listBundleEntries.add(bundleEntry5);
		listBundleEntries.add(bundleEntry7);
		
        if(dto.getReport().getContents().size()>0) {
			
			for (ReportContent obj : dto.getReport().getContents()) {
				BundleEntryComponent bundleEntry11 = new BundleEntryComponent();
				bundleEntry11.setFullUrl("DocumentReference/" + obj.getId());
				bundleEntry11.setResource(ResourcePopulator.populateDocumentReferenceResource(obj,dto.getPatient()));
				listBundleEntries.add(bundleEntry11);
			}	
		}

		
		return ImmunizationRecordBundle;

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

