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
import com.hip.feedlistener.fhir.hiTypeParser.DiagnosticReportFHIRParser;
import com.hip.feedlistener.fhir.hiTypeParser.DischargeSummaryFHIRParser;
import com.hip.feedlistener.fhir.hiTypeParser.DocumentReferenceFHIRParser;
import com.hip.feedlistener.fhir.hiTypeParser.HealthDocumentRecordFHIRParser;
import com.hip.feedlistener.fhir.hiTypeParser.ImmunizationRecordFHIRParser;
import com.hip.feedlistener.fhir.hiTypeParser.OPConsultNoteFHIRParser;
import com.hip.feedlistener.fhir.hiTypeParser.PrescriptionFHIRParser;
import com.hip.feedlistener.fhir.parser.DiagnosticReportParser;
import com.hip.feedlistener.fhir.parser.DischargeSummaryParser;
import com.hip.feedlistener.fhir.parser.DocumentReferenceParser;
import com.hip.feedlistener.fhir.parser.HealthDocumentRecordParser;
import com.hip.feedlistener.fhir.parser.ImmunizationRecordParser;
import com.hip.feedlistener.fhir.parser.OPConsultNoteParser;
import com.hip.feedlistener.fhir.parser.PrescriptionParser;
import com.hip.feedlistener.fhir.parser.WellnessRecordParser;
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
				//bundle = DiagnosticReportParser.populateDiagnosticReportLabBundle(request);
				bundle = DiagnosticReportFHIRParser.populateDiagnosticReportBundle(request);
				break;
			case DISCHARGE_SUMMARY:
				//bundle = DischargeSummaryParser.populateDischargeSummaryBundle(request);
				bundle= DischargeSummaryFHIRParser.populateDischargeSummaryBundle(request);
				break;
			case OP_CONSULTATION:
				//bundle= OPConsultNoteParser.populateOPConsultNoteBundle(request);
				bundle = OPConsultNoteFHIRParser.populateOPConsultNoteBundle(request);
				break;
			case PRESCRIPTION:
				//bundle= PrescriptionParser.populatePrescriptionBundle(request);
				bundle= PrescriptionFHIRParser.populatePrescriptionBundle(request);
				break;
			case DOCUMENT_REFERENCE:
				//bundle= DocumentReferenceParser.populateDocumentReferenceBundle(request);
				bundle= DocumentReferenceFHIRParser.populateDocumentReferenceBundle(request);
				break;
			case HEALTH_DOCUMENT_RECORD:
				//bundle= HealthDocumentRecordParser.populateHealthDocumentRecordBundle(request);
				bundle= HealthDocumentRecordFHIRParser.populateHealthDocumentRecordBundle(request);
				break;
			case IMMUNIZATION_RECORD:
				//bundle= ImmunizationRecordParser.populateImmunizationRecordBundle(request);
				bundle = ImmunizationRecordFHIRParser.populateImmunizationRecordBundle(request);
				break;
			case WELLNESS_RECORD:
				bundle= WellnessRecordParser.populateWellnessRecordBundle(request);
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
					//.patientId(request.getPatient().getPatientId())
					.patientId(request.getPatient().getAbhaNumber())
					.fhirBundle(ctx.newJsonParser().encodeResourceToString(bundle))
					.build();
		rabbitTemplate.convertAndSend(exchange, fhirDataRoutingKey, data);
		
		}
		
		// Data indexing on HIP wrapper module
		logger.info("================Data indexing on HIP wrapper module=================");
		careContextService.indexCareContext(request);
		patientDataReadFlagPublisher.broadcastReadFlagUpdate(new FlagUpdater(request.getId().toString(), request.getVisitId()));
		
	}


}
