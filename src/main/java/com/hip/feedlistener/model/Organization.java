package com.hip.feedlistener.model;

import java.util.List;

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
public class Organization {
	
	private String id;
	private String name;
	private List<Telecom> telecoms;
	private Address address;
	

}
