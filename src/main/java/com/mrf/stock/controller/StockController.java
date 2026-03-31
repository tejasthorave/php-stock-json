package com.mrf.stock.controller;

import com.mrf.stock.model.ApiResponse;
import com.mrf.stock.model.Stock;
import com.mrf.stock.service.StockService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for individual stock endpoints.
 */
@RestController
@RequestMapping("/api/stocks/{month}")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class StockController {
    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    /**
     * Get a single stock by month.
     * GET /api/stocks/{month}
     *
     * @param month the month identifier
     * @return stock data
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Stock>> getStock(@PathVariable String month) {
        Stock stock = stockService.getStockByMonth(month);
        return ResponseEntity.ok(ApiResponse.success(stock, "Stock retrieved successfully"));
    }

    /**
     * Update a stock entry.
     * PUT /api/stocks/{month}
     *
     * @param month the month identifier
     * @param stock partial or complete stock data to update
     * @return the updated stock
     */
    @PutMapping
    public ResponseEntity<ApiResponse<Stock>> updateStock(
            @PathVariable String month,
            @RequestBody Stock stock) {
        Stock updated = stockService.updateStock(month, stock);
        return ResponseEntity.ok(ApiResponse.success(updated, "Stock updated successfully"));
    }

    /**
     * Delete a stock entry.
     * DELETE /api/stocks/{month}
     *
     * @param month the month identifier
     * @return no content response
     */
    @DeleteMapping
    public ResponseEntity<Void> deleteStock(@PathVariable String month) {
        stockService.deleteStock(month);
        return ResponseEntity.noContent().build();
    }
}
