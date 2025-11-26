package com.poulina.service.events;

import com.poulina.service.kafka.KafkaMessage;
import com.poulina.service.kafka.KafkaMetaData;
import com.poulina.service.kafka.KafkaSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventEmitter {

	private final KafkaTemplate<String, Object> kafkaTemplate;

	@Value("${spring.application.name}")
	private String appName;

	@Value("${spring.application.domain}")
	private String domain;

	public void sendEvent(Object payload, String topic) {
		KafkaMessage<Object> kafkaMessage = new KafkaMessage<>();
		KafkaMetaData metadata = new KafkaMetaData();
		metadata.setKafkaSource(new KafkaSource(appName, domain));
		kafkaMessage.setMetadata(metadata);
		kafkaMessage.setPayload(payload);
		kafkaTemplate.send(topic, kafkaMessage);
		log.info("Event sent to topic {} => {}", topic, kafkaMessage);
	}

}