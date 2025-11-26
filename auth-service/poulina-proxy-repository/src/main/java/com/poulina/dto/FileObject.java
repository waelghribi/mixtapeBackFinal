package com.poulina.dto;

import lombok.Data;

@Data
public class FileObject {

	private Long id;

	private String bucket;

	private String key;

	private Long clientId;

}
