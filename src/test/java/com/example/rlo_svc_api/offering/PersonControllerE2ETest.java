package com.example.rlo_svc_api.offering;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PersonControllerE2ETest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Nested
	@DisplayName("GET /api/persons")
	class GetAll {

		@Test
		void returns200AndList() throws Exception {
			mockMvc.perform(get("/api/persons"))
					.andExpect(status().isOk())
					.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
					.andExpect(jsonPath("$").isArray());
		}
	}

	@Nested
	@DisplayName("GET /api/persons/{id}")
	class GetById {

		@Test
		void whenNotFound_returns404() throws Exception {
			mockMvc.perform(get("/api/persons/99999"))
					.andExpect(status().isNotFound());
		}

		@Test
		void whenExists_returns200AndBody() throws Exception {
			// POST one person
			Map<String, String> body = Map.of("name", "E2E User", "email", "e2e@test.com");
			MvcResult createResult = mockMvc.perform(post("/api/persons")
							.contentType(MediaType.APPLICATION_JSON)
							.content(objectMapper.writeValueAsString(body)))
					.andExpect(status().isCreated())
					.andExpect(jsonPath("$.id").exists())
					.andExpect(jsonPath("$.name").value("E2E User"))
					.andExpect(jsonPath("$.email").value("e2e@test.com"))
					.andReturn();

			Person created = objectMapper.readValue(createResult.getResponse().getContentAsString(), Person.class);

			// GET by id
			mockMvc.perform(get("/api/persons/" + created.getId()))
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.name").value("E2E User"))
					.andExpect(jsonPath("$.email").value("e2e@test.com"));
		}
	}

	@Nested
	@DisplayName("POST /api/persons")
	class Create {

		@Test
		void createsPerson_returns201AndBody() throws Exception {
			Map<String, String> body = Map.of("name", "Post Test", "email", "post@test.com");
			mockMvc.perform(post("/api/persons")
							.contentType(MediaType.APPLICATION_JSON)
							.content(objectMapper.writeValueAsString(body)))
					.andExpect(status().isCreated())
					.andExpect(jsonPath("$.id").exists())
					.andExpect(jsonPath("$.name").value("Post Test"))
					.andExpect(jsonPath("$.email").value("post@test.com"));
		}
	}

	@Nested
	@DisplayName("PUT /api/persons/{id}")
	class Update {

		@Test
		void whenNotFound_returns404() throws Exception {
			Map<String, String> body = Map.of("name", "Updated", "email", "upd@test.com");
			mockMvc.perform(put("/api/persons/99999")
							.contentType(MediaType.APPLICATION_JSON)
							.content(objectMapper.writeValueAsString(body)))
					.andExpect(status().isNotFound());
		}

		@Test
		void whenExists_updatesAndReturns200() throws Exception {
			// create
			Map<String, String> createBody = Map.of("name", "Before", "email", "before@test.com");
			MvcResult createResult = mockMvc.perform(post("/api/persons")
							.contentType(MediaType.APPLICATION_JSON)
							.content(objectMapper.writeValueAsString(createBody)))
					.andExpect(status().isCreated())
					.andReturn();
			Person created = objectMapper.readValue(createResult.getResponse().getContentAsString(), Person.class);
			Long id = created.getId();

			// update
			Map<String, String> updateBody = Map.of("name", "After Put", "email", "after@test.com");
			mockMvc.perform(put("/api/persons/" + id)
							.contentType(MediaType.APPLICATION_JSON)
							.content(objectMapper.writeValueAsString(updateBody)))
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.name").value("After Put"))
					.andExpect(jsonPath("$.email").value("after@test.com"));

			// verify via GET
			mockMvc.perform(get("/api/persons/" + id))
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.name").value("After Put"));
		}
	}
}
