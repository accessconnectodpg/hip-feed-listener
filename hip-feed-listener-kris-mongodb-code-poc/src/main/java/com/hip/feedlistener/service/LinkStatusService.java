package com.hip.feedlistener.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ahi.fhir.model.request.link.NotifyLinkedCareContext;


@Service
public class LinkStatusService {
	
	@Autowired
	private RabbitTemplate rabbitTemplate;

	@Value("${rabbitmq.exchange.name}")
	private String exchange;

	@Value("${rabbitmq.link.status.update.routing.key}")
	private String linkStatusUpdateRoutingKey;
	
	private static final Logger logger = LoggerFactory.getLogger(LinkStatusService.class);
	
	public void updateLinkStatus(NotifyLinkedCareContext request) {
		logger.info("Updating linking status for successfully linked care contexts" + request.getCareContexts().toString());
		//broadcast to queue
		rabbitTemplate.convertAndSend(exchange, linkStatusUpdateRoutingKey, request);
	}

}
