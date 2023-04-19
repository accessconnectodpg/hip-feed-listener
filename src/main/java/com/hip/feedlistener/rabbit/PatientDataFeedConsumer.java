package com.hip.feedlistener.rabbit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import com.hip.feedlistener.model.CareContextData;

@Service
public class PatientDataFeedConsumer {
	private static final Logger logger = LoggerFactory.getLogger(PatientDataFeedConsumer.class);

	@RabbitListener(queues = { "${rabbitmq.patient.data.request.queue.name}" })
	public void receiveMessage(CareContextData request) {
		logger.info("Message received is: {}" , request.toString());
		logger.info("Message processed...");
	}

}
