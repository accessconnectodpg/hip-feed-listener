package com.hip.feedlistener.model;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CareContextData {

	private String id;
	private String visitId;
	private String hiType;
	private String contextId;
	private String title;
	private Pasient pasient;
	private Doctor doctor;
	private Organization organization;
	private Long createdAt;
	private Reports report;
	 
	

}
