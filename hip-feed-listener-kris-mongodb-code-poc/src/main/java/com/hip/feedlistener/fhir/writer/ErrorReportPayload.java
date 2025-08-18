package com.hip.feedlistener.fhir.writer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorReportPayload {
	
	private String errorId;
    private String requestId;
    private String message;
    private String timestamp;
    private String path;
    private String facilityId;

}
