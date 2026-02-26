package com.example.rlo_svc_api.offering.service;

import com.example.rlo_svc_api.offering.Person;

import java.util.List;
import java.util.Optional;

public interface PersonService {

	List<Person> findAll();

	Optional<Person> findById(Long id);

	Person create(Person person);

	Optional<Person> update(Long id, Person person);
}
