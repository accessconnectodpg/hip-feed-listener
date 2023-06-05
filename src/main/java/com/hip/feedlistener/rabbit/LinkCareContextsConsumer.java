package com.hip.feedlistener.rabbit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

import com.ahi.fhir.model.request.FhirDataBundle;
import com.ahi.fhir.model.request.link.WrapperCareContextLinkRequest;

public class LinkCareContextsConsumer {

	@Value("${ahi_rootUrl}")
	private String ahiRootUrl;
	
	@Autowired
	private RestTemplate restTemplate;
	
	private static final Logger logger = LoggerFactory.getLogger(LinkCareContextsConsumer.class);

	@RabbitListener(queues = { "${rabbitmq.link.records.queue.name}" })
	public void receiveMessage(WrapperCareContextLinkRequest linkRequest) {
		logger.info("Data received is: {}", linkRequest.toString());

		String url = ahiRootUrl + "/wrapper/hip/careContext/link";
		try {
			System.out.println(url);
			HttpHeaders headers = new HttpHeaders();
			headers.add("X-HIP-ID", "1234");
			headers.add("Content-Type", "application/json");
			HttpEntity<WrapperCareContextLinkRequest> httpEntity = new HttpEntity<>(linkRequest, headers);

			this.restTemplate.postForEntity(url, httpEntity, String.class);

			System.out.println("====Web hook called====");

		} catch (Exception e) {

			e.printStackTrace();

		}
	}
}
