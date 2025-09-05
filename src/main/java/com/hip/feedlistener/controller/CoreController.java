package com.hip.feedlistener.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ahi.fhir.model.request.HipDataReader;
import com.ahi.fhir.model.request.link.NotifyLinkedCareContext;
import com.hip.feedlistener.fhir.writer.ErrorReportPayload;
import com.hip.feedlistener.fhir.writer.HiuDataWriter;
import com.hip.feedlistener.service.FhirService;
import com.hip.feedlistener.service.LinkStatusService;

import reactor.core.publisher.Mono;

@RestController
public class CoreController {

	@Autowired
	private FhirService fhirService;
	
	@Autowired
	LinkStatusService linkService;
	
	private static final Logger logger = LoggerFactory.getLogger(CoreController.class);

	@GetMapping({ "", "/" })
	private String home() {
		return "welcome to listner";
	}

	//Called by HIP to read FHIR
	@PostMapping("/{hipId}/read/data")
	public String readData(@PathVariable String hipId,@RequestBody HipDataReader data) {

		logger.info("HIP ID :"+hipId+"Reading data for patient: "+ data.getPatientId());

		this.fhirService.pushDataToHip(hipId,data);
		
		return "success";
	}

	//Called by HIU to write the recieved data
	@PostMapping("/{hiuId}/write/data")
	public String writeData(@PathVariable String hiuId, @RequestBody HiuDataWriter data) {
		
		logger.info("Writing data for cosnentId for HIU-Id "+ data.getConsentId() + hiuId);
		
		this.fhirService.pushDataToHiu(data);
		
		return "success";
	}

	//This end point is called by HIU to view/store the request data 
	@GetMapping("/{hiuId}/{consentId}/{hiType}/{fileName}")
	public String readConsent(@PathVariable String hiuId, @PathVariable String consentId, @PathVariable String hiType,
			@PathVariable String fileName) {
    logger.info("Reading Consent Data from hospital location");
		return this.fhirService.readConsentData(hiuId, consentId, hiType, fileName);

	}

	
	@PostMapping("/notifyLinkedCareContexts")
	public void updateLinkStatus(@RequestBody NotifyLinkedCareContext request) {
		logger.info("========Update Linking Status" + request.toString());
		//return ResponseEntity.ok(this.linkService.updateLinkStatus(request));
		this.linkService.updateLinkStatus(request);
	}
	
	@PostMapping("/integrator/async/error")
	public void updateLinkStatus(@RequestBody ErrorReportPayload payload) {
		logger.info("========Error API called" + payload.toString());
	}

}
