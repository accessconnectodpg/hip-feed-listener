package com.hip.feedlistener.fhir.writer;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.ahi.fhir.model.request.FhirDataBundle;
import com.ahi.fhir.model.request.FlagUpdater;
import com.ahi.fhir.utils.DateUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.hip.feedlistener.entity.Read;
import com.hip.feedlistener.rabbit.PatientDataReadFlagPublisher;
import com.hip.feedlistener.repository.ReadRepository;
import com.hip.feedlistener.service.FhirBundleIO;
import ca.uhn.fhir.context.FhirContext;

@Component
public class FhirWriter {
	

	@Value("${fhir_root_path}")
	private String fhirDirectory;
	
	@Value("${rabbitmq.exchange.name}")
	private String exchange;
	
	@Value("${rabbitmq.patient.data.error.routing.key}")
	private String errorRoutingKey;
	
	@Value("${read_write_param}")
	private String readWriteParam;
	
	@Autowired
	private RabbitTemplate rabbitTemplate;
	
	static FhirContext ctx = FhirContext.forR4();
	
	@Autowired
	private FhirBundleIO fhirBundleIO;
	
	@Autowired
 	private PatientDataReadFlagPublisher patientDataReadFlagPublisher;
	
	@Autowired
	private ReadRepository readRepository;
	
	

	public String writeFhir(FhirDataBundle dataBundle) {
		
				
		/*String jsonData = "";
		String filePath = "";
		try {
			
            jsonData = new Gson().toJson(dataBundle);
			
			Gson gson = new GsonBuilder().create();

			JsonElement el = JsonParser.parseString(jsonData);
			jsonData = gson.toJson(el);
			
			if("folder".equalsIgnoreCase(readWriteParam)) {

			//jsonData = ctx.newJsonParser().encodeResourceToString(bundle);
			
			
			String dirPath = createDirectory(dataBundle.getPatientId(), dataBundle.getVisitId(), dataBundle.getHiType().name(), dataBundle.getContextId()
					,dataBundle.getHipId());
			filePath = writeFhirToPath(dirPath, dataBundle.getVisitId()+".json", jsonData);
			
			System.out.println("=========FHIR data written at location=====");
			System.out.println(filePath);
			patientDataReadFlagPublisher.broadcastReadFlagUpdate(new FlagUpdater(dataBundle.getVisitId() + dataBundle.getHiType(), 
					dataBundle.getVisitId()));
			
			
			}else if("mongoDB".equalsIgnoreCase(readWriteParam)) {
				System.out.println("=========FHIR data written in MongoDb=====");

			    Read readEntity = new Read();
			    readEntity.setId(dataBundle.getVisitId()+dataBundle.getHiType().toString());
			    readEntity.setAbhaAddress(dataBundle.getPatientId()); 
			    readEntity.setVisitId(dataBundle.getVisitId());
			    readEntity.setFacilityId(dataBundle.getHipId());
			    readEntity.setFhirBundle(jsonData/*.getBytes(StandardCharsets.UTF_8)*/); 
			   // readEntity.setHiType(dataBundle.getHiType());

			  //  readRepository.save(readEntity);*/
			    
			    fhirBundleIO.write(
			            dataBundle.getHipId(),      // facilityId (HIP)
			            null,                       // consentId → visit-mode (HIP)
			            dataBundle.getVisitId(),    // visitId
			            dataBundle.getHiType(),     // hiType (String)
			            dataBundle.getPatientId(),  // abhaAddress / healthId
			            "hip-feed-listener",        // producer tag
			            "R4",                       // FHIR version
			            dataBundle.getFhirBundle()  // Bundle JSON
			        );

			   //System.out.println("Data saved in MongoDB with ID: " + readEntity.getId());
				
			    patientDataReadFlagPublisher.broadcastReadFlagUpdate(new FlagUpdater(dataBundle.getVisitId() + dataBundle.getHiType(), 
						dataBundle.getVisitId()));
				
			}else if(readWriteParam.equals("S3")) {
				
				System.out.println("=========FHIR data written in S3=====");
				System.out.println(filePath);
				
				patientDataReadFlagPublisher.broadcastReadFlagUpdate(new FlagUpdater(dataBundle.getVisitId() + dataBundle.getHiType(), 
						dataBundle.getVisitId()));
				
				
				
			}
			
			
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			ErrorReportPayload payload = new ErrorReportPayload();
            payload.setErrorId(UUID.randomUUID().toString());
            payload.setMessage("Error creating FHIR bundle for visit: " + e.getMessage() + " "+
            "PatientRegistrationNumber: "+dataBundle.getPatientId() + " "+ "for VisitNumber: "+ dataBundle.getContextId());
            payload.setPath("Listener FHIR bundle.");
            payload.setRequestId(UUID.randomUUID().toString());
            payload.setTimestamp(DateUtils.getTimeStampIso());
            payload.setFacilityId(dataBundle.getHipId());
            rabbitTemplate.convertAndSend(exchange, errorRoutingKey, payload);
		}
		
		return filePath;

	}*/

	private String createDirectory(String patientId,String visitId, String hiType,String carContextId,String hipId) throws Exception {

		List<String> directoryList = new ArrayList<>();
		directoryList.add(hipId);
		directoryList.add(patientId);
		directoryList.add(visitId);
		directoryList.add(hiType);
		//directoryList.add(carContextId);
		directoryList.add("");

		String dirPath = fhirDirectory;
		for (String dir : directoryList) {

			Path p = Paths.get(dirPath);

			dirPath = dirPath + "/" + dir;
			if (!Files.exists(p)) {
				Files.createDirectory(p);
			}
			// dirPath = dirPath+"/";

		}
		return dirPath;

	}

	
	private String writeFhirToPath(String directory, String fileName, String jsonData) {
	    String filePath = directory + fileName;
	    try {
	        Path path = Paths.get(filePath);
	        Files.write(path, jsonData.getBytes(StandardCharsets.UTF_8));
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    return filePath;
	}

}
