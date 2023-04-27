package com.hip.feedlistener.fhir.writer;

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
public class HiuDataWriter {
	
private String hiuId;
	
	private String consentId;
	
	private String hiType;
    
	private String FileName;
	
	private String decryptedData;

}
