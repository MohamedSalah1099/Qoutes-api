package com.spring.quotes_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.spring.quotes_api.model.Quote;
import com.spring.quotes_api.service.QuoteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(QuoteController.class)
@ActiveProfiles("dev")
class QuoteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QuoteService quoteService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllQuotes_ShouldReturnList() throws Exception {
        when(quoteService.getAllQuotes()).thenReturn(List.of(
                new Quote(1L, "Text 1", "Author 1")));

        mockMvc.perform(get("/quotes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].text").value("Text 1"));
    }

    @Test
    void getQuoteById_ShouldReturnQuote() throws Exception {
        when(quoteService.getQuoteById(1L)).thenReturn(new Quote(1L, "Text 1", "Author 1"));

        mockMvc.perform(get("/quotes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Text 1"));
    }

    @Test
    void addQuote_ShouldReturnCreated() throws Exception {
        Quote inputQuote = new Quote(null, "New Text", "New Author");
        Quote savedQuote = new Quote(1L, "New Text", "New Author");
        when(quoteService.addQuote(any(Quote.class))).thenReturn(savedQuote);

        mockMvc.perform(post("/quotes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inputQuote)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.text").value("New Text"));
    }

    @Test
    void addQuote_ShouldReturnBadRequest_WhenInvalid() throws Exception {
        Quote invalidQuote = new Quote(null, "", "");

        mockMvc.perform(post("/quotes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidQuote)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteQuote_ShouldReturnNoContent() throws Exception {
        doNothing().when(quoteService).deleteQuote(1L);

        mockMvc.perform(delete("/quotes/1"))
                .andExpect(status().isNoContent());
    }
}
