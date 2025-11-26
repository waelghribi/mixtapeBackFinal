package com.poulina.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SearchDto {

	// nom de colum
	private String column;

	// valeur pour rechercher
	private String value;

	// type de valuer (Long / String)
	private String type;

	// join table or no
	private Boolean isJoinTable;

	// nom de table join
	private String joinTable;

	private String logicalOperator;

}
