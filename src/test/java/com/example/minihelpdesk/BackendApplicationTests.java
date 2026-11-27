package com.example.minihelpdesk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.example.minihelpdesk.repository.CommentRepository;
import com.example.minihelpdesk.repository.TicketRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BackendApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private CommentRepository commentRepository;

    @BeforeEach
    void clearTestDatabase() {
        commentRepository.deleteAllInBatch();
        ticketRepository.deleteAllInBatch();
    }

    @Test
    void ticketLifecyclePersistsChangesAndDeletesComments() throws Exception {
        MvcResult result = mvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Login failure",
                                  "description": "Unable to log in"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andReturn();

        String location = result.getResponse().getHeader("Location");

        assertThat(location).isNotNull();

        Long ticketId = Long.valueOf(
                location.substring(location.lastIndexOf('/') + 1)
        );

        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Login failure"));

        mvc.perform(put(location)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Login failure",
                                  "description": "Investigating the issue",
                                  "status": "IN_PROGRESS"
                                }
                                """))
                .andExpect(status().isOk());

        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mvc.perform(post(location + "/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "body": "Investigation started"
                                }
                                """))
                .andExpect(status().isCreated());

        mvc.perform(get(location + "/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].body")
                        .value("Investigation started"));

        assertThat(commentRepository.count()).isEqualTo(1L);

        mvc.perform(delete(location))
                .andExpect(status().isNoContent());

        assertThat(ticketRepository.existsById(ticketId)).isFalse();
        assertThat(commentRepository.count()).isZero();

        mvc.perform(get(location))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidTicketReturnsFieldErrorsWithoutSaving() throws Exception {
        mvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "description": "Valid description"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title")
                        .value("Title is required"));

        assertThat(ticketRepository.count()).isZero();
    }

    @Test
    void missingTicketReturnsStructuredError() throws Exception {
        mvc.perform(get("/api/tickets/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Ticket not found with id: 999999"));
    }

}
