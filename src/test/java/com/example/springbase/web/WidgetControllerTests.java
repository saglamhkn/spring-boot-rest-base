package com.example.springbase.web;

import com.example.springbase.TestcontainersConfiguration;
import com.example.springbase.repository.WidgetRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class WidgetControllerTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @Autowired
    WidgetRepository repository;

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    @Test
    void createReadDelete() throws Exception {
        var body = json.writeValueAsString(Map.of("name", "Sprocket", "description", "shiny"));

        var created = mvc.perform(post("/api/v1/widgets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Sprocket"))
                .andReturn();

        Long id = json.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(get("/api/v1/widgets/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("shiny"));

        mvc.perform(delete("/api/v1/widgets/{id}", id))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/v1/widgets/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void validationFailsForBlankName() throws Exception {
        var body = json.writeValueAsString(Map.of("name", "", "description", "x"));
        mvc.perform(post("/api/v1/widgets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.violations[0].field").value("name"));
    }
}
