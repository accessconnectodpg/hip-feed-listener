package com.hip.feedlistener.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class PatientData {
	private String patientId;
	private String givenName;
	private String middleName;
	private String familyName;
	private String gender;
	private String healthId;
	private String patientReferenceNumber;
	private String phoneNumber;
	private Long birthDate;
	
	public String getFullName() {
		return String.format("%s %s %s",this.givenName,this.middleName,  this.familyName);
	}

}
