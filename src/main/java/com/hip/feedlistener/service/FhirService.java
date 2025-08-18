package com.hip.feedlistener.service;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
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
import com.hip.feedlistener.service.FhirBundleIO;

import com.ahi.fhir.enums.HIType;
import com.ahi.fhir.model.request.FhirDataBundle;
import com.ahi.fhir.model.request.HipDataReader;
import com.ahi.fhir.model.request.HospitalToHipFhir;
import com.ahi.fhir.utils.StringUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.hip.feedlistener.entity.Read;
import com.hip.feedlistener.entity.Write;
import com.hip.feedlistener.fhir.writer.HiuDataWriter;
import com.hip.feedlistener.rabbit.DataFlowDelete;
import com.hip.feedlistener.repository.ReadRepository;
import com.hip.feedlistener.repository.WriteRepository;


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
	
	@Value("${read_write_param}")
	private String readWriteParam;

	@Autowired
	private FhirBundleIO fhirBundleIO;
	
	@Autowired
	private ReadRepository readRepository;
	
	@Autowired
	private WriteRepository writeRepository;
	

	private static final Logger logger = LoggerFactory.getLogger(FhirService.class);

	public void pushDataToHip(String hipId,HipDataReader request) {

		for (String careContextId : request.getCareContexts()) {
			for (String hiType : request.getHiTypes()) {
                logger.info("HIP ID:"+hipId);
				logger.info("HiType for this iteration: " + hiType);
				logger.info("Root Path:"+rootPath);
				String pathString = rootPath + "/" +hipId + "/"+  request.getPatientId() + "/" + careContextId + "/"
						+ HIType.DISCHARGE_SUMMARY.findByValue(hiType) + "/" + careContextId + ".json";

				 logger.info("FHIR data path: " + pathString);

				Path filePath = Paths.get(pathString);
                logger.info("FILE PATH"+filePath.toString());
				if (Files.exists(filePath)) {
                logger.info("Inside If");
					Stream<String> lines;
					try {
						lines = Files.lines(filePath);

						String content = lines.collect(Collectors.joining());

						Gson gson = new GsonBuilder().create();

						FhirDataBundle bundle = gson.fromJson(content, FhirDataBundle.class);
						// JsonElement el = JsonParser.parseString(content);
						// content = gson.toJson(el);

						publishDataToHip(request.getTransactionId(), careContextId, bundle.getFhirBundle(), hiType, hipId);

					} catch (IOException e) {
						e.printStackTrace();
					}
				} else {
					publishDataToHip(request.getTransactionId(), careContextId, "", hiType, hipId);
				}

			}

		}

	}
	
	
	private void publishDataToHip(String transactionId, String careContextId, String fhirData, String hiType, String hipId) {

		try {
             logger.info("PUBLISH TO HIP METHOD");
			List<String> fhirCheckSums = StringUtils.split(fhirData, 500000);
			int totalPage = fhirCheckSums.size();

			for (int i = 0; i < fhirCheckSums.size(); i++) {

				HospitalToHipFhir data = new HospitalToHipFhir(transactionId, careContextId, fhirCheckSums.get(i),
						hiType, i, totalPage);

				HttpHeaders headers = new HttpHeaders();
				headers.add("X-HIP-ID", hipId);
				headers.add("Content-Type", "application/json");
				HttpEntity<HospitalToHipFhir> entity = new HttpEntity<>(data, headers);

				ResponseEntity<HospitalToHipFhir> response = this.restTemplate.postForEntity(hipRootUrl, entity,
						HospitalToHipFhir.class);

				logger.info("====Sending data for==== page::" + i + "total Page :: " + totalPage + "for Visit Id"
						+ careContextId);
			}

		} catch (Exception e) {

			e.printStackTrace();

		}

	}

	//This method is responsible for writing the data at hospital location for HIU Raised Consent Request
	/*public void pushDataToHiu(HiuDataWriter data) {
	    String fileName = "";
	    try {
	        if (Objects.nonNull(data.getDecryptedData())) {
	            // logger.info("HiuDataWriter Object: " + data.toString());
	            String dirPath = createDirectory(
	                hiuRootUrl,
	                HIU_READ_DIRECTORY,
	                data.getHiuId(),
	                data.getConsentId(),
	                data.getHiType(),
	                ""
	            );

	            if (data.getFileName().contains("/")) {
	                fileName = data.getFileName().replace("/", "");  // Removes '/' if present
	            } else {
	                fileName = data.getFileName();
	            }

	            String writePath = dirPath + "/" + fileName + ".json";
	            logger.info("HIU data write location: " + writePath);

	           
	            try (Writer writer = new OutputStreamWriter(new FileOutputStream(writePath), StandardCharsets.UTF_8)) {
	                writer.write(data.getDecryptedData());
	            }
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}*/
	
	public void pushDataToHiu(HiuDataWriter data) {
	    String fileName = "";
	    try {
	        if (Objects.nonNull(data.getDecryptedData())) {
	            // keep filename normalization logic
	            if (data.getFileName().contains("/")) {
	                fileName = data.getFileName().replace("/", "");
	            } else {
	                fileName = data.getFileName();
	            }

	            // HIU consent-mode write (consentId != null)
	            fhirBundleIO.write(
	                data.getHiuId(),            // facilityId = HIU id in your layout
	                data.getConsentId(),        // consentArtefactId → consent-mode
	                fileName,                   // visitId/fileName
	                data.getHiType(),           // hiType
	                null,                       // abha not used in HIU path
	                "hip-feed-listener",        // producer tag
	                "R4",                       // FHIR version
	                data.getDecryptedData()     // Bundle JSON
	            );
	        }
	    } catch (Exception e) {
	        e.printStackTrace(); // keep your existing error handling if any
	    }
	}
		


	private String createDirectory(String rootPath, String... paths) throws IOException {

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

	/*public String readConsentData(String hiuId, String consentId, String hiType, String fileName) {
		String content = "";
		if ("folder".equalsIgnoreCase(readWriteParam)) {
		String pathString = hiuRootUrl + "/"+HIU_READ_DIRECTORY+"/" + hiuId + "/" + consentId + "/" + hiType + "/" + fileName + ".json";
		logger.info("Path string to view the data is " + pathString);

		Path filePath = Paths.get(pathString);
		if (Files.exists(filePath)) {
			logger.info("File exists at: " + filePath.toString());
			Stream<String> lines;
			try {
				lines = Files.lines(filePath);
				content = lines.collect(Collectors.joining());
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		}
		

		return content;
	}*/
	public String readConsentData(String hiuId, String consentId, String hiType, String fileName) {
	    // HIU consent-mode read (consentId != null)
	    return fhirBundleIO.read(hiuId, consentId, fileName, hiType, null).orElse("");
	}

	
	/*public void deleteFolder(DataFlowDelete data) throws IOException {

		String deletePath = hiuRootUrl + "/" + HIU_READ_DIRECTORY + "/" + data.getHiuId() + "/" + data.getConsentId();
		Path path = Paths.get(deletePath);

		if (Files.exists(path)) {
		logger.info("Deleting the data for expired consent now");
		deleteRecursive(path);

		}
		}

		private void deleteRecursive(Path path) throws IOException {
		// Check if the path is a directory
		if (Files.isDirectory(path)) {
		try (DirectoryStream<Path> directoryStream = Files.newDirectoryStream(path)) {
		for (Path subPath : directoryStream) {
		deleteRecursive(subPath); // Recursive call to handle subdirectories
		}
		}
		}
		Files.delete(path); // Delete the file or empty directory
		}*/
	
	

	public void deleteFolder(DataFlowDelete data) throws IOException {
	    if ("folder".equalsIgnoreCase(readWriteParam)) {
	        String deletePath = hiuRootUrl + "/" + HIU_READ_DIRECTORY + "/" + data.getHiuId() + "/" + data.getConsentId();
	        Path path = Paths.get(deletePath);

	        if (Files.exists(path)) {
	            logger.info("Deleting the data for expired consent now at {}", deletePath);
	            deleteRecursive(path);
	        }
	    }
	    else if ("mongoDB".equalsIgnoreCase(readWriteParam)) {
	        writeRepository.deleteByFacilityIdAndConsentArtefactId(
	                data.getHiuId(), data.getConsentId()
	        );
	        logger.info("Deleted mongoDB entries for HIU: {}, consentId: {}", data.getHiuId(), data.getConsentId());
	    }
	}

	private void deleteRecursive(Path path) throws IOException {
	    if (Files.isDirectory(path)) {
	        try (DirectoryStream<Path> directoryStream = Files.newDirectoryStream(path)) {
	            for (Path subPath : directoryStream) {
	                deleteRecursive(subPath);
	            }
	        }
	    }
	    Files.delete(path);
	}
}