package com.mrf.stock.controller;

import com.mrf.stock.model.ApiResponse;
import com.mrf.stock.model.Stock;
import com.mrf.stock.service.StockService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for stocks collection endpoints.
 */
@RestController
@RequestMapping("/api/stocks")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class StocksController {
    private final StockService stockService;

    public StocksController(StockService stockService) {
        this.stockService = stockService;
    }

    /**
     * List all stocks.
     * GET /api/stocks
     *
     * @return list of all stocks
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Stock>>> listStocks() {
        List<Stock> stocks = stockService.getAllStocks();
        return ResponseEntity.ok(ApiResponse.success(stocks, "Stocks retrieved successfully"));
    }

    /**
     * Create a new stock entry.
     * POST /api/stocks
     *
     * @param stock stock data to create
     * @return the created stock
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Stock>> createStock(@RequestBody Stock stock) {
        Stock created = stockService.createStock(stock);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Stock created successfully"));
    }
}
