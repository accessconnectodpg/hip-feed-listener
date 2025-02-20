package com.hip.feedlistener.rabbit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ahi.fhir.encryption.MessageEncryptionUtil;
import com.google.gson.Gson;
import com.hip.feedlistener.service.FhirService;

@Service
public class DataFlowDeleteConsumer {

@Autowired
private FhirService fhirService;

private static final Logger logger = LoggerFactory.getLogger(DataFlowDeleteConsumer.class);

private static final String SECRET_KEY = "5EssvXVyEGqC0/qsJRTQRQR/C8/+czQy";

  @RabbitListener(queues = { "${rabbitmq.fhir.data.delete.queue}" })
  public void receiveMessage(String encryptedMessage) {
	try {
	
		Gson g = new Gson();

		String decryptedMessage = MessageEncryptionUtil.decryptMessage(encryptedMessage, SECRET_KEY);
		
		logger.info("DecryptedMessage:" +decryptedMessage);
		
		DataFlowDelete data = g.fromJson(decryptedMessage, DataFlowDelete.class);
        fhirService.deleteFolder(data);
        logger.info("Folder deleted successfully.");
     } catch (Exception e) {
        e.printStackTrace();
        logger.info("Error deleting folder: " + e.getMessage());
      }
  }
}