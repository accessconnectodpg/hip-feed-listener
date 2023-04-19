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

	@Bean
	public Queue patientDataRequestQueue() {
		return new Queue(patientDataRequestQueue);
	}

	@Bean
	public TopicExchange exchange() {
		return new TopicExchange(exchange);
	}

	@Bean
	public Binding fhirDataRequestBinding() {
		return BindingBuilder.bind(patientDataRequestQueue()).to(exchange()).with(patientDataRequestRoutingKey);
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
