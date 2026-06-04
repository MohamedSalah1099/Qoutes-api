package com.spring.quotes_api.service;

import com.spring.quotes_api.model.Quote;
import java.util.List;

public interface QuoteService {
    List<Quote> getAllQuotes();

    Quote getRandomQuote();

    Quote getQuoteById(Long id);

    Quote addQuote(Quote quote);

    void deleteQuote(Long id);
}
