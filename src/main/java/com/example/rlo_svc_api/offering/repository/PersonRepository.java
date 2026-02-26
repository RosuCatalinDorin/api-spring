package com.example.rlo_svc_api.offering.repository;

import com.example.rlo_svc_api.offering.Person;

import java.util.List;
import java.util.Optional;

public interface PersonRepository {

	Person save(Person person);

	Optional<Person> findById(Long id);

	List<Person> findAll();

	void deleteById(Long id);
}
