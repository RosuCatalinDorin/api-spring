package com.example.rlo_svc_api.offering.controller;

import com.example.rlo_svc_api.offering.Person;
import com.example.rlo_svc_api.offering.dto.ErrorResponse;
import com.example.rlo_svc_api.offering.dto.PersonListResponse;
import com.example.rlo_svc_api.offering.dto.PersonResponse;
import com.example.rlo_svc_api.offering.service.PersonService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/persons")
public class PersonController {

	private final PersonService personService;

	public PersonController(PersonService personService) {
		this.personService = personService;
	}

	@GetMapping
	public ResponseEntity<PersonListResponse> getAll() {
		List<PersonResponse> persons = personService.findAll().stream()
				.map(this::toResponse)
				.toList();
		return ResponseEntity.ok(PersonListResponse.of(persons));
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> getById(@PathVariable Long id) {
		return personService.findById(id)
				.map(p -> ResponseEntity.ok((Object) toResponse(p)))
				.orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(new ErrorResponse(404, "Person not found with id: " + id)));
	}

	@PostMapping
	public ResponseEntity<PersonResponse> create(@RequestBody PersonRequest request) {
		Person person = new Person();
		person.setName(request.name());
		person.setEmail(request.email());
		Person created = personService.create(person);
		return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
	}

	@PutMapping("/{id}")
	public ResponseEntity<?> update(@PathVariable Long id, @RequestBody PersonRequest request) {
		Person person = new Person();
		person.setId(id);
		person.setName(request.name());
		person.setEmail(request.email());
		return personService.update(id, person)
				.map(p -> ResponseEntity.ok((Object) toResponse(p)))
				.orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ErrorResponse(404, "Person not found with id: " + id)));
	}

	private PersonResponse toResponse(Person person) {
		return new PersonResponse(person.getId(), person.getName(), person.getEmail());
	}

	public record PersonRequest(String name, String email) {
	}
}
