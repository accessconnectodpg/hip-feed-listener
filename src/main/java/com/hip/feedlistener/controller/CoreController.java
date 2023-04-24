package com.hip.feedlistener.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CoreController {
	
	@GetMapping({"","/"})
	private String home() {
		return "welcome to listner";
	}

}
