package com.hip.feedlistener.model;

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
public class CareContextData {

	private String id;
	private String visitId;
	private String hiType;
	private String contextId;
	private String title;
	private PatientData patient;
	private Doctor doctor;
	private OrganizationData organization;
	private Long createdAt;
	private Reports report;
	 
	

}
