package com.hip.feedlistener.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.ahi.fhir.model.request.HipDataReader;
import com.ahi.fhir.model.request.HospitalToHipFhir;
import com.ahi.fhir.model.request.link.NotifyLinkedCareContext;
import com.hip.feedlistener.fhir.writer.HiuDataWriter;
import com.hip.feedlistener.service.FhirService;
import com.hip.feedlistener.service.LinkStatusService;

@RestController
public class CoreController {

	@Autowired
	private FhirService fhirService;
	
	@Autowired
	LinkStatusService linkService;
	
	@Autowired
	private RestTemplate restTemplate;
	
	@Value("${hip_fhir_root_url}")
	private String hipRootUrl;
	
	private static final Logger logger = LoggerFactory.getLogger(CoreController.class);

	@GetMapping({ "", "/" })
	private String home() {
		return "welcome to listner";
	}

	// This end point is called by HIP to read the health data from hospital location
	@PostMapping("/{hipId}/read/data")
	public String readData(@PathVariable String hipId,@RequestBody HipDataReader data) {

		logger.info("Reading data for patient: "+ data.getPatientId());

		this.fhirService.pushDataToHip(hipId,data);
		
		return "success";
	}

	// This end point is called by HIU to write the received health data at specific location 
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
	
	@PostMapping("/testEndpoint")
	public void testHip(@RequestBody String request) {
		logger.info("========Update Linking Status" + request);
		ResponseEntity<String> response = this.restTemplate.postForEntity(hipRootUrl, request,
				String.class);	
	}
	
	
	

	/*@PostMapping("/{hiuId}/{consentId}/{hiType}/{fileName}")
	public ResponseEntity<?> readPatientDataHiu(@PathVariable String hiuId, @PathVariable String consentId,
			@PathVariable String hiType, @PathVariable String fileName, @RequestBody DataPathUrls urlData,
			HttpServletRequest request) {

		System.out.println("Inside download/read file");

		if (!urlData.getIsExpired() && (urlData.getOperation() == AccessMode.STORE)) {
			Resource resource = null;
			try {
				resource = fhirService.loadFileResource(hiuId, consentId, hiType, fileName);
			} catch (Exception e) {
				e.printStackTrace();
			}
			// Try to determine file's content type
			String contentType = null;
			try {
				contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());

			} catch (IOException ex) {
				ex.printStackTrace();
			}

			// Fallback to the default content type if type could not be determined
			if (contentType == null) {
				contentType = "application/octet-stream";
			}
			return ResponseEntity.ok().contentType(MediaType.parseMediaType(contentType))
					.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
					.body(resource);

		} else if (!urlData.getIsExpired() && (urlData.getOperation() == AccessMode.VIEW)) {
			String data = fhirService.readConsentData(hiuId, consentId, hiType, fileName);
			return ResponseEntity.ok(data);
		}

		return ResponseEntity
				.ok("Consent has been expired for passed Consent ID. Please initiate the Consent Request.");
	}*/
}
