package com.hip.feedlistener.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Pasient {
	private String patientId;
	private String givenName;
	private String middleName;
	private String familyName;
	private String gender;
	private String healthId;
	private String patientReferenceNumber;
	private String phoneNumber;
	private Long birthDate;

}
