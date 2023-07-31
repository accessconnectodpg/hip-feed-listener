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
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Composition;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.Meta;
import org.hl7.fhir.r4.model.Narrative;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.Bundle.BundleEntryComponent;
import org.hl7.fhir.r4.model.Bundle.BundleType;
import org.hl7.fhir.r4.model.Composition.CompositionStatus;
import org.hl7.fhir.r4.model.Composition.SectionComponent;
import org.hl7.fhir.r4.model.Narrative.NarrativeStatus;

import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.integrator.ReportContent;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.support.DefaultProfileValidationSupport;
import ca.uhn.fhir.parser.DataFormatException;
import ca.uhn.fhir.parser.IParser;
import ca.uhn.fhir.validation.FhirValidator;
import ca.uhn.fhir.validation.SingleValidationMessage;
import ca.uhn.fhir.validation.ValidationResult;

public class HealthDocumentRecordParser {

	// The FHIR context is the central starting point for the use of the HAPI FHIR
	// API
	// It should be created once, and then used as a factory for various other types
	// of objects (parsers, clients, etc.)
	static FhirContext ctx = FhirContext.forR4();
	static FhirInstanceValidator instanceValidator;
	static FhirValidator validator;

	/*public static void main(String[] args) throws DataFormatException,IOException {
	public void main(String[] args) throws DataFormatException,IOException {

		// Initialize validation support and loads all required profiles
		init();

		Bundle populateHealthDocumentRecordBundle = populateHealthDocumentRecordBundle();

		if (validate(populateHealthDocumentRecordBundle)) {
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
			String serializeBundle = parser.encodeResourceToString(populateHealthDocumentRecordBundle);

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

	static Composition populateHealthDocumentRecordCompositionResource(CareContextData dto, String compositionId) {
		Composition composition = new Composition();

		// Set logical id of this artifact
		composition.setId(compositionId);

		// Set metadata about the resource - Version Id, Lastupdated Date, Profile
		Meta meta = composition.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType(new Date(dto.getCreatedAt())));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/HealthDocumentRecord");

		// Set language of the resource content
		composition.setLanguage("en-IN");

		// Plain text representation of the concept
		Narrative text = composition.getText();
		text.setStatus(NarrativeStatus.GENERATED);
		text.setDivAsString("<div xmlns=\"http://www.w3.org/1999/xhtml\"><h4>Narrative with Details</h4></div>");

		// Set version-independent identifier for the Composition
		Identifier identifier = composition.getIdentifier();
		identifier.setSystem("https://ndhm.in/phr");
		identifier.setValue(compositionId);

		// Status can be preliminary | final | amended | entered-in-error
		composition.setStatus(CompositionStatus.FINAL);

		// Kind of composition ("HealthDocument record")
		CodeableConcept type = composition.getType();
		type.addCoding(new Coding("http://snomed.info/sct", "419891008", "Record artifact"));
		type.setText("Record artifact");

		// Set subject - Who and/or what the composition/HealthDocument record is about
		composition.setSubject(new Reference().setReference("Patient/" + dto.getPatient().getPatientReferenceNumber())
				.setDisplay(dto.getPatient().getPatientReferenceNumber()));

		// Set Timestamp
		composition.setDateElement(new DateTimeType(new Date(dto.getCreatedAt())));

		// Set author - Who and/or what authored the composition/HealthDocument record
		composition.addAuthor(new Reference().setReference("Practitioner/" + dto.getDoctor().getId())
				.setDisplay(dto.getDoctor().getFullName()));
		
		// Set a Human Readable name/title
		composition.setTitle("Health Document");
		
		SectionComponent section = new SectionComponent();
		
		
		if(dto.getReport().getContents().size()>0) {
			for (ReportContent obj : dto.getReport().getContents()) {
				Reference reference3 = new Reference();
				reference3.setReference("DocumentReference/" + obj.getId());
				reference3.setType("DocumentReference");
				section.setTitle("Document Reference");
				//section.setTitle("HeathDocument record");
				section.addEntry(reference3);
				
			}
		}

		composition.addSection(section);

		return composition;

	}
	
	

	public static Bundle populateHealthDocumentRecordBundle(CareContextData dto) {
		
		dto.getOrganization().setId("AHI101");
		//dto.getReport().setId("diagnosticReport123");
		String compositionId= UUID.randomUUID().toString();

		Bundle HealthDocumentRecordBundle = new Bundle();

		// Set logical id of this artifact
		HealthDocumentRecordBundle.setId(dto.getId());

		// Set metadata about the resource - Version Id, Lastupdated Date, Profile
		Meta meta = HealthDocumentRecordBundle.getMeta();
		meta.setVersionId("1");
		meta.setLastUpdatedElement(new InstantType("2020-07-09T15:32:26.605+05:30"));
		meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DocumentBundle");

		// Set Confidentiality as defined by affinity domain
		meta.addSecurity(new Coding("http://terminology.hl7.org/CodeSystem/v3-Confidentiality", "V", "very restricted"));

		// Set version-independent identifier for the Composition
		Identifier identifier = HealthDocumentRecordBundle.getIdentifier();
		identifier.setSystem("http://hip.in");
		identifier.setValue(dto.getId());

		// Set Bundle Type
		HealthDocumentRecordBundle.setType(BundleType.DOCUMENT);

		// Set Timestamp
		HealthDocumentRecordBundle.setTimestampElement(new InstantType(new Date(dto.getCreatedAt())));

		// Add resources entries for bundle with Full URL

		List<BundleEntryComponent> listBundleEntries = HealthDocumentRecordBundle.getEntry();

		BundleEntryComponent bundleEntry1 = new BundleEntryComponent();
		bundleEntry1.setFullUrl("Composition/" + compositionId);
		bundleEntry1.setResource(populateHealthDocumentRecordCompositionResource(dto,compositionId));
		
		BundleEntryComponent bundleEntry2 = new BundleEntryComponent();
		bundleEntry2.setFullUrl("Practitioner/" + dto.getDoctor().getId());
		bundleEntry2.setResource(ResourcePopulator.populatePractitionerResource(dto.getDoctor()));

		BundleEntryComponent bundleEntry3 = new BundleEntryComponent();
		bundleEntry3.setFullUrl("Patient/" + dto.getPatient().getPatientReferenceNumber());
		bundleEntry3.setResource(ResourcePopulator.populatePatientResource(dto.getPatient()));

		listBundleEntries.add(bundleEntry1);
		listBundleEntries.add(bundleEntry2);
		listBundleEntries.add(bundleEntry3);
		
		 if(dto.getReport().getContents().size()>0) {
				
				for (ReportContent obj : dto.getReport().getContents()) {
					BundleEntryComponent bundleEntry11 = new BundleEntryComponent();
					bundleEntry11.setFullUrl("DocumentReference/" + obj.getId());
					bundleEntry11.setResource(ResourcePopulator.populateDocumentReferenceResource(obj,dto.getPatient()));
					listBundleEntries.add(bundleEntry11);
				}	
			}
		
		return HealthDocumentRecordBundle;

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
		String[] fileList = new File("<path for folder where all profiles are copied>").list(new WildcardFileFilter("*.xml"));
		for (String file : fileList) {
			// Parse All Profiles and add to prepopulated support
			sd = parser.parseResource(StructureDefinition.class, new FileReader("<path for folder where all profiles are copied>" + file));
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
