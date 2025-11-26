package com.poulina.dto;

import lombok.Data;

import java.util.List;

@Data
public class SearchRequest {

	private List<String> filedName;

	private String value;

}
