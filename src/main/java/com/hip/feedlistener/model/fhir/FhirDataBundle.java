package com.hip.feedlistener.model.fhir;

import org.hl7.fhir.r4.model.Bundle;

import com.hip.feedlistener.model.CareContextData;
import com.hip.feedlistener.model.Doctor;
import com.hip.feedlistener.model.OrganizationData;
import com.hip.feedlistener.model.PatientData;
import com.hip.feedlistener.model.Reports;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Data
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class FhirDataBundle {
	
	private String visitId;
	private String hiType;
	private String contextId;
	private PatientData patientData;
	private Object fhirBundle;

}
