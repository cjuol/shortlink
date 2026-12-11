package com.cjuol.shortlink.event;

import com.cjuol.shortlink.config.RabbitConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class ClickPublisher {

    private final RabbitTemplate rabbitTemplate;

    public ClickPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(ClickEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitConfig.CLICK_EXCHANGE,
                RabbitConfig.CLICK_ROUTING_KEY,
                event
        );
    }
}
