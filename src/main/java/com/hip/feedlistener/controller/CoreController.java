package com.hip.feedlistener.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ahi.fhir.enums.AccessMode;
import com.ahi.fhir.model.DataPathUrls;
import com.ahi.fhir.model.request.HipDataReader;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import com.google.common.net.HttpHeaders;

import com.hip.feedlistener.fhir.writer.HiuDataWriter;
import com.hip.feedlistener.service.FhirService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class CoreController {

	@Autowired
	private FhirService fhirService;

	@GetMapping({ "", "/" })
	private String home() {
		return "welcome to listner";
	}

	@PostMapping("/${HIP_ID}/read/data")
	public String readData(@RequestBody HipDataReader data) {

		System.out.println(data);

		this.fhirService.pushDataToHip(data);
		return "success";
	}

	@PostMapping("/{hiuId}/write/data")
	public String writeData(@PathVariable String hiuId, @RequestBody HiuDataWriter data) {

		System.out.println(data);

		this.fhirService.pushDataToHiu(data);
		return "success";
	}

	@GetMapping("/{hiuId}/consent/{consetnId}/hiType/{hiType}/{fileName}")
	public String readConsent(@PathVariable String hiuId, @PathVariable String consetnId, @PathVariable String hiType,
			@PathVariable String fileName) {

		return this.fhirService.readConsentData(hiuId, consetnId, hiType, fileName);

	}

	@PostMapping("/{hiuId}/{consentId}/{hiType}/{fileName}")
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
	}
}
