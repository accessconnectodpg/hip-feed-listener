package com.hip.feedlistener.rabbit;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class RabbitMQConfig {

	@Value("${rabbitmq.exchange.name}")
	private String exchange;

	@Value("${rabbitmq.patient.data.request.queue.name}")
	private String patientDataRequestQueue;

	@Value("${rabbitmq.patient.data.request.routing.key}")
	private String patientDataRequestRoutingKey;
	
	@Value("${rabbitmq.listener.fhir.data.queue.name}")
	private String patientDataRequestFhirQueue;

	@Value("${rabbitmq.listener.fhir.data.queue.routing.key}")
	private String patientDataRequestFhirRoutingKey;
	
	@Value("${rabbitmq.read.flag.update.queue.name}")
	private String readFlagUpdateQueue;

	@Value("${rabbitmq.read.flag.update.routing.key}")
	private String readFlagUpdateRoutingKey;
	
	@Value("${rabbitmq.link.status.update.queue.name}")
	private String linkStatusUpdateQueue;

	@Value("${rabbitmq.link.status.update.routing.key}")
	private String linkStatusUpdateRoutingKey;
	
	@Value("${rabbitmq.fhir.data.delete.queue}")
    private String hiuDeleteQueue;

    @Value("${rabbitmq.fhir.data.delete.routing.key}")
    private String hiuDeleteRoutingKey;
    
    @Value("${rabbitmq.patient.data.error.routing.key}")
    private String patientDataErrorRoutingKey;

    @Value("${rabbitmq.patient.data.error.queue}")
    private String patientDataErrorQueue;

	@Bean
	public Queue patientDataRequestQueue() {
		return new Queue(patientDataRequestQueue);
	}
	
	@Bean
	public Queue patientDataRequestFhirQueue() {
		return new Queue(patientDataRequestFhirQueue);
	}
	
	@Bean
	public Queue readFlagUpdateQueue() {
		return new Queue(readFlagUpdateQueue);
	}
	
	@Bean
	public Queue linkStatusUpdateQueue() {
		return new Queue(linkStatusUpdateQueue);
	}
	
	@Bean
    public Queue hiuDeleteQueue(){
        return new Queue(hiuDeleteQueue);
    }
	
	@Bean
	public Queue patientDataErrorQueue() {
		return new Queue(patientDataErrorQueue);
	}
	

	@Bean
	public TopicExchange exchange() {
		return new TopicExchange(exchange);
	}

	@Bean
	public Binding patientDataRequestBinding() {
		return BindingBuilder.bind(patientDataRequestQueue()).to(exchange()).with(patientDataRequestRoutingKey);
	}
	
	@Bean
	public Binding fhirDataRequestBinding() {
		return BindingBuilder.bind(patientDataRequestFhirQueue()).to(exchange()).with(patientDataRequestFhirRoutingKey);
	}
	
	@Bean
	public Binding linkStatusUpdateBinding() {
		return BindingBuilder.bind(linkStatusUpdateQueue()).to(exchange()).with(linkStatusUpdateRoutingKey);
	}
	
	@Bean
	public Binding readFlagUpdateBinding() {
		return BindingBuilder.bind(readFlagUpdateQueue()).to(exchange()).with(readFlagUpdateRoutingKey);
	}
	
	@Bean
	public Binding patientDataErrorBinding() {
		return BindingBuilder.bind(patientDataErrorQueue()).to(exchange()).with(patientDataErrorRoutingKey);
	}
	
	@Bean
    public Binding fhirDataDeleteBinding(){
        return BindingBuilder
                .bind(hiuDeleteQueue())
                .to(exchange())
                .with(hiuDeleteRoutingKey);
    }

	@Bean
	public MessageConverter converter() {
		return new Jackson2JsonMessageConverter();
	}

	@Bean
	public AmqpTemplate template(ConnectionFactory connectionFactory) {
		final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
		rabbitTemplate.setMessageConverter(converter());
		return rabbitTemplate;
	}

}
