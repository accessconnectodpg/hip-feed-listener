package com.hip.feedlistener.rabbit;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.ahi.fhir.model.request.FhirDataBundle;
import com.ahi.fhir.utils.DateUtils;
import com.hip.feedlistener.fhir.writer.ErrorReportPayload;
//import com.hip.feedlistener.fhir.writer.FhirWriter;
import com.hip.feedlistener.service.FhirBundleIO;

@Component
public class FhirDataConsumer {
	
	//@Autowired
	//private FhirWriter fhirWriter; 
	// ADD
	@Autowired
	private FhirBundleIO fhirBundleIO;
	
	@Value("${rabbitmq.exchange.name}")
	private String exchange;
	
	@Value("${rabbitmq.patient.data.error.routing.key}")
	private String errorRoutingKey;
	
	@Autowired
	private RabbitTemplate rabbitTemplate;
	
	private static final Logger logger = LoggerFactory.getLogger(FhirDataConsumer.class);
	
	@RabbitListener(queues = { "${rabbitmq.listener.fhir.data.queue.name}" })
	public void receiveMessage(FhirDataBundle data) {
		//logger.info("Data received is: {}" , data.toString());
		try {
		//fhirWriter.writeFhir(data);
			// HIP write (visit-mode): consentId = null, abha = patientId/healthId
			fhirBundleIO.write(
				    data.getHipId(),        // facilityId (HIP)
				    null,                   // consentId (visit-mode)
				    data.getContextId(),    // visitId
				    data.getHiType(),       // hiType (String)
				    data.getPatientId(),    // abhaAddress / healthId
				    "hip-feed-listener",    // producer tag
				    "R4",                   // FHIR version
				    data.getFhirBundle()    // actual Bundle JSON
				);
			
		}catch(Exception e) {
			ErrorReportPayload payload = new ErrorReportPayload();
            payload.setErrorId(UUID.randomUUID().toString());
            payload.setMessage("Error creating FHIR bundle for visit: " + e.getMessage() + " "+
            "PatientRegistrationNumber: "+data.getPatientId() + " "+ "for VisitNumber: "+ data.getContextId());
            payload.setPath("Listener FHIR bundle.");
            payload.setRequestId(UUID.randomUUID().toString());
            payload.setTimestamp(DateUtils.getTimeStampIso());
            payload.setFacilityId(data.getHipId());
            rabbitTemplate.convertAndSend(exchange, errorRoutingKey, payload);
		}
	}
	

}
