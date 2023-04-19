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
public class ResourceData {
	private String id;
	private String type;
	private Boolean status;
	private String title;
	private String code;
	private String system;
	private ReportContent content;
	
	

}
