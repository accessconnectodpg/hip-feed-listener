package com.hip.feedlistener.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;


@Configuration
@EnableWebSecurity
public class WebSecurityConfig {
	
	@Autowired
	private JwtRequestFilter jwtRequestFilter;
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
	    return http.csrf().disable()
	            .authorizeHttpRequests()
	                .requestMatchers("/ws/**").permitAll() // Adjusted to use antMatchers
	                .anyRequest().authenticated()
	                .and()
	                .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class)
	                .cors().configurationSource(request -> {
	        			CorsConfiguration cors = new CorsConfiguration();
	        				cors.applyPermitDefaultValues();
	        				cors.setAllowedMethods(List.of("GET","POST", "PUT", "DELETE", "OPTIONS"));
	        				cors.setAllowCredentials(true);
	        				String originHeader = request.getHeader("Origin");
	        	            cors.addAllowedOriginPattern(originHeader);
	        				return cors;
	        		}).and()//cors(Customizer.withDefaults())
	            
	            .build();
	}

}
