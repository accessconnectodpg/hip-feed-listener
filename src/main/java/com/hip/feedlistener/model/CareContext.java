package com.hip.feedlistener.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CareContext {

	private String Display;
	private String ReferenceNumber;

}
