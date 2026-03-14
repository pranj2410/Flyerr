package com.flight;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class FlightControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void listsSeededFlights() throws Exception {
		mockMvc.perform(get("/api/flights"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$", hasSize(8)))
				.andExpect(jsonPath("$[0].flightName").value("INDIGO"));
	}

	@Test
	void fetchesFlightByPathVariableId() throws Exception {
		mockMvc.perform(get("/api/flight/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.flightName").value("INDIGO"))
				.andExpect(jsonPath("$.source").value("CCU"));
	}

	@Test
	void fetchesFlightByRequestParamId() throws Exception {
		mockMvc.perform(get("/api/flight").param("id", "2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.flightName").value("VISTARA"))
				.andExpect(jsonPath("$.destination").value("MUM"));
	}

	@Test
	void returnsNotFoundWhenFlightDoesNotExist() throws Exception {
		mockMvc.perform(get("/api/flight/999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("flight is not available:999"));
	}

	@Test
	void returnsNotFoundForMissingFlightRequestParamLookup() throws Exception {
		mockMvc.perform(get("/api/flight").param("id", "999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("flight is not available:999"));
	}

	@Test
	void createsUpdatesAndDeletesFlight() throws Exception {
		String newFlight = """
				{
				  "flightName": "AKASA",
				  "source": "PNQ",
				  "destination": "GOI",
				  "price": 4200
				}
				""";

		mockMvc.perform(post("/api/flight")
				.contentType(MediaType.APPLICATION_JSON)
				.content(newFlight))
				.andExpect(status().isCreated());

		mockMvc.perform(get("/api/flights"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(9)))
				.andExpect(jsonPath("$[8].flightName").value("AKASA"));

		String updatedFlight = """
				{
				  "flightName": "AKASA AIR",
				  "source": "PNQ",
				  "destination": "GOI",
				  "price": 4500
				}
				""";

		mockMvc.perform(put("/api/flight/9")
				.contentType(MediaType.APPLICATION_JSON)
				.content(updatedFlight))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.flightName").value("AKASA AIR"));

		mockMvc.perform(get("/api/flight/9"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.price").value(4500));

		mockMvc.perform(delete("/api/flight/9"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.flightName").value("AKASA AIR"));

		mockMvc.perform(get("/api/flights"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(8)));
	}

	@Test
	void returnsNotFoundWhenUpdatingOrDeletingMissingFlight() throws Exception {
		String updatedFlight = """
				{
				  "flightName": "UNKNOWN",
				  "source": "AAA",
				  "destination": "BBB",
				  "price": 999
				}
				""";

		mockMvc.perform(put("/api/flight/999")
				.contentType(MediaType.APPLICATION_JSON)
				.content(updatedFlight))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("flight is not available:999"));

		mockMvc.perform(delete("/api/flight/999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("flight is not available:999"));
	}
}
