package com.example.rlo_svc_api.offering.dto;

import java.util.List;

public record PersonListResponse(int count, List<PersonResponse> items) {

	public static PersonListResponse of(List<PersonResponse> persons) {
		return new PersonListResponse(persons.size(), persons);
	}
}

