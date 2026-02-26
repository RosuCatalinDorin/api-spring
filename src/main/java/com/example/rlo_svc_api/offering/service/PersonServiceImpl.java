package com.example.rlo_svc_api.offering.service;

import com.example.rlo_svc_api.offering.Person;
import com.example.rlo_svc_api.offering.repository.PersonRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PersonServiceImpl implements PersonService {

	private final PersonRepository personRepository;

	public PersonServiceImpl(PersonRepository personRepository) {
		this.personRepository = personRepository;
	}

	@Override
	public List<Person> findAll() {
		return personRepository.findAll();
	}

	@Override
	public Optional<Person> findById(Long id) {
		return personRepository.findById(id);
	}

	@Override
	public Person create(Person person) {
		person.setId(null);
		return personRepository.save(person);
	}

	@Override
	public Optional<Person> update(Long id, Person person) {
		return personRepository.findById(id)
				.map(existing -> {
					existing.setName(person.getName());
					existing.setEmail(person.getEmail());
					return personRepository.save(existing);
				});
	}
}
