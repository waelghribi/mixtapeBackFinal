package com.poulina.service.kafka;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class KafkaMessage<T> {

	private KafkaMetaData metadata;

	private T payload;

}
