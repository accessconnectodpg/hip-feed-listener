package com.hip.feedlistener.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter  
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class JwtTokenResponse {
	
	private String jwttoken;
	private String refreshToken;
	private Object roles;
	
	
}
