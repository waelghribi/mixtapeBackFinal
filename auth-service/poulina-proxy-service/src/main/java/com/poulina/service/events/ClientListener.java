package com.poulina.service.events;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.poulina.dto.CreateUserRequest;
import com.poulina.dto.RequestRegisterFromKafka;
import com.poulina.service.kafka.KafkaMessage;
import com.poulina.service.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@Slf4j
@RequiredArgsConstructor
public class ClientListener {

	private final UserService userService;

	private final ObjectMapper objectMapper;

	@KafkaListener(topics = "${spring.kafka.topic.register}", groupId = "${spring.kafka.consumer.group-id}")
	public void listenClientMessage(ConsumerRecord<String, String> consumerRecord) {
		String messageValue = consumerRecord.value();
		log.info("Message received from client-topic: {}", messageValue);
		try {
			processRegisterMessage(messageValue);
		}
		catch (Exception e) {
			log.error("Error while reading JSON message payload: {}", e.getMessage());
		}
	}

	public void processRegisterMessage(String messageValue) {
		try {
			RequestRegisterFromKafka request = objectMapper.readValue(messageValue, RequestRegisterFromKafka.class);
			CreateUserRequest createUserRequest = new CreateUserRequest(
                    request.email(),          // email
                    request.fullName(),       // nom
                    request.password(),       // motDePasse
                    request.password(),       // reMotDePasse

                    request.rolesIds()        // liste IDs rôles
            );
			userService.saveUser(createUserRequest);
			log.info("User Created successfully!");
		}
		catch (IOException e) {
			log.error("Error parsing Kafka message: {}", e.getMessage());
		}
		catch (Exception e) {
			log.error("Unexpected error: {}", e.getMessage());
		}

	}

}
