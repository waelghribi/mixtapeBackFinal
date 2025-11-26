package com.poulina.service.kafka;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class KafkaMetaData {

	private String uid = UUID.randomUUID().toString();

	private String correlationId = UUID.randomUUID().toString();

	private KafkaSource kafkaSource;

	private long timestamp = System.currentTimeMillis();

}
