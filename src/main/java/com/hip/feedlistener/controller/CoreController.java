package com.hip.feedlistener.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ahi.fhir.model.request.HipDataReader;
import com.hip.feedlistener.fhir.writer.HiuDataWriter;
import com.hip.feedlistener.service.FhirService;

@RestController
public class CoreController {
	
	@Autowired
	private FhirService fhirService; 
	
	@GetMapping({"","/"})
	private String home() {
		return "welcome to listner";
	}
	
	@PostMapping("/${HIP_ID}/read/data")
	public String readData(@RequestBody HipDataReader data) {
		
		System.out.println(data);
		
		this.fhirService.pushDataToHip(data);
		return "success";
	}

	@PostMapping("/${HIU_ID}/write/data")
	public String writeData(@RequestBody HiuDataWriter data) {
		
		System.out.println(data);
		
		this.fhirService.pushDataToHiu(data);
		return "success";
	}
}
