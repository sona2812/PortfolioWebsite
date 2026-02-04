package com.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class AlphaVantageService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${alphavantage.api.key}")
    private String apiKey;

    /**
     * Fetch the latest stock price for the given symbol using Alpha Vantage GLOBAL_QUOTE.
     */
    public Double getLivePrice(String symbol) {
        String url = String.format(
                "https://www.alphavantage.co/query?function=GLOBAL_QUOTE&symbol=%s&apikey=%s",
                symbol,
                apiKey
        );

        @SuppressWarnings("unchecked")
        Map<String, Object> response = restTemplate.getForObject(url, Map.class);
        if (response == null || !response.containsKey("Global Quote")) {
            throw new RuntimeException("No Global Quote data returned from Alpha Vantage for symbol: " + symbol);
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> quote = (Map<String, Object>) response.get("Global Quote");
        Object priceObj = quote.get("05. price");
        if (priceObj == null) {
            throw new RuntimeException("No price field in Alpha Vantage response for symbol: " + symbol);
        }

        try {
            return Double.valueOf(priceObj.toString());
        } catch (NumberFormatException ex) {
            throw new RuntimeException("Unable to parse price from Alpha Vantage response for symbol: " + symbol, ex);
        }
    }
}

