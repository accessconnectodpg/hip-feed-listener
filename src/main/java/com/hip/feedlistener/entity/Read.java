package com.hip.feedlistener.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.ahi.fhir.enums.HIType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Document
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Read {
	
	@Id
	private String id;
	
	private String abhaAddress;
	
	private String visitId;
	
	private String facilityId;
	
	private String fhirBundle;
	
	private HIType hiType;

}
