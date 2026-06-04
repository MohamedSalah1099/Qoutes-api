package com.spring.quotes_api.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.spring.quotes_api.model.Quote;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileQuoteServiceTest {

    private FileQuoteService quoteService;
    private ObjectMapper objectMapper;
    private File tempFile;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() throws IOException {
        objectMapper = new ObjectMapper();
        tempFile = tempDir.resolve("quotes.json").toFile();
        quoteService = new FileQuoteService(tempFile.getAbsolutePath(), objectMapper);
    }

    @Test
    void addQuote_ShouldSaveToFile() throws IOException {
        Quote newQuote = new Quote(null, "Test Text", "Test Author");
        quoteService.addQuote(newQuote);

        assertTrue(tempFile.exists());
        List<Quote> quotesFromFile = objectMapper.readValue(tempFile,
                objectMapper.getTypeFactory().constructCollectionType(List.class, Quote.class));
        assertFalse(quotesFromFile.isEmpty());
        assertEquals("Test Text", quotesFromFile.get(0).text());
    }

    @Test
    void getAllQuotes_ShouldLoadFromFile() throws IOException {
        Quote newQuote = new Quote(null, "Test Text", "Test Author");
        quoteService.addQuote(newQuote);

        // Create a new service instance to load from the same file
        FileQuoteService secondService = new FileQuoteService(tempFile.getAbsolutePath(), objectMapper);
        List<Quote> quotes = secondService.getAllQuotes();

        assertEquals(1, quotes.size());
        assertEquals("Test Text", quotes.get(0).text());
    }

    @Test
    void deleteQuote_ShouldUpdateFile() throws IOException {
        Quote q = quoteService.addQuote(new Quote(null, "T1", "A1"));
        quoteService.deleteQuote(q.id());

        List<Quote> quotesFromFile = objectMapper.readValue(tempFile,
                objectMapper.getTypeFactory().constructCollectionType(List.class, Quote.class));
        assertTrue(quotesFromFile.isEmpty());
    }
}
