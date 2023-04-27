package com.hip.feedlistener.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.ahi.fhir.model.request.FhirDataBundle;
import com.ahi.fhir.model.request.HipDataReader;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

@Service
public class FhirService {

	@Value("${fhir_root_path}")
	private String rootPath;
	
	@Value("${hip_fhir_root_url}")
	private String hipRootUrl;
	
	@Autowired
	private RestTemplate  restTemplate;

	public void pushDataToHip(HipDataReader request) {

		for (String careContextId : request.getCareContexts()) {
			for (String hiType : request.getHiTypes()) {

				String pathString = rootPath + "/" + request.getPatientId() + "/" + careContextId + "/" + hiType+"/"+careContextId + ".json";
				//Path filePath = Paths.get("src/main/resources/jsonfiles/MAXNCC1543DischargeSummaryDoc20190419.json");
				Path filePath = Paths.get(pathString);

				Stream<String> lines;
				try {
					lines = Files.lines(filePath);
					String content = lines.collect(Collectors.joining());

					Gson gson = new GsonBuilder().create();

					FhirDataBundle bundle = gson.fromJson(content, FhirDataBundle.class);
					// JsonElement el = JsonParser.parseString(content);
					// content = gson.toJson(el);
					publishDataToHip(request.getTransactionId(),careContextId ,bundle.getFhirBundle());
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}

			}

		}

	}
	
	private void publishDataToHip(String transactionId, String  careContextId,String fhirData) {
		String url = hipRootUrl + "/" + transactionId +"/" + careContextId;
		///fhir/data/{transactionId}
		
		ResponseEntity<String> response = this.restTemplate.postForEntity(url, fhirData, String.class);
		
		System.out.println("====Web hook called====");
		System.out.println(response.getBody());
		
		
	}

}
