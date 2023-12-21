package com.hip.feedlistener.service;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.ahi.fhir.enums.HIType;
import com.ahi.fhir.model.request.FhirDataBundle;
import com.ahi.fhir.model.request.HipDataReader;
import com.ahi.fhir.model.request.HospitalToHipFhir;
import com.ahi.fhir.utils.StringUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.hip.feedlistener.controller.CoreController;
import com.hip.feedlistener.fhir.writer.HiuDataWriter;

@Service
public class FhirService {

	@Value("${fhir_root_path}")
	private String rootPath;

	@Value("${file_root_path_hiu}")
	private String rootPathHiu;

	@Value("${hip_fhir_root_url}")
	private String hipRootUrl;

	@Value("${hiu_fhir_root_path}")
	private String hiuRootUrl;

	@Value("${HIU_READ_DIRECTORY}")
	private String HIU_READ_DIRECTORY;

	@Autowired
	private RestTemplate restTemplate;
	
	private static final Logger logger = LoggerFactory.getLogger(FhirService.class);

	public void pushDataToHip(HipDataReader request) {

		for (String careContextId : request.getCareContexts()) {
			for (String hiType : request.getHiTypes()) {

				String pathString = rootPath + "/" + request.getPatientId() + "/" + careContextId + "/"
						+ HIType.DISCHARGE_SUMMARY.findByValue(hiType) + "/" + careContextId + ".json";

				System.out.println(pathString);

				Path filePath = Paths.get(pathString);
				System.out.println(Files.exists(filePath));
				if (Files.exists(filePath)) {

					Stream<String> lines;
					try {
						lines = Files.lines(filePath);
						String content = lines.collect(Collectors.joining());

						Gson gson = new GsonBuilder().create();

						FhirDataBundle bundle = gson.fromJson(content, FhirDataBundle.class);
						// JsonElement el = JsonParser.parseString(content);
						// content = gson.toJson(el);
						publishDataToHip(request.getTransactionId(), careContextId, bundle.getFhirBundle(),hiType);
					} catch (IOException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				} else {
					publishDataToHip(request.getTransactionId(), careContextId, "",hiType);
				}

			}

		}

	}

	private void publishDataToHip(String transactionId, String careContextId, String fhirData, String hiType) {
		//String url = hipRootUrl + "/" + transactionId + "/" + careContextId;
		try {

			//System.out.println(">>>>>" + fhirData.length());
			
			List<String> fhirCheckSums =  StringUtils.split(fhirData, 500000);
			int totalPage = fhirCheckSums.size();
			
			for(int i=0;i<fhirCheckSums.size();i++) {

				HospitalToHipFhir data = new HospitalToHipFhir(transactionId, careContextId, 
						fhirCheckSums.get(i),hiType,i,totalPage);
	
				//System.out.println(data);
				HttpHeaders headers = new HttpHeaders();
				headers.add("X-HIP-ID", "1234");
				headers.add("Content-Type", "application/json");
				HttpEntity<HospitalToHipFhir> entity = new HttpEntity<>(data, headers);
	
				ResponseEntity<HospitalToHipFhir> response = this.restTemplate.postForEntity(hipRootUrl, entity,
						HospitalToHipFhir.class);
	
				System.out.println(careContextId + "====Web hook called==== page::" + i +"total Page :: " + totalPage );
			}
			//System.out.println(response.getBody());
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();

		}

	}

	public void pushDataToHiu(HiuDataWriter data) {
		try {
			if(Objects.nonNull(data.getDecryptedData())) {
				String dirPath = createDirectory(hiuRootUrl, HIU_READ_DIRECTORY, data.getHiuId(), data.getConsentId(),
						data.getHiType(), "");
				String writePath = dirPath + "/" + data.getFileName() + ".json";
				FileWriter file = new FileWriter(writePath);
				file.write(data.getDecryptedData());
				file.close();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	private String createDirectory(String rootPath, String... paths) throws IOException {

		System.out.println(rootPath);
		System.out.println(paths);
		
		String dirPath = rootPath;
		for (String dir : paths) {
			Path p = Paths.get(dirPath);
			dirPath = dirPath + "/" + dir;
			if (!Files.exists(p)) {
				Files.createDirectories(p);
			}
		}
		return dirPath;
	}

	public String readConsentData(String hiuId, String consentId, String hiType, String fileName) {

		//String pathString = rootPathHiu + "/" + HIU_READ_DIRECTORY + "/" + hiuId + "/" + consentId + "/" + hiType + "/" + fileName + ".json";
		String pathString = rootPathHiu  + "/" + hiuId + "/" + consentId + "/" + hiType + "/" + fileName + ".json";
		logger.info("Path string is" + pathString);

		Path filePath = Paths.get(pathString);
		String content = "";
		logger.info("File exists: " + Files.exists(filePath));
		if (Files.exists(filePath)) {

			Stream<String> lines;
			try {
				lines = Files.lines(filePath);
				content = lines.collect(Collectors.joining());
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}

		return content;
	}

	/*public Resource loadFileResource(String hiuId, String consentId, String hiType, String fileName) throws Exception {
		String pathString = rootPathHiu + "/" + hiuId + "/" + consentId + "/" + hiType + "/" + fileName + ".json";
		Resource resourceObj = null;
		try {
			File fObj = new File(pathString);
			if (fObj.exists()) {
				Path path = Paths.get(pathString);
				// logger.info("Download Path " + path);
				resourceObj = new UrlResource(path.toUri());
				if (resourceObj.exists()) {
					return resourceObj;
				} else {
					throw new FileNotFoundException("File not found at path" + path);
				}
			} else {
				return resourceObj;
			}
		} catch (MalformedURLException ex) {
			throw new FileNotFoundException("File not found ");
		}

	}*/
}
