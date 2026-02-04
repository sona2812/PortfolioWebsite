package com.demo.controller;

import com.demo.dto.StockDTO;
import com.demo.model.Stock;
import com.demo.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/stocks")
public class StockController {

    private final StockService stockService;

    @Autowired
    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    // Create or update a stock
    @PostMapping
    public ResponseEntity<StockDTO> createOrUpdateStock(@RequestBody StockDTO stockDTO) {
        Stock stock = stockDTO.toEntity();
        Stock savedStock = stockService.saveStock(stock);
        return new ResponseEntity<>(StockDTO.fromEntity(savedStock), HttpStatus.CREATED);
    }

    // Update an existing stock by ID
    @PutMapping("/{id}")
    public ResponseEntity<StockDTO> updateStock(@PathVariable Long id, @RequestBody StockDTO stockDTO) {
        Stock existingStock = stockService.getStockById(id)
                .orElseThrow(() -> new RuntimeException("Stock not found with id: " + id));

        if (stockDTO.getSymbol() != null) {
            existingStock.setSymbol(stockDTO.getSymbol());
        }
        if (stockDTO.getCompanyName() != null) {
            existingStock.setCompanyName(stockDTO.getCompanyName());
        }
        if (stockDTO.getCurrentPrice() != null) {
            existingStock.setCurrentPrice(stockDTO.getCurrentPrice());
        }
        if (stockDTO.getQuantity() != null) {
            existingStock.setQuantity(stockDTO.getQuantity());
        }

        Stock savedStock = stockService.saveStock(existingStock);
        return new ResponseEntity<>(StockDTO.fromEntity(savedStock), HttpStatus.OK);
    }

    // Get all stocks
    @GetMapping
    public ResponseEntity<List<StockDTO>> getAllStocks() {
        List<Stock> stocks = stockService.getAllStocks();
        List<StockDTO> stockDTOs = stocks.stream()
                .map(StockDTO::fromEntity)
                .collect(Collectors.toList());
        return new ResponseEntity<>(stockDTOs, HttpStatus.OK);
    }

    // Get stock by ID
    @GetMapping("/{id}")
    public ResponseEntity<StockDTO> getStockById(@PathVariable Long id) {
        Optional<Stock> stock = stockService.getStockById(id);
        return stock.map(value -> new ResponseEntity<>(StockDTO.fromEntity(value), HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // Get stock by symbol
    @GetMapping("/symbol/{symbol}")
    public ResponseEntity<StockDTO> getStockBySymbol(@PathVariable String symbol) {
        Optional<Stock> stock = stockService.getStockBySymbol(symbol);
        return stock.map(value -> new ResponseEntity<>(StockDTO.fromEntity(value), HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // Get live price for a stock symbol (updates the stored stock price using Alpha Vantage)
    @GetMapping("/live/{symbol}")
    public ResponseEntity<StockDTO> getLiveStockPrice(@PathVariable String symbol) {
        Stock updatedStock = stockService.refreshLivePrice(symbol);
        return new ResponseEntity<>(StockDTO.fromEntity(updatedStock), HttpStatus.OK);
    }

    // Delete stock by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStockById(@PathVariable Long id) {
        if (stockService.getStockById(id).isPresent()) {
            stockService.deleteStockById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // Delete stock by symbol
    @DeleteMapping("/symbol/{symbol}")
    public ResponseEntity<Void> deleteStockBySymbol(@PathVariable String symbol) {
        Optional<Stock> stock = stockService.getStockBySymbol(symbol);
        if (stock.isPresent()) {
            stockService.deleteStockBySymbol(symbol);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // Get total portfolio value
    @GetMapping("/total-value")
    public ResponseEntity<Double> getTotalPortfolioValue() {
        Double totalValue = stockService.getTotalPortfolioValue();
        return new ResponseEntity<>(totalValue, HttpStatus.OK);
    }

    // Get stock history
    @GetMapping("/history/{symbol}/{range}")
    public ResponseEntity<java.util.Map<String, Double>> getStockHistory(@PathVariable String symbol,
            @PathVariable String range) {
        java.util.Map<String, Double> history = stockService.getStockHistory(symbol, range);
        if (history != null) {
            return new ResponseEntity<>(history, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
