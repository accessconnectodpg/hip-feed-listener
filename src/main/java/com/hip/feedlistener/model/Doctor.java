package com.hip.feedlistener.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Doctor extends GlobleName {
	private String id;
	private String systemUrl;

}
