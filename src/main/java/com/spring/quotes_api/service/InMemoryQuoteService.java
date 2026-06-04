package com.spring.quotes_api.service;

import com.spring.quotes_api.exception.QuoteNotFoundException;
import com.spring.quotes_api.model.Quote;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Profile("dev")
public class InMemoryQuoteService implements QuoteService {

    private final List<Quote> quotes = new ArrayList<>();
    private final AtomicLong counter = new AtomicLong();
    private final Random random = new Random();

    public InMemoryQuoteService() {
        // Initialize with some quotes
        addQuote(new Quote(null, "The only way to do great work is to love what you do.", "Steve Jobs"));
        addQuote(new Quote(null, "Innovation distinguishes between a leader and a follower.", "Steve Jobs"));
        addQuote(new Quote(null, "Stay hungry, stay foolish.", "Steve Jobs"));
        addQuote(new Quote(null, "Your time is limited, so don't waste it living someone else's life.", "Steve Jobs"));
    }

    @Override
    public List<Quote> getAllQuotes() {
        return new ArrayList<>(quotes);
    }

    @Override
    public Quote getRandomQuote() {
        if (quotes.isEmpty()) {
            throw new QuoteNotFoundException("No quotes available");
        }
        return quotes.get(random.nextInt(quotes.size()));
    }

    @Override
    public Quote getQuoteById(Long id) {
        return quotes.stream()
                .filter(q -> q.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new QuoteNotFoundException("Quote with ID " + id + " not found"));
    }

    @Override
    public Quote addQuote(Quote quote) {
        Quote newQuote = new Quote(counter.incrementAndGet(), quote.text(), quote.author());
        quotes.add(newQuote);
        return newQuote;
    }

    @Override
    public void deleteQuote(Long id) {
        boolean removed = quotes.removeIf(q -> q.id().equals(id));
        if (!removed) {
            throw new QuoteNotFoundException("Quote with ID " + id + " not found");
        }
    }
}
