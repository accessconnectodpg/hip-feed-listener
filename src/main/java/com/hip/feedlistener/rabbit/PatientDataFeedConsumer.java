package com.hip.feedlistener.rabbit;

import java.util.Objects;
import java.util.UUID;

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
import com.ahi.fhir.utils.DateUtils;
import com.hip.feedlistener.fhir.hiTypeParser.DocumentReferenceFHIRParser;
import com.hip.feedlistener.fhir.hospital.DiagnosticReportHospitalParser;
import com.hip.feedlistener.fhir.hospital.DischargeSummaryHospitalParser;
import com.hip.feedlistener.fhir.hospital.HealthDocumentRecordHospitalParser;
import com.hip.feedlistener.fhir.hospital.ImmunizationRecordHospitalParser;
import com.hip.feedlistener.fhir.hospital.InvoiceRecordHospitalParser;
import com.hip.feedlistener.fhir.hospital.OPConsultNoteHospitalParser;
import com.hip.feedlistener.fhir.hospital.PrescriptionHospitalParser;
import com.hip.feedlistener.fhir.hospital.WellnessRecordHospitalParser;
import com.hip.feedlistener.fhir.writer.ErrorReportPayload;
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

	@Value("${rabbitmq.patient.data.error.routing.key}")
	private String errorRoutingKey;
	
	@Autowired
	private PatientDataReadFlagPublisher patientDataReadFlagPublisher;
	
	private static final Logger logger = LoggerFactory.getLogger(PatientDataFeedConsumer.class);

	@RabbitListener(queues = { "${rabbitmq.patient.data.request.queue.name}" })
	public void receiveMessage(CareContextData request) {
		//Consumed the data and converts into FHIR bundles by sending the data to respective parsers 
		try {
		logger.info("Message processed..." + request.getId() +" >>>" + request.getContextId());
		
		Bundle bundle = null;

		switch (request.getHiType()) {
			case DIAGNOSTIC_REPORT:
				bundle = DiagnosticReportHospitalParser.populateDiagnosticReportBundle(request);
				break;
			case DISCHARGE_SUMMARY:
				bundle= DischargeSummaryHospitalParser.populateDischargeSummaryBundle(request);
				break;
			case PRESCRIPTION:
				bundle= PrescriptionHospitalParser.populatePrescriptionBundle(request);
				break;
			case OP_CONSULTATION:
				bundle = OPConsultNoteHospitalParser.populateOPConsultNoteBundle(request);
				break;
			case DOCUMENT_REFERENCE:
				//bundle= DocumentReferenceParser.populateDocumentReferenceBundle(request);
				bundle= DocumentReferenceFHIRParser.populateDocumentReferenceBundle(request);
				break;
			case HEALTH_DOCUMENT_RECORD:
				//bundle= HealthDocumentRecordParser.populateHealthDocumentRecordBundle(request);
				bundle= HealthDocumentRecordHospitalParser.populateHealthDocumentRecordBundle(request);
				break;
			case IMMUNIZATION_RECORD:
				//bundle= ImmunizationRecordParser.populateImmunizationRecordBundle(request);
				bundle = ImmunizationRecordHospitalParser.populateImmunizationRecordBundle(request);
				break;
			case WELLNESS_RECORD:
				bundle= WellnessRecordHospitalParser.populateWellnessRecordBundle(request);
				break;
				
			case INVOICE:
				bundle= InvoiceRecordHospitalParser.populateInvoiceRecordBundle(request);
				break;
					
			default:
				break;

		}
		
	
		
		//After successful bundle creation data is sent to the queue and reader is notified to make the readFlag true for the carecontext
		if(Objects.nonNull(bundle)) {
			
			//logger.info("====Bundle=======" + ctx.newJsonParser().encodeResourceToString(bundle));
			
			FhirDataBundle data = FhirDataBundle.builder()
					.contextId(request.getContextId())
					.hiType(request.getHiType())
					.visitId(request.getContextId())
					//.patientId(request.getPatient().getPatientId())
					.patientId(request.getPatient().getHealthId())
					.fhirBundle(ctx.newJsonParser().encodeResourceToString(bundle))
					.hipId(request.getHipId())
					.build();
			
	//Send data to write the FHIR bundle in the read location FhirDataConsumer is the consumer
		rabbitTemplate.convertAndSend(exchange, fhirDataRoutingKey, data);
		
		}
		
		// Data indexing on HIP wrapper module
		logger.info("================Data indexing on HIP wrapper module=================");
		//careContextService.indexCareContext(request);
		//patientDataReadFlagPublisher.broadcastReadFlagUpdate(new FlagUpdater(request.getId().toString(), request.getVisitId()));
		}catch(Exception e){
			logger.info("Error in bundle for visit: "+ request.getContextId() + " for patient: "+request.getPatient().getPatientReferenceNumber());
			
			ErrorReportPayload payload = new ErrorReportPayload();
            payload.setErrorId(UUID.randomUUID().toString());
            payload.setMessage("Error creating FHIR bundle for visit: " + e.getMessage() + " "+
            "PatientRegistrationNumber: "+request.getPatient().getPatientId() + " "+ "for VisitNumber: "+ request.getContextId());
            payload.setPath("Listener FHIR bundle.");
            payload.setRequestId(UUID.randomUUID().toString());
            payload.setTimestamp(DateUtils.getTimeStampIso());
            payload.setFacilityId(request.getHipId());
          //In case of any error or missing mandatory data fields we send the error to HIP as it has tenant config and it can notify the integrator
            rabbitTemplate.convertAndSend(exchange, errorRoutingKey, payload);
            
            //Read flag true for the errored visit too to prevent sending the error agian and again
            patientDataReadFlagPublisher.broadcastReadFlagUpdate(new FlagUpdater(request.getId().toString(), request.getVisitId()));
		}
	}


}
