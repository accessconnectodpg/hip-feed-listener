package com.hip.feedlistener.rabbit;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import com.ahi.fhir.model.request.FhirDataBundle;
import com.hip.feedlistener.fhir.writer.FhirWriter;
import com.hip.feedlistener.service.FhirService;

@Service
public class DataFlowDeleteConsumer {

@Autowired
private FhirService fhirService;

private static final Logger logger = LoggerFactory.getLogger(DataFlowDeleteConsumer.class);

@RabbitListener(queues = { "${rabbitmq.fhir.data.delete.queue}" })
public void receiveMessage(DataFlowDelete data) {

try {
fhirService.deleteFolder(data);
logger.info("Folder deleted successfully.");
} catch (IOException e) {
e.printStackTrace();
logger.info("Error deleting folder: " + e.getMessage());
}
}
}