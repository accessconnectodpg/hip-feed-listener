package com.hip.feedlistener.rabbit;

import java.util.Objects;

import org.hl7.fhir.r4.model.Bundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.hip.feedlistener.fhir.parser.DiagnosticReportLabParser;
import com.hip.feedlistener.model.CareContextData;
import com.hip.feedlistener.model.fhir.FhirDataBundle;

import ca.uhn.fhir.context.FhirContext;

@Service
public class PatientDataFeedConsumer {
	
	@Autowired
	private DiagnosticReportLabParser diagnosticReportLabParser;
	
	@Autowired
	private RabbitTemplate rabbitTemplate;
	
	static FhirContext ctx = FhirContext.forR4();
	
	@Value("${rabbitmq.exchange.name}")
	private String exchange;

	@Value("${rabbitmq.listener.fhir.data.queue.routing.key}")
	private String fhirDataRoutingKey;
	
	private static final Logger logger = LoggerFactory.getLogger(PatientDataFeedConsumer.class);

	@RabbitListener(queues = { "${rabbitmq.patient.data.request.queue.name}" })
	public void receiveMessage(CareContextData request) {
		
		//logger.info("Message received is: {}" , request.toString());
		logger.info("Message processed...");
		
		Bundle bundle = null;
		if(request.getHiType().equalsIgnoreCase("Diagnostic Report")) {
			bundle = diagnosticReportLabParser.parse(request);
		}
		
		if(Objects.nonNull(bundle)) {
			
			FhirDataBundle data = FhirDataBundle.builder()
					.contextId(request.getContextId())
					.hiType(request.getHiType())
					.visitId(request.getVisitId())
					.patientData(request.getPatient())
					.fhirBundle(ctx.newJsonParser().encodeResourceToString(bundle))
					.build();
		rabbitTemplate.convertAndSend(exchange, fhirDataRoutingKey, data);
			
		}
	}

}
