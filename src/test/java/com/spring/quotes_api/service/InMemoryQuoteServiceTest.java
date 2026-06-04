package com.spring.quotes_api.service;

import com.spring.quotes_api.exception.QuoteNotFoundException;
import com.spring.quotes_api.model.Quote;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryQuoteServiceTest {

    private InMemoryQuoteService quoteService;

    @BeforeEach
    void setUp() {
        quoteService = new InMemoryQuoteService();
    }

    @Test
    void getAllQuotes_ShouldReturnInitialQuotes() {
        List<Quote> quotes = quoteService.getAllQuotes();
        assertFalse(quotes.isEmpty());
        assertEquals(4, quotes.size());
    }

    @Test
    void getQuoteById_ShouldReturnQuote_WhenIdExists() {
        Quote quote = quoteService.getQuoteById(1L);
        assertNotNull(quote);
        assertEquals(1L, quote.id());
    }

    @Test
    void getQuoteById_ShouldThrowException_WhenIdDoesNotExist() {
        assertThrows(QuoteNotFoundException.class, () -> quoteService.getQuoteById(99L));
    }

    @Test
    void addQuote_ShouldAddNewQuote() {
        Quote newQuote = new Quote(null, "Test Text", "Test Author");
        Quote savedQuote = quoteService.addQuote(newQuote);

        assertNotNull(savedQuote.id());
        assertEquals("Test Text", savedQuote.text());
        assertEquals("Test Author", savedQuote.author());
        assertEquals(5, quoteService.getAllQuotes().size());
    }

    @Test
    void deleteQuote_ShouldRemoveQuote_WhenIdExists() {
        quoteService.deleteQuote(1L);
        assertEquals(3, quoteService.getAllQuotes().size());
        assertThrows(QuoteNotFoundException.class, () -> quoteService.getQuoteById(1L));
    }

    @Test
    void deleteQuote_ShouldThrowException_WhenIdDoesNotExist() {
        assertThrows(QuoteNotFoundException.class, () -> quoteService.deleteQuote(99L));
    }

    @Test
    void getRandomQuote_ShouldReturnQuote() {
        Quote quote = quoteService.getRandomQuote();
        assertNotNull(quote);
    }
}
