package com.hip.feedlistener.fhir.writer;

import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hl7.fhir.r4.model.Bundle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.hip.feedlistener.model.fhir.FhirDataBundle;

import ca.uhn.fhir.context.FhirContext;

@Component
public class FhirWriter {
	

	@Value("${fhir_root_path}")
	private String fhirDirectory;
	
	static FhirContext ctx = FhirContext.forR4();

	public String writeFhir(FhirDataBundle dataBundle) {
		
				
		String jsonData = "";
		String filePath = "";
		try {

			//jsonData = ctx.newJsonParser().encodeResourceToString(bundle);
			jsonData = new Gson().toJson(dataBundle);
			
			Gson gson = new GsonBuilder().create();

			JsonElement el = JsonParser.parseString(jsonData);
			jsonData = gson.toJson(el);
			
			String dirPath = createDirectory(dataBundle.getPatientData().getPatientId(), dataBundle.getVisitId(), dataBundle.getHiType(), dataBundle.getContextId());
			filePath = writeFhirToPath(dirPath, dataBundle.getContextId()+".json", jsonData);
			
			System.out.println("=========FHIR data written at location=====");
			System.out.println(filePath);
			
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return filePath;

	}

	private String createDirectory(String patientId,String visitId, String hiType,String carContextId) throws Exception {

		List<String> directoryList = new ArrayList<>();
		
		directoryList.add(patientId);
		directoryList.add(visitId);
		directoryList.add(hiType);
		directoryList.add(carContextId);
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
			FileWriter file = new FileWriter(directory + fileName);
			file.write(jsonData);
			file.close();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return filePath;
	}

}
