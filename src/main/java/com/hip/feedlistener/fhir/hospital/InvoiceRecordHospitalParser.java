package com.hip.feedlistener.fhir.hospital;

import java.util.ArrayList;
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
import org.hl7.fhir.r4.model.Composition.SectionComponent;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.Meta;
import org.hl7.fhir.r4.model.Narrative;
import org.hl7.fhir.r4.model.Narrative.NarrativeStatus;
import org.hl7.fhir.r4.model.Reference;

import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.integrator.DiagnosticReportDTO;
import com.ahi.fhir.model.integrator.InvoiceRecordDTO;
import com.ahi.fhir.model.integrator.LineItemInvoice;
import com.ahi.fhir.model.integrator.ObservationDTO;
import com.ahi.fhir.model.integrator.PrescriptionDTO;
import com.ahi.fhir.model.integrator.ProcedureDTO;
import com.ahi.fhir.model.integrator.ReportContent;
import com.hip.feedlistener.fhir.ddh.DDHResourcePopulator;

public class InvoiceRecordHospitalParser {
	
	static String compUUID = null;
	static String fullUrl = "urn:uuid:";
	
	static String medicationId1 = UUID.randomUUID().toString();
	static String medicationId2 = UUID.randomUUID().toString();
	static String medicationId3 = UUID.randomUUID().toString();
	static String invoiceId = UUID.randomUUID().toString();
	
	static List<String> medicationIds = new ArrayList<>();
	
	public static Bundle populateInvoiceRecordBundle(CareContextData dto) {
		
		Bundle invoiceBundle = new Bundle();
		invoiceBundle.setId(dto.getVisitId());
		
		 Meta meta = invoiceBundle.getMeta();
	     meta.setVersionId("7");
	     meta.setLastUpdatedElement(new InstantType(dto.getCreatedAt()));
	     meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/DocumentBundle");

	     Identifier identifier = invoiceBundle.getIdentifier();
	     identifier.setValue(dto.getId());
	     identifier.setSystem("http://hip.in");
		
	     invoiceBundle.setType(BundleType.DOCUMENT);
	        invoiceBundle.setTimestampElement(new InstantType(dto.getCreatedAt()));

	        List<BundleEntryComponent> bundleEntries = invoiceBundle.getEntry();

	        // Add basic resources like Composition, Patient, Practitioner, Organization
	        BundleEntryComponent compositionEntry = new BundleEntryComponent();
	        compUUID = UUID.randomUUID().toString();
	        compositionEntry.setFullUrl(fullUrl +compUUID );
	        compositionEntry.setResource(populateInvoiceCompositionResource(dto));
	        
	        BundleEntryComponent patientEntry = new BundleEntryComponent();
	        patientEntry.setFullUrl(fullUrl +dto.getPatient().getPatientReferenceNumber());
	        patientEntry.setResource(HospitalResourcePopulator.populatePatientResource(dto.getPatient()));
	        
	        BundleEntryComponent practitionerEntry = new BundleEntryComponent();
	        practitionerEntry.setFullUrl(fullUrl + dto.getDoctor().getId());
	        practitionerEntry.setResource(HospitalResourcePopulator.populatePractitionerResource(dto.getDoctor()));

	        BundleEntryComponent organizationEntry = new BundleEntryComponent();
	        organizationEntry.setFullUrl(fullUrl + dto.getOrganization().getId());
	        organizationEntry.setResource(HospitalResourcePopulator.populateOrganizationResource(dto.getOrganization()));
	        
	        BundleEntryComponent bundleEntry5 = new BundleEntryComponent();
			bundleEntry5.setFullUrl(fullUrl + dto.getVisitId());
			bundleEntry5.setResource(DDHResourcePopulator.populateEncounterResource(dto));


	        bundleEntries.add(compositionEntry);
	        bundleEntries.add(patientEntry);
	        bundleEntries.add(practitionerEntry);
	        bundleEntries.add(organizationEntry);
	        bundleEntries.add(bundleEntry5);
	        
	        
	        for( InvoiceRecordDTO records :dto.getInvoiceRecord()   ) {
		        if (Objects.nonNull(dto.getInvoiceRecord())) {
		                BundleEntryComponent invoiceEntry = new BundleEntryComponent();
		                invoiceEntry.setFullUrl(fullUrl + records.getId());
		                invoiceEntry.setResource(HospitalResourcePopulator.populateInvoiceResource(records,records.getId()));
		                bundleEntries.add(invoiceEntry);
		            
		        }
		        
		        // Add ChargeItem entries from LineItemInvoice
		        if (records != null && records.getLineItems() != null) {
		            for (LineItemInvoice lineItem : records.getLineItems()) {
		                if (lineItem.getChargeItem() != null) {
		                    BundleEntryComponent chargeItemEntry = new BundleEntryComponent();
		                    
		                    chargeItemEntry.setFullUrl(fullUrl + lineItem.getChargeItem().getChargeItemFullUrl());	                    
		                    chargeItemEntry.setResource(
		                    		HospitalResourcePopulator.populateChargeItemResource(
		                            lineItem.getChargeItem(),
		                            records.getSubjectId(),
		                            records.getPerformerId()
		                        )
		                    );
		                    bundleEntries.add(chargeItemEntry);
		                }
		            }
		        }
		        }

		        
		        if (Objects.nonNull(dto.getDiagnosticReports())) {
					if (dto.getDiagnosticReports().size() > 0) {
						for (DiagnosticReportDTO obj : dto.getDiagnosticReports()) {
							BundleEntryComponent bundleEntry = new BundleEntryComponent();
							bundleEntry.setFullUrl(fullUrl + obj.getId());
							bundleEntry.setResource(HospitalResourcePopulator.populateDiagonosticReportResource(obj));
							bundleEntries.add(bundleEntry);
						}
					}
				}
				
		        if (Objects.nonNull(dto.getPrescriptions())) {
					if (dto.getPrescriptions().size() > 0) {
						for (PrescriptionDTO obj : dto.getPrescriptions()) {
							BundleEntryComponent bundleEntry = new BundleEntryComponent();
							bundleEntry.setFullUrl(fullUrl + obj.getId());
							bundleEntry.setResource(HospitalResourcePopulator.populateMedicationRequestResource(obj));
							bundleEntries.add(bundleEntry);
						}
					}
				}
		        
		        if (Objects.nonNull(dto.getProcedures())) {
					if (dto.getProcedures().size() > 0) {
						for (ProcedureDTO obj : dto.getProcedures()) {
							BundleEntryComponent bundleEntry = new BundleEntryComponent();
							bundleEntry.setFullUrl(fullUrl + obj.getId());
							bundleEntry.setResource(HospitalResourcePopulator.populateProcedureResource(obj,obj.getId()));
							bundleEntries.add(bundleEntry);
						}
					}
				}
			
			
			/*if (Objects.nonNull(dto.getReport().getContents())) {
				if (dto.getReport().getContents().size() > 0) {
					for (ReportContent obj : dto.getReport().getContents()) {
						BundleEntryComponent bundleEntry = new BundleEntryComponent();
						bundleEntry.setFullUrl(fullUrl + obj.getId());
						bundleEntry
								.setResource(HospitalResourcePopulator.populateDocumentReferenceResource(obj, dto.getPatient()));
						bundleEntries.add(bundleEntry);
					}
				}
			}*/


	     
	     return invoiceBundle;
		
	}
	
	
	// Populate Composition for Invoice
    static Composition populateInvoiceCompositionResource(final CareContextData dto) {
        Composition composition = new Composition();

        // Set Composition metadata and ID
        composition.setId(compUUID);
        Meta meta = composition.getMeta();
        meta.setVersionId("1");
        meta.setLastUpdatedElement(new InstantType(dto.getCreatedAt()));
        meta.addProfile("https://nrces.in/ndhm/fhir/r4/StructureDefinition/InvoiceRecord");

        composition.setLanguage("en-IN");
    
        // Plain text representation of the concept
     	Narrative text = composition.getText();
     	text.setStatus((NarrativeStatus.GENERATED));
        
        Identifier identifier = composition.getIdentifier();
        identifier.setSystem("https://ndhm.in/phr");
        identifier.setValue(dto.getId());
        composition.setStatus(CompositionStatus.FINAL);
        
     // Set type as "Invoice"
        CodeableConcept type = new CodeableConcept();
        type.addCoding(new Coding("http://terminology.hl7.org/CodeSystem/v3-ActCode", "INVOICE", "Invoice"));
        type.setText("Invoice Record");
        composition.setType(type);

        // Set subject, author, and custodian
        composition.setSubject(new Reference().setReference(fullUrl + dto.getPatient().getPatientReferenceNumber())
				.setDisplay("Patient"));
        composition.setDateElement(new DateTimeType(dto.getCreatedAt()));
        composition.addAuthor(new Reference().setReference(fullUrl + dto.getDoctor().getId()));
        composition.setTitle("Invoice Record");
        composition.setCustodian(new Reference().setReference(fullUrl + dto.getOrganization().getId()));

        // Sections for Invoice references
        List<SectionComponent> sectionList = new ArrayList<SectionComponent>();
        for( InvoiceRecordDTO records :dto.getInvoiceRecord()   ) {
            if (Objects.nonNull(dto.getInvoiceRecord())) {
        		SectionComponent section = new SectionComponent();
        		section.setTitle("Invoice Details");
        		section.setCode(new CodeableConcept(new Coding("http://terminology.hl7.org/CodeSystem/v3-ActCode", "INVOICE", "Invoice")));
        		section.addEntry(new Reference().setReference(fullUrl +records.getId()).setType("Invoice"));
        		sectionList.add(section);
        	}
            }
            
        
        
       /* if (Objects.nonNull(dto.getReport().getContents())) {
			if (dto.getReport().getContents().size() > 0) {
				for (ReportContent obj : dto.getReport().getContents()) {
					SectionComponent section = new SectionComponent();
					section.setTitle("Document Reference");
					section.setCode(
							new CodeableConcept(new Coding("http://terminology.hl7.org/CodeSystem/v3-ActCode", "INVOICE", "Invoice")))
							.addEntry(new Reference().setReference(fullUrl + obj.getId()));
					sectionList.add(section);
				}
			}
		}*/

      
        composition.setSection(sectionList);
        return composition;


    }
}
