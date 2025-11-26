package com.poulina.service.service.impl;

import com.poulina.dto.SearchDto;
import com.poulina.dto.SearchRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.persistence.criteria.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class FiltersSpecification<T> {

	public List<SearchDto> fillSearchDtoList(Class<?> entityClass, SearchRequest request) {
		List<SearchDto> searchDtoList = new ArrayList<>();
		Field[] fields = entityClass.getDeclaredFields();
		Arrays.stream(fields).forEach(field -> {
			if (request.getFiledName().contains(field.getName())) {
				if (field.isSynthetic()) {
					Field[] fieldsJoinTable = field.getType().getDeclaredFields();
					Arrays.stream(fieldsJoinTable)
						.forEach(fieldJoinTable -> searchDtoList
							.add(new SearchDto(fieldJoinTable.getName(), request.getValue(),
									fieldJoinTable.getType().getSimpleName(), true, field.getName(), "OR")));
				}
				else {
					searchDtoList.add(new SearchDto(field.getName(), request.getValue(),
							field.getType().getSimpleName(), false, null, "OR"));
				}
			}
		});

		return searchDtoList;
	}

	public Specification<T> getSearchSpecification(List<SearchDto> searchDtos) {
		return (root, query, criteriaBuilder) -> {
			List<Predicate> andPredicates = new ArrayList<>();
			List<Predicate> orPredicates = new ArrayList<>();

			DynamicJoin<Object, Object> dynamicJoin = new DynamicJoin<>();
			searchDtos.forEach(requestDto -> {
				Predicate predicate = null;
				if (Boolean.TRUE.equals(requestDto.getIsJoinTable())) {
					Join<Object, Object> join = dynamicJoin.getJoin(requestDto, (Root<Object>) root);
					Path<Object> path = join.get(requestDto.getColumn());
					predicate = criteriaBuilder.like(path.as(String.class), "%" + requestDto.getValue() + "%");
				}
				else {
					predicate = criteriaBuilder.like(root.get(requestDto.getColumn()).as(String.class),
							"%" + requestDto.getValue() + "%");

				}
				if (requestDto.getLogicalOperator().equals("OR")) {
					orPredicates.add(predicate);
				}
				else {
					andPredicates.add(predicate);
				}
			});
			Predicate andCombined = criteriaBuilder.and(andPredicates.toArray(new Predicate[0]));
			Predicate orCombined = criteriaBuilder.or(orPredicates.toArray(new Predicate[0]));
			return criteriaBuilder.and(andCombined, orCombined);
		};
	}

	public static class DynamicJoin<T, R> {

		public Join<T, R> getJoin(SearchDto requestDto, Root<T> root) {
			String joinTableName = Boolean.TRUE.equals(requestDto.getIsJoinTable()) ? requestDto.getJoinTable()
					: requestDto.getColumn();
			try {
				return root.join(joinTableName, JoinType.LEFT);
			}
			catch (IllegalArgumentException e) {
				throw new IllegalArgumentException("Invalid join table name: " + joinTableName, e);
			}
		}

	}

}
