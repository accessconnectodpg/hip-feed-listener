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
public class Address {
	private String line;
	private String city;
	private String state;
	private String postalCode;
	private String country;
	
	

}
