package com.hip.feedlistener.fhir.ddh;

import org.hl7.fhir.r4.model.Bundle;

import com.ahi.fhir.model.integrator.CareContextData;

public class InvoiceRecordDDHParser {
	
	static String compUUID = null;
	static String fullUrl = "urn:uuid:";
	
	public static Bundle populateInvoiceRecordBundle(CareContextData dto) {
		
		Bundle invoiceRecordBundle = new Bundle();
		
		return invoiceRecordBundle;
		
	}

}
