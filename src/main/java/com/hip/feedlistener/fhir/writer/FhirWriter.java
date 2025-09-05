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
import com.hip.feedlistener.rabbit.PatientDataReadFlagPublisher;

import ca.uhn.fhir.context.FhirContext;

@Component
public class FhirWriter {
	

	@Value("${fhir_root_path}")
	private String fhirDirectory;
	
	@Value("${rabbitmq.exchange.name}")
	private String exchange;
	
	@Value("${rabbitmq.patient.data.error.routing.key}")
	private String errorRoutingKey;
	
	@Autowired
	private RabbitTemplate rabbitTemplate;
	
	static FhirContext ctx = FhirContext.forR4();
	
	@Autowired
 	private PatientDataReadFlagPublisher patientDataReadFlagPublisher;

	public String writeFhir(FhirDataBundle dataBundle) {
		
				
		String jsonData = "";
		String filePath = "";
		try {

			//jsonData = ctx.newJsonParser().encodeResourceToString(bundle);
			jsonData = new Gson().toJson(dataBundle);
			
			Gson gson = new GsonBuilder().create();

			JsonElement el = JsonParser.parseString(jsonData);
			jsonData = gson.toJson(el);
			
			String dirPath = createDirectory(dataBundle.getPatientId(), dataBundle.getVisitId(), dataBundle.getHiType().name(), dataBundle.getContextId()
					,dataBundle.getHipId());
			filePath = writeFhirToPath(dirPath, dataBundle.getVisitId()+".json", jsonData);
			
			System.out.println("=========FHIR data written at location=====");
			System.out.println(filePath);
			
			//Read flag true for the errored visit too to prevent sending the error agian and again
            patientDataReadFlagPublisher.broadcastReadFlagUpdate(new FlagUpdater(dataBundle.getVisitId() + dataBundle.getHiType(), 
					dataBundle.getVisitId()));
			
			
			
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
          //In case of any error or missing mandatory data fields we send the error to HIP as it has tenant config and it can notify the integrator
            rabbitTemplate.convertAndSend(exchange, errorRoutingKey, payload);
            
          //Read flag true for the errored visit too to prevent sending the error agian and again
            patientDataReadFlagPublisher.broadcastReadFlagUpdate(new FlagUpdater(dataBundle.getVisitId() + dataBundle.getHiType(), 
					dataBundle.getVisitId()));
		}
		
		return filePath;

	}

	//Method to create directory for different visits and Hitypes(subfolders)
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

	/*private String writeFhirToPath(String directory, String fileName, String jsonData) {
		String filePath = directory + fileName;
		try {
			FileWriter file = new FileWriter(directory + fileName);
			file.write(jsonData);
			file.close();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return filePath;
	}*/
	
	//Method to write the FHIR and with UTF-8 encoding irrespective of the environment
	private String writeFhirToPath(String directory, String fileName, String jsonData) {
	    String filePath = directory + fileName;
	    try {
	        Path path = Paths.get(filePath);
	        Files.write(path, jsonData.getBytes(StandardCharsets.UTF_8)); // always UTF-8
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    return filePath;
	}

}
