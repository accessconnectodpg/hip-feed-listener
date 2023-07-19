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

import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.request.FhirDataBundle;
import com.ahi.fhir.model.request.FlagUpdater;
import com.hip.feedlistener.fhir.parser.DiagnosticReportParser;
import com.hip.feedlistener.fhir.parser.DischargeSummaryParser;
import com.hip.feedlistener.fhir.parser.HealthDocumentRecordSample;
import com.hip.feedlistener.fhir.parser.ImmunizationRecordSample;
import com.hip.feedlistener.fhir.parser.OPConsultNoteSample;
import com.hip.feedlistener.fhir.parser.PrescriptionParser;
import com.hip.feedlistener.fhir.parser.WellnessRecordSample;
import com.hip.feedlistener.service.CareContextService;

import ca.uhn.fhir.context.FhirContext;

@Service
public class PatientDataFeedConsumer {
	
	@Autowired
	private CareContextService careContextService; 
	
	@Autowired
	private RabbitTemplate rabbitTemplate;
	
	static FhirContext ctx = FhirContext.forR4();
	
	@Value("${rabbitmq.exchange.name}")
	private String exchange;

	@Value("${rabbitmq.listener.fhir.data.queue.routing.key}")
	private String fhirDataRoutingKey;
	
	@Autowired
	private PatientDataReadFlagPublisher patientDataReadFlagPublisher;
	
	private static final Logger logger = LoggerFactory.getLogger(PatientDataFeedConsumer.class);

	@RabbitListener(queues = { "${rabbitmq.patient.data.request.queue.name}" })
	public void receiveMessage(CareContextData request) {
		
		logger.info("Message processed..." + request.getId() +" >>>" + request.getContextId());
		
		Bundle bundle = null;

		
		switch (request.getHiType()) {
			case DIAGNOSTIC_REPORT:
				bundle = DiagnosticReportParser.populateDiagnosticReportLabBundle(request);
				break;
			case DISCHARGE_SUMMARY:
				bundle = DischargeSummaryParser.populateDischargeSummaryBundle(request);
				break;
			case OP_CONSULTATION:
				bundle= OPConsultNoteSample.populateOPConsultNoteBundle(request);
				break;
			case PRESCRIPTION:
				bundle= PrescriptionParser.populatePrescriptionBundle(request);
				break;
			case DOCUMENT_REFERENCE:
				
				break;
			case HEALTH_DOCUMENT_RECORD:
				bundle= HealthDocumentRecordSample.populateHealthDocumentRecordBundle(request);
				break;
			case IMMUNIZATION_RECORD:
				bundle= ImmunizationRecordSample.populateImmunizationRecordBundle(request);
				break;
			case WELLNESS_RECORD:
				bundle= WellnessRecordSample.populateWellnessRecordBundle(request);
				break;
					
			default:
				break;

		}
		
		
		if(Objects.nonNull(bundle)) {
			
			//logger.info("====Bundle=======" + ctx.newJsonParser().encodeResourceToString(bundle));
			
			FhirDataBundle data = FhirDataBundle.builder()
					.contextId(request.getId())
					.hiType(request.getHiType())
					.visitId(request.getVisitId())
					.patientId(request.getPatient().getPatientId())
					.fhirBundle(ctx.newJsonParser().encodeResourceToString(bundle))
					.build();
		rabbitTemplate.convertAndSend(exchange, fhirDataRoutingKey, data);
		
		}
		
		// Data indexing on HIP wrapper module
		System.out.println("================Data indexing on HIP wrapper module=================");
		careContextService.indexCareContext(request);
		patientDataReadFlagPublisher.broadcastReadFlagUpdate(new FlagUpdater(request.getId().toString(), request.getVisitId()));
		
	}

}
