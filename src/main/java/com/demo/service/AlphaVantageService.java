package com.demo.service;

<<<<<<< HEAD
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
=======
>>>>>>> 08b183fb1d72b6ae390d15939fb3e77f5492cea4
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

<<<<<<< HEAD
import java.util.HashMap;
=======
>>>>>>> 08b183fb1d72b6ae390d15939fb3e77f5492cea4
import java.util.Map;

@Service
public class AlphaVantageService {

<<<<<<< HEAD
    @Value("${alphavantage.api.key:66AYB49UART2W1JY}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String BASE_URL = "https://www.alphavantage.co/query";

    // Cache to avoid hitting rate limits (Simple in-memory cache)
    // Map<Symbol, QuoteData>
    private final Map<String, QuoteData> cache = new HashMap<>();
    private final Map<String, Long> lastFetchTime = new HashMap<>();
    private final long CACHE_DURATION_MS = 60000; // 1 minute cache

    public static class QuoteData {
        public double price;
        public double changePercent;
        public double previousClose;

        public QuoteData(double price, double changePercent, double previousClose) {
            this.price = price;
            this.changePercent = changePercent;
            this.previousClose = previousClose;
        }
    }

    public QuoteData getStockQuote(String symbol) {
        long now = System.currentTimeMillis();
        if (cache.containsKey(symbol) && lastFetchTime.containsKey(symbol)) {
            if (now - lastFetchTime.get(symbol) < CACHE_DURATION_MS) {
                return cache.get(symbol);
            }
        }

        try {
            String url = String.format("%s?function=GLOBAL_QUOTE&symbol=%s&apikey=%s", BASE_URL, symbol, apiKey);
            String response = restTemplate.getForObject(url, String.class);

            JsonNode root = objectMapper.readTree(response);
            JsonNode quote = root.path("Global Quote");

            if (quote.isMissingNode() || quote.isEmpty()) {
                // If API limit reached or invalid symbol, return null or cached value if
                // available
                if (cache.containsKey(symbol))
                    return cache.get(symbol);
                return null; // Or throw exception
            }

            double price = Double.parseDouble(quote.get("05. price").asText());
            String changePercentStr = quote.get("10. change percent").asText().replace("%", "");
            double changePercent = Double.parseDouble(changePercentStr);
            double previousClose = Double.parseDouble(quote.get("08. previous close").asText());

            QuoteData data = new QuoteData(price, changePercent, previousClose);
            cache.put(symbol, data);
            lastFetchTime.put(symbol, now);
            return data;

        } catch (Exception e) {
            e.printStackTrace();
            // Fallback to cache if error
            if (cache.containsKey(symbol))
                return cache.get(symbol);
            return null;
        }
    }

    public Map<String, Double> getStockHistory(String symbol, String range) {
        String function = "TIME_SERIES_DAILY";
        String interval = "";
        String outputSize = "compact"; // returns last 100 data points

        if ("1D".equalsIgnoreCase(range)) {
            function = "TIME_SERIES_INTRADAY";
            interval = "&interval=60min";
        } else if ("1Y".equalsIgnoreCase(range)) {
            function = "TIME_SERIES_WEEKLY";
        }

        try {
            String url = String.format("%s?function=%s&symbol=%s%s&outputsize=%s&apikey=%s",
                    BASE_URL, function, symbol, interval, outputSize, apiKey);

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            // Check for API limits or errors
            if (root.has("Note") || root.has("Information") || root.has("Error Message")) {
                // Return mock data if API fails
                return generateMockHistory(symbol, range);
            }

            String seriesKey = "";
            if (function.equals("TIME_SERIES_INTRADAY"))
                seriesKey = "Time Series (60min)";
            else if (function.equals("TIME_SERIES_DAILY"))
                seriesKey = "Time Series (Daily)";
            else if (function.equals("TIME_SERIES_WEEKLY"))
                seriesKey = "Weekly Time Series";

            JsonNode series = root.path(seriesKey);
            if (series.isMissingNode())
                return generateMockHistory(symbol, range);

            Map<String, Double> history = new java.util.TreeMap<>(); // Sorted by date

            // Limit points based on range
            int limit = 100;
            if ("1D".equalsIgnoreCase(range))
                limit = 24;
            if ("1W".equalsIgnoreCase(range))
                limit = 7;
            if ("1Y".equalsIgnoreCase(range))
                limit = 52; // Weeks

            int count = 0;
            java.util.Iterator<Map.Entry<String, JsonNode>> fields = series.fields();
            while (fields.hasNext() && count < limit) {
                Map.Entry<String, JsonNode> field = fields.next();
                double closePrice = Double.parseDouble(field.getValue().get("4. close").asText());
                history.put(field.getKey(), closePrice);
                count++;
            }
            return history;

        } catch (Exception e) {
            e.printStackTrace();
            return generateMockHistory(symbol, range);
        }
    }

    private Map<String, Double> generateMockHistory(String symbol, String range) {
        Map<String, Double> history = new java.util.TreeMap<>();
        double currentPrice = 150.0;

        if (cache.containsKey(symbol)) {
            currentPrice = cache.get(symbol).price;
        }

        int points = 10;
        if ("1D".equals(range))
            points = 12;
        if ("1W".equals(range))
            points = 7;
        if ("1Y".equals(range))
            points = 12;

        java.time.LocalDateTime now = java.time.LocalDateTime.now();

        for (int i = points; i >= 0; i--) {
            String timeLabel;
            if ("1D".equals(range))
                timeLabel = now.minusHours(i).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
            else if ("1W".equals(range))
                timeLabel = now.minusDays(i).format(java.time.format.DateTimeFormatter.ofPattern("MM-dd"));
            else
                timeLabel = now.minusMonths(i).format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));

            // Random walk variance
            double change = (Math.random() - 0.5) * (currentPrice * 0.05);
            history.put(timeLabel, currentPrice - change);
        }
        history.put("Now", currentPrice);

        return history;
    }
}
=======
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

>>>>>>> 08b183fb1d72b6ae390d15939fb3e77f5492cea4
