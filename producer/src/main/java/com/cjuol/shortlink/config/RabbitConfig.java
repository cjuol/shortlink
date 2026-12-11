package com.cjuol.shortlink.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * Declares the RabbitMQ topology for click events: a direct exchange bound to a durable queue.
 */
@Configuration
public class RabbitConfig {

    public static final String CLICK_EXCHANGE = "shortlink.clicks";
    public static final String CLICK_QUEUE = "shortlink.clicks.aggregate";
    public static final String CLICK_ROUTING_KEY = "click";

    @Bean
    public DirectExchange clickExchange() {
        return new DirectExchange(CLICK_EXCHANGE, true, false);
    }

    @Bean
    public Queue clickQueue() {
        return new Queue(CLICK_QUEUE, true);
    }

    @Bean
    public Binding clickBinding(Queue clickQueue, DirectExchange clickExchange) {
        return BindingBuilder.bind(clickQueue).to(clickExchange).with(CLICK_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return new Jackson2JsonMessageConverter(mapper);
    }
}
