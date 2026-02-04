package com.demo.service;

import com.demo.model.Stock;
import com.demo.repository.StockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StockServiceImpl implements StockService {

    private final StockRepository stockRepository;
    private final AlphaVantageService alphaVantageService;

    @Autowired
    public StockServiceImpl(StockRepository stockRepository, AlphaVantageService alphaVantageService) {
        this.stockRepository = stockRepository;
        this.alphaVantageService = alphaVantageService;
    }

    @Override
    public Stock saveStock(Stock stock) {
        return stockRepository.save(stock);
    }

    @Override
    public List<Stock> getAllStocks() {
        List<Stock> stocks = stockRepository.findAll();
        // Update prices from Alpha Vantage (careful with rate limits)
        // Only update if it's been a while? The service handles caching, so it's safer.
        // However, updating ALL stocks in a loop might still trigger rate limits if
        // cache is empty.
        // For now, let's try updating them. Ideally, we should do this asynchronously
        // or on demand per stock.
        for (Stock stock : stocks) {
            updateStockPrice(stock);
        }
        return stockRepository.saveAll(stocks);
    }

    private void updateStockPrice(Stock stock) {
        AlphaVantageService.QuoteData quote = alphaVantageService.getStockQuote(stock.getSymbol());
        if (quote != null) {
            stock.setCurrentPrice(quote.price);
            stock.setChangePercent(quote.changePercent);
            stock.setPreviousClose(quote.previousClose);
        }
    }

    @Override
    public Optional<Stock> getStockById(Long id) {
        Optional<Stock> stock = stockRepository.findById(id);
        stock.ifPresent(this::updateStockPrice);
        stock.ifPresent(stockRepository::save);
        return stock;
    }

    @Override
    public Optional<Stock> getStockBySymbol(String symbol) {
        Optional<Stock> stock = stockRepository.findBySymbol(symbol);
        stock.ifPresent(this::updateStockPrice);
        stock.ifPresent(stockRepository::save);
        return stock;
    }

    @Override
    public void deleteStockById(Long id) {
        stockRepository.deleteById(id);
    }

    @Override
    public void deleteStockBySymbol(String symbol) {
        stockRepository.findBySymbol(symbol).ifPresent(stockRepository::delete);
    }

    @Override
    public Double getTotalPortfolioValue() {
        List<Stock> stocks = stockRepository.findAll();
        return stocks.stream().mapToDouble(Stock::getTotalValue).sum();
    }

    @Override
<<<<<<< HEAD
    public java.util.Map<String, Double> getStockHistory(String symbol, String range) {
        return alphaVantageService.getStockHistory(symbol, range);
=======
    public Stock refreshLivePrice(String symbol) {
        Stock stock = stockRepository.findBySymbol(symbol)
                .orElseThrow(() -> new RuntimeException("Stock not found with symbol: " + symbol));

        Double livePrice = alphaVantageService.getLivePrice(symbol);
        stock.setCurrentPrice(livePrice);
        return stockRepository.save(stock);
>>>>>>> 08b183fb1d72b6ae390d15939fb3e77f5492cea4
    }
}
