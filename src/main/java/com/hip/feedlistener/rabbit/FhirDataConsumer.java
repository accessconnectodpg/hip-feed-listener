package com.hip.feedlistener.rabbit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.hip.feedlistener.fhir.writer.FhirWriter;
import com.hip.feedlistener.model.fhir.FhirDataBundle;

@Component
public class FhirDataConsumer {
	
	@Autowired
	private FhirWriter fhirWriter; 
	
	private static final Logger logger = LoggerFactory.getLogger(FhirDataConsumer.class);
	
	@RabbitListener(queues = { "${rabbitmq.listener.fhir.data.queue.name}" })
	public void receiveMessage(FhirDataBundle data) {
		logger.info("Message received is: {}" , data.toString());
		logger.info("Message processed...");
		
		fhirWriter.writeFhir(data);
	}
	

}
