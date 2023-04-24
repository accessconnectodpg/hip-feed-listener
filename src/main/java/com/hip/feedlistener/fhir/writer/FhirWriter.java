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

import ca.uhn.fhir.context.FhirContext;

@Component
public class FhirWriter {
	

	@Value("${file_root_path}")
	private String rootDirectory;
	
	static FhirContext ctx = FhirContext.forR4();

	public String writeFhir(Bundle bundle) {
		
				
		String jsonData = "";
		String filePath = "";
		try {

			jsonData = ctx.newJsonParser().encodeResourceToString(bundle);
			
			
			//filePath = writeFhirToPath(dirPath, dataFileName, jsonData);
			
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return filePath;

	}

	private String createDirectory(String tenantId,String hiuId, String consentId) throws Exception {

		List<String> directoryList = new ArrayList<>();
		
		directoryList.add(tenantId);
		directoryList.add(hiuId);
		directoryList.add(consentId);
		directoryList.add("");

		String dirPath = rootDirectory;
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
