package com.hip.feedlistener.rabbit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.request.FlagUpdater;

import reactor.core.publisher.Mono;

@Service
public class PatientDataReadFlagPublisher {
	
	 private static final Logger logger = LoggerFactory.getLogger(PatientDataReadFlagPublisher.class);
	    
	    @Autowired
	    private RabbitTemplate rabbitTemplate;
	    
	    @Value("${rabbitmq.exchange.name}")
		private String exchange;

		@Value("${rabbitmq.read.flag.update.routing.key}")
		private String readFlagRoutingKey;
	   

	    public void broadcastReadFlagUpdate(FlagUpdater data) {

	    	logger.info("Publish data to update the read flag");
	    	rabbitTemplate.convertAndSend(exchange, readFlagRoutingKey, data);
	    }
}
