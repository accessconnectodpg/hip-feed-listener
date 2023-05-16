package com.hip.feedlistener.service;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import com.ahi.fhir.enums.Gender;
import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.request.CareContextIndex;
import com.ahi.fhir.model.request.HospitalToHipFhir;

import reactor.core.publisher.Mono;

@Service
public class CareContextService {

	@Value("${HIP_ID}")
	private String HIP_ID;
	
	@Value("${ahi_rootUrl}")
	private String ahiRootUrl;
	
	@Autowired
	private RestTemplate restTemplate;
	

	private WebClient client = WebClient.create("http://localhost:9002");
	
	public void indexCareContext(CareContextData data) {

		CareContextIndex entity = CareContextIndex.builder().hipId(HIP_ID).abhaId(data.getPatient().getPatientId())
				.abhaNumber(data.getPatient().getAbhaNumber())
				.patientReferenceNumber(data.getPatient().getPatientReferenceNumber())
				.careContextReferenceNumber(data.getVisitId()).careContextDisplay(data.getTitle())
				.patientFirstName(data.getPatient().getGivenName()).patientMiddleName(data.getPatient().getMiddleName())
				.patientLastName(data.getPatient().getFamilyName()).birthDate(data.getPatient().getBirthDate())
				.gender(Gender.valueOf(data.getPatient().getGender()))
				.patientMobileNumber(data.getPatient().getPhoneNumber()).build();

		this.indexCareContextRest(entity);

	}
	
	private void indexCareContextRest(CareContextIndex request) {

		String url = ahiRootUrl + "/wrapper/hip/index/careContext";
		try {
			System.out.println(url);
			HttpHeaders headers = new HttpHeaders();
			headers.add("X-HIP-ID", "1234");
			headers.add("Content-Type", "application/json");
			HttpEntity<CareContextIndex> entity = new HttpEntity<>(request, headers);

			this.restTemplate.postForEntity(url, entity,String.class);

			System.out.println("====Web hook called====");
			//System.out.println(response.getBody());
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();

		}
		
	}

	private Mono<HttpStatusCode> indexCareContextRestWebflux(CareContextIndex request) {
		Mono<CareContextIndex> userMono = Mono.just(request);
		return client.post().uri("/wrapper/hip/index/careContext").contentType(MediaType.APPLICATION_JSON)
				.headers(httpHeaders -> {
				//	httpHeaders.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
					httpHeaders.add("X-HIP-ID", HIP_ID);
				}).body(userMono, CareContextIndex.class).exchange().map(response -> response.statusCode())
				.log("Care Context Date indexed with : " + request.getCareContextReferenceNumber());

	}

}
