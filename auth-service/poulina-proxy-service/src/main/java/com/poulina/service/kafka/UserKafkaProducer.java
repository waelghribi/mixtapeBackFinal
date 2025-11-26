package com.poulina.service.kafka;

import com.poulina.dto.UserUpdatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserKafkaProducer {

    private final KafkaTemplate<String, UserUpdatedEvent> kafkaTemplate;

    private static final String TOPIC = "user-updated-topic";

    public void sendUserUpdatedEvent(UserUpdatedEvent event) {
        kafkaTemplate.send(TOPIC, event);
    }
}