package com.hip.feedlistener.rabbit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;


import com.hip.feedlistener.model.fhir.FhirDataBundle;

public class FhirDataConsumer {
	
	private static final Logger logger = LoggerFactory.getLogger(FhirDataConsumer.class);
	
	@RabbitListener(queues = { "${rabbitmq.listener.fhir.data.queue.name}" })
	public void receiveMessage(FhirDataBundle data) {
		logger.info("Message received is: {}" , data.toString());
		logger.info("Message processed...");
	}
	

}
