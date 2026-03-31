package com.mrf.stock.service;

import com.mrf.stock.exception.DataAccessException;
import com.mrf.stock.exception.ResourceNotFoundException;
import com.mrf.stock.model.Company;
import com.mrf.stock.model.JsonData;
import com.mrf.stock.model.Stock;
import com.mrf.stock.util.JsonUtil;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * Service layer for managing company and stock data.
 * Handles all business logic and data operations.
 */
@Service
public class StockService {
    private final JsonUtil jsonUtil;

    public StockService(JsonUtil jsonUtil) {
        this.jsonUtil = jsonUtil;
    }

    /**
     * Retrieve company information.
     *
     * @return Company object
     * @throws DataAccessException if data cannot be accessed
     */
    public Company getCompany() {
        JsonData data = jsonUtil.read();
        Company company = data.getCompany();

        if (company == null) {
            throw new DataAccessException("Company data not found in file");
        }

        return company;
    }

    /**
     * Retrieve all stocks.
     *
     * @return List of all stocks
     * @throws DataAccessException if data cannot be accessed
     */
    public List<Stock> getAllStocks() {
        Company company = getCompany();
        List<Stock> stocks = company.getStocks();

        if (stocks == null) {
            throw new DataAccessException("Stocks list not found in company data");
        }

        return stocks;
    }

    /**
     * Create a new stock entry.
     *
     * @param stock the stock to create
     * @return the created stock
     * @throws IllegalArgumentException if stock data is invalid
     * @throws DataAccessException if month already exists
     */
    public Stock createStock(Stock stock) {
        if (stock == null || stock.getMonth() == null || stock.getMonth().trim().isEmpty()) {
            throw new IllegalArgumentException("Stock must have a month");
        }

        JsonData data = jsonUtil.read();
        Company company = data.getCompany();
        List<Stock> stocks = company.getStocks();

        // Check for duplicate month
        if (jsonUtil.findStockIndex(stocks, stock.getMonth()) != -1) {
            throw new IllegalArgumentException("Stock with month '" + stock.getMonth() + "' already exists");
        }

        // Add new stock
        stocks.add(stock);
        jsonUtil.write(data);

        return stock;
    }

    /**
     * Get a single stock by month.
     *
     * @param month the month identifier
     * @return the stock data
     * @throws ResourceNotFoundException if stock not found
     */
    public Stock getStockByMonth(String month) {
        if (month == null || month.trim().isEmpty()) {
            throw new IllegalArgumentException("Month cannot be empty");
        }

        List<Stock> stocks = getAllStocks();
        int index = jsonUtil.findStockIndex(stocks, month);

        if (index == -1) {
            throw new ResourceNotFoundException("Stock with month '" + month + "' not found");
        }

        return stocks.get(index);
    }

    /**
     * Update a stock entry.
     *
     * @param month the month identifier of the stock to update
     * @param updateData the partial or complete stock data
     * @return the updated stock
     * @throws ResourceNotFoundException if stock not found
     */
    public Stock updateStock(String month, Stock updateData) {
        if (month == null || month.trim().isEmpty()) {
            throw new IllegalArgumentException("Month cannot be empty");
        }

        JsonData data = jsonUtil.read();
        Company company = data.getCompany();
        List<Stock> stocks = company.getStocks();

        int index = jsonUtil.findStockIndex(stocks, month);
        if (index == -1) {
            throw new ResourceNotFoundException("Stock with month '" + month + "' not found");
        }

        Stock existingStock = stocks.get(index);

        // Merge update data with existing stock
        if (updateData.getOpen() != null) {
            existingStock.setOpen(updateData.getOpen());
        }
        if (updateData.getHigh() != null) {
            existingStock.setHigh(updateData.getHigh());
        }
        if (updateData.getLow() != null) {
            existingStock.setLow(updateData.getLow());
        }
        if (updateData.getClose() != null) {
            existingStock.setClose(updateData.getClose());
        }
        if (updateData.getVolume() != null) {
            existingStock.setVolume(updateData.getVolume());
        }

        stocks.set(index, existingStock);
        jsonUtil.write(data);

        return existingStock;
    }

    /**
     * Delete a stock entry.
     *
     * @param month the month identifier of the stock to delete
     * @throws ResourceNotFoundException if stock not found
     */
    public void deleteStock(String month) {
        if (month == null || month.trim().isEmpty()) {
            throw new IllegalArgumentException("Month cannot be empty");
        }

        JsonData data = jsonUtil.read();
        Company company = data.getCompany();
        List<Stock> stocks = company.getStocks();

        int index = jsonUtil.findStockIndex(stocks, month);
        if (index == -1) {
            throw new ResourceNotFoundException("Stock with month '" + month + "' not found");
        }

        stocks.remove(index);
        jsonUtil.write(data);
    }
}
