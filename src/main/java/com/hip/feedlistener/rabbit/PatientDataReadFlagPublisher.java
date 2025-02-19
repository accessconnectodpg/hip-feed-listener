package com.hip.feedlistener.rabbit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ahi.fhir.encryption.MessageEncryptionUtil;
import com.ahi.fhir.model.request.FlagUpdater;
import com.google.gson.Gson;

@Service
public class PatientDataReadFlagPublisher {

	private static final Logger logger = LoggerFactory.getLogger(PatientDataReadFlagPublisher.class);

	@Autowired
	private RabbitTemplate rabbitTemplate;

	@Value("${rabbitmq.exchange.name}")
	private String exchange;

	@Value("${rabbitmq.read.flag.update.routing.key}")
	private String readFlagRoutingKey;

	private static final String SECRET_KEY = "5EssvXVyEGqC0/qsJRTQRQR/C8/+czQy";

	public void broadcastReadFlagUpdate(FlagUpdater data) {
		try {			
			Gson gson = new Gson();
            String jsonMessage = gson.toJson(data);  // Convert to JSON format
            logger.info("Original JSON Message: " + jsonMessage);
            
			// Encrypt the message
			String encryptedMessage = MessageEncryptionUtil.encryptMessage(jsonMessage, SECRET_KEY);
			logger.info("EncrytpedMessage" + encryptedMessage);
			rabbitTemplate.convertAndSend(exchange, readFlagRoutingKey, encryptedMessage);

		} catch (Exception e) {
			logger.error("Error encrypting and sending patient data", e);
		}

	}
}
