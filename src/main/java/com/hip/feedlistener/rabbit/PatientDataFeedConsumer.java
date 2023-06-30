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

import com.ahi.fhir.enums.HIType;
import com.ahi.fhir.model.integrator.CareContextData;
import com.ahi.fhir.model.request.FhirDataBundle;
import com.ahi.fhir.model.request.FlagUpdater;
import com.ahi.fhir.services.conversion.DischargeSummarySample;
import com.ahi.fhir.services.conversion.HealthDocumentRecordSample;
import com.ahi.fhir.services.conversion.ImmunizationRecordSample;
import com.ahi.fhir.services.conversion.OPConsultNoteSample;
import com.ahi.fhir.services.conversion.PrescriptionSample;
import com.ahi.fhir.services.conversion.WellnessRecordSample;
import com.hip.feedlistener.fhir.parser.DiagnosticReportLabParser;
import com.hip.feedlistener.fhir.parser.DischargeSummaryParser;
import com.hip.feedlistener.service.CareContextService;

import ca.uhn.fhir.context.FhirContext;

@Service
public class PatientDataFeedConsumer {
	
	@Autowired
	private DiagnosticReportLabParser diagnosticReportLabParser;
	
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
		
		//logger.info("Message received is: {}" , request.toString());
		logger.info("Message processed..." + request.getId());
		System.out.println("=========================");
		System.out.println(request.getId());
		//System.out.println(request);
		System.out.println("=========================");
		
		Bundle bundle = null;
		
		switch (request.getHiType()) {
			case DIAGNOSTIC_REPORT:
				bundle = diagnosticReportLabParser.parse(request);
				break;
			case DISCHARGE_SUMMARY:
				bundle = DischargeSummaryParser.populateDischargeSummaryBundle(request);
				break;
			case OP_CONSULTATION:
				OPConsultNoteSample.populateOPConsultNoteBundle();
				break;
			case PRESCRIPTION:
				PrescriptionSample.populatePrescriptionBundle();
				break;
			case DOCUMENT_REFERENCE:
				
				break;
			case HEALTH_DOCUMENT_RECORD:
				HealthDocumentRecordSample.populateHealthDocumentRecordBundle();
				break;
			case IMMUNIZATION_RECORD:
				ImmunizationRecordSample.populateImmunizationRecordBundle();
				break;
			case WELLNESS_RECORD:
				WellnessRecordSample.populateWellnessRecordBundle();
				break;
					
			default:
				break;
		}
		
		
		if(Objects.nonNull(bundle)) {
			
			logger.info("====Bundle=======" + ctx.newJsonParser().encodeResourceToString(bundle));
			
			FhirDataBundle data = FhirDataBundle.builder()
					.contextId(request.getContextId())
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
