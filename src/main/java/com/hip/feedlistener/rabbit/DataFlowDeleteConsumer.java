package com.hip.feedlistener.rabbit;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.hip.feedlistener.service.FhirService;

@Service
public class DataFlowDeleteConsumer {

@Autowired
private FhirService fhirService;

private static final Logger logger = LoggerFactory.getLogger(DataFlowDeleteConsumer.class);

@RabbitListener(queues = { "${rabbitmq.fhir.data.delete.queue}" })
public void receiveMessage(DataFlowDelete data) {

fhirService.deleteFolder(data).subscribe();
logger.info("Folder deleted successfully.");
}
}