package com.example.rlo_svc_api.offering.repository;

import com.example.rlo_svc_api.offering.Person;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class OraclePersonRepository implements PersonRepository {

	private final Map<Long, Person> store = new ConcurrentHashMap<>();
	private final AtomicLong idGenerator = new AtomicLong(1);

	@Override
	public Person save(Person person) {
		if (person.getId() == null) {
			person.setId(idGenerator.getAndIncrement());
		}
		store.put(person.getId(), new Person(person.getId(), person.getName(), person.getEmail()));
		return store.get(person.getId());
	}

	@Override
	public Optional<Person> findById(Long id) {
		return Optional.ofNullable(store.get(id));
	}

	@Override
	public List<Person> findAll() {
		return new ArrayList<>(store.values());
	}

	@Override
	public void deleteById(Long id) {
		store.remove(id);
	}
}
