package com.hip.feedlistener.service;

import java.io.FileOutputStream;
import java.io.FileWriter;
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
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import com.ahi.fhir.enums.HIType;
import com.ahi.fhir.model.request.FhirDataBundle;
import com.ahi.fhir.model.request.HipDataReader;
import com.ahi.fhir.model.request.HospitalToHipFhir;
import com.ahi.fhir.utils.StringUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.hip.feedlistener.fhir.writer.HiuDataWriter;
import com.hip.feedlistener.rabbit.DataFlowDelete;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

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
	private WebClient.Builder webClientBuilder;

	private static final Logger logger = LoggerFactory.getLogger(FhirService.class);

	public Mono<Void> pushDataToHip(String hipId, HipDataReader request) {
		return Flux.fromIterable(request.getCareContexts())
			.flatMap(careContextId ->
				Flux.fromIterable(request.getHiTypes())
					.flatMap(hiType -> {
						logger.info("HIP ID: {}", hipId);
						logger.info("HiType for this iteration: {}", hiType);
						logger.info("Root Path: {}", rootPath);

						String pathString = rootPath + "/" + hipId + "/" + request.getPatientId() + "/" + careContextId + "/"
								+ HIType.DISCHARGE_SUMMARY.findByValue(hiType) + "/" + careContextId + ".json";

						logger.info("FHIR data path: {}", pathString);
						Path filePath = Paths.get(pathString);

						if (Files.exists(filePath)) {
							return Mono.fromCallable(() -> Files.readString(filePath))
								.subscribeOn(Schedulers.boundedElastic())
								.flatMap(content -> {
									Gson gson = new GsonBuilder().create();
									FhirDataBundle bundle = gson.fromJson(content, FhirDataBundle.class);
									return publishDataToHip(request.getTransactionId(), careContextId, bundle.getFhirBundle(), hiType);
								})
								.onErrorResume(e -> {
									logger.error("Error reading file: {}", e.getMessage(), e);
									return publishDataToHip(request.getTransactionId(), careContextId, "", hiType);
								});
						} else {
							return publishDataToHip(request.getTransactionId(), careContextId, "", hiType);
						}
					})
			).then();
	}

	private Mono<Void> publishDataToHip(String transactionId, String careContextId, String fhirData, String hiType) {
		List<String> chunks = StringUtils.split(fhirData, 500000); // prepare chunks first
		int totalPages = chunks.size();

		return Flux.fromIterable(chunks)
		    .index()  // 0-based index
		    .flatMap(tuple -> {
		        long index = tuple.getT1();
		        String chunk = tuple.getT2();

		        HospitalToHipFhir data = new HospitalToHipFhir(
		            transactionId,
		            careContextId,
		            chunk,
		            hiType,
		            (int) index,
		            totalPages  // ✅ Correct total page number
		        );

		        return webClientBuilder.build()
		            .post()
		            .uri(hipRootUrl)
		            .header("X-HIP-ID", "1234")
		            .contentType(MediaType.APPLICATION_JSON)
		            .bodyValue(data)
		            .retrieve()
		            .bodyToMono(String.class)
		            .doOnSuccess(res -> logger.info(
		                "Sent page {} of {} for Visit Id {}",
		                index + 1, totalPages, careContextId
		            ))
		            .doOnError(err -> logger.error(
		                "Error posting page {} of {}: {}",
		                index + 1, totalPages, err.getMessage()
		            ));
		    })
		    .then();

	}

	public Mono<Void> pushDataToHiu(HiuDataWriter data) {
		return Mono.fromRunnable(() -> {
			try {
				if (Objects.nonNull(data.getDecryptedData())) {
					String dirPath = createDirectory(
							hiuRootUrl,
							HIU_READ_DIRECTORY,
							data.getHiuId(),
							data.getConsentId(),
							data.getHiType(),
							""
					);

					String fileName = data.getFileName().replace("/", "");
					String writePath = dirPath + "/" + fileName + ".json";
					logger.info("HIU data write location: {}", writePath);

					try (Writer writer = new OutputStreamWriter(new FileOutputStream(writePath), StandardCharsets.UTF_8)) {
						writer.write(data.getDecryptedData());
					}
				}
			} catch (Exception e) {
				logger.error("Error writing HIU data: {}", e.getMessage(), e);
			}
		}).subscribeOn(Schedulers.boundedElastic()).then();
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

	public Mono<String> readConsentData(String hiuId, String consentId, String hiType, String fileName) {
		return Mono.fromCallable(() -> {
			String pathString = hiuRootUrl + "/" + HIU_READ_DIRECTORY + "/" + hiuId + "/" + consentId + "/" + hiType + "/" + fileName + ".json";
			logger.info("Path string to view the data is {}", pathString);

			Path filePath = Paths.get(pathString);
			if (Files.exists(filePath)) {
				logger.info("File exists at: {}", filePath);
				return Files.readString(filePath);
			}
			return "";
		}).subscribeOn(Schedulers.boundedElastic())
		  .onErrorResume(e -> {
			  logger.error("Error reading consent data: {}", e.getMessage(), e);
			  return Mono.just("");
		  });
	}

	public Mono<Void> deleteFolder(DataFlowDelete data) {
		return Mono.fromRunnable(() -> {
			try {
				String deletePath = hiuRootUrl + "/" + HIU_READ_DIRECTORY + "/" + data.getHiuId() + "/" + data.getConsentId();
				Path path = Paths.get(deletePath);

				if (Files.exists(path)) {
					logger.info("Deleting the data for expired consent now");
					deleteRecursive(path);
				}
			} catch (IOException e) {
				logger.error("Error deleting folder: {}", e.getMessage(), e);
			}
		}).subscribeOn(Schedulers.boundedElastic()).then();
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
