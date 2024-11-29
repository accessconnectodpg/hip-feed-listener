package com.hip.feedlistener.fhir.ddh;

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
import com.ahi.fhir.model.integrator.LineItemInvoice;
import com.ahi.fhir.model.integrator.ReportContent;

public class InvoiceRecordDDHParser {
	
	static String compUUID = null;
	static String fullUrl = "urn:uuid:";
	
	static String medicationId1 = UUID.randomUUID().toString();
	static String medicationId2 = UUID.randomUUID().toString();
	static String medicationId3 = UUID.randomUUID().toString();
	static String invoiceId = UUID.randomUUID().toString();
	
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
	        patientEntry.setResource(DDHResourcePopulator.populatePatientResource(dto.getPatient()));
	        
	        BundleEntryComponent practitionerEntry = new BundleEntryComponent();
	        practitionerEntry.setFullUrl(fullUrl + dto.getDoctor().getId());
	        practitionerEntry.setResource(DDHResourcePopulator.populatePractitionerResource(dto.getDoctor()));

	        BundleEntryComponent organizationEntry = new BundleEntryComponent();
	        organizationEntry.setFullUrl(fullUrl + dto.getOrganization().getId());
	        organizationEntry.setResource(DDHResourcePopulator.populateOrganizationResource(dto.getOrganization()));

	        bundleEntries.add(compositionEntry);
	        bundleEntries.add(patientEntry);
	        bundleEntries.add(practitionerEntry);
	        bundleEntries.add(organizationEntry);
	        
	        
	        // Add Invoice Entries
	        if (Objects.nonNull(dto.getInvoiceRecord())) {
	                BundleEntryComponent invoiceEntry = new BundleEntryComponent();
	                invoiceEntry.setFullUrl(fullUrl + invoiceId);
	                invoiceEntry.setResource(DDHResourcePopulator.populateInvoiceResource(dto.getInvoiceRecord(),invoiceId));
	                bundleEntries.add(invoiceEntry);
	            
	        }
	        
	        // Add ChargeItem entries from LineItemInvoice
	        if (dto.getInvoiceRecord() != null && dto.getInvoiceRecord().getLineItems() != null) {
	            int index = 0;
	            for (LineItemInvoice lineItem : dto.getInvoiceRecord().getLineItems()) {
	                if (lineItem.getChargeItem() != null) {
	                    BundleEntryComponent chargeItemEntry = new BundleEntryComponent();
	                    
	                    chargeItemEntry.setFullUrl(fullUrl + lineItem.getChargeItem().getChargeItemFullUrl());
	                    
	                    // Assign specific medicationId based on index
	                    if (index == 0) {
	                        lineItem.getChargeItem().setChargeItemReference(medicationId1);
	                    } else if (index == 1) {
	                        lineItem.getChargeItem().setChargeItemReference(medicationId2);
	                    } else if (index == 2) {
	                        lineItem.getChargeItem().setChargeItemReference(medicationId3);
	                    } else {
	                        // For items beyond the 3rd, you can assign a default or other logic
	                       
	                    }
	                    
	                    chargeItemEntry.setResource(
	                        DDHResourcePopulator.populateChargeItemResource(
	                            lineItem.getChargeItem(),
	                            dto.getInvoiceRecord().getSubjectId(),
	                            dto.getInvoiceRecord().getPerformerId()
	                        )
	                    );
	                    bundleEntries.add(chargeItemEntry);
	                    index++;
	                }
	            }
	        }

	        
	        if (Objects.nonNull(dto.getPrescriptions()) && dto.getPrescriptions().size() > 0 && dto.getPrescriptions().get(0) != null) {
				BundleEntryComponent bundleEntry12 = new BundleEntryComponent();
				bundleEntry12.setFullUrl(fullUrl + medicationId1);
				bundleEntry12.setResource(
						DDHResourcePopulator.populateMedicationResource(dto.getPrescriptions().get(0), medicationId1));
				bundleEntries.add(bundleEntry12);
			}

			if (Objects.nonNull(dto.getPrescriptions()) && dto.getPrescriptions().size() > 1 && dto.getPrescriptions().get(1) != null) {
				BundleEntryComponent bundleEntry13 = new BundleEntryComponent();
				bundleEntry13.setFullUrl(fullUrl + medicationId2);
				bundleEntry13.setResource(
						DDHResourcePopulator.populateMedicationResource(dto.getPrescriptions().get(1), medicationId2));
				bundleEntries.add(bundleEntry13);
			}
			if (Objects.nonNull(dto.getPrescriptions()) && dto.getPrescriptions().size() > 2 && dto.getPrescriptions().get(2) != null) {
				BundleEntryComponent bundleEntry14 = new BundleEntryComponent();
				bundleEntry14.setFullUrl(fullUrl + medicationId3);
				bundleEntry14.setResource(
						DDHResourcePopulator.populateMedicationResource(dto.getPrescriptions().get(2), medicationId3));
				bundleEntries.add(bundleEntry14);

			}
			
			/*if (Objects.nonNull(dto.getReport().getContents())) {
				if (dto.getReport().getContents().size() > 0) {
					for (ReportContent obj : dto.getReport().getContents()) {
						BundleEntryComponent bundleEntry = new BundleEntryComponent();
						bundleEntry.setFullUrl(fullUrl + obj.getId());
						bundleEntry
								.setResource(DDHResourcePopulator.populateDocumentReferenceResource(obj, dto.getPatient()));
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
        composition.setTitle("Pharmacy Invoice Record");
        composition.setCustodian(new Reference().setReference(fullUrl + dto.getOrganization().getId()));

        // Sections for Invoice references
        List<SectionComponent> sectionList = new ArrayList<SectionComponent>();
        
        if (Objects.nonNull(dto.getInvoiceRecord())) {
    		SectionComponent section = new SectionComponent();
    		section.setTitle("Pharmacy Invoice Details");
    		section.setCode(new CodeableConcept(new Coding("http://terminology.hl7.org/CodeSystem/v3-ActCode", "INVOICE", "Invoice")));
    		section.addEntry(new Reference().setReference(fullUrl +invoiceId).setType("Invoice"));
    		sectionList.add(section);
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
