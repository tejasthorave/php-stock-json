package com.mrf.stock.service;

import com.mrf.stock.exception.DataAccessException;
import com.mrf.stock.exception.ResourceNotFoundException;
import com.mrf.stock.model.Company;
import com.mrf.stock.model.JsonData;
import com.mrf.stock.model.Stock;
import com.mrf.stock.util.JsonUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("StockService Tests")
class StockServiceTest {

    private StockService stockService;
    private JsonUtil jsonUtilMock;

    @BeforeEach
    void setUp() {
        jsonUtilMock = mock(JsonUtil.class);
        stockService = new StockService(jsonUtilMock);
    }

    @Test
    @DisplayName("Should retrieve company information")
    void testGetCompany() {
        // Arrange
        Company company = new Company("MRF Ltd", "MRF", "Tyres and Rubber", "NSE", 1946, "Chennai", "https://www.mrftyres.com", new ArrayList<>());
        JsonData jsonData = new JsonData(company);
        when(jsonUtilMock.read()).thenReturn(jsonData);

        // Act
        Company result = stockService.getCompany();

        // Assert
        assertNotNull(result);
        assertEquals("MRF Ltd", result.getName());
        verify(jsonUtilMock, times(1)).read();
    }

    @Test
    @DisplayName("Should create new stock")
    void testCreateStock() {
        // Arrange
        List<Stock> stocks = new ArrayList<>();
        Company company = new Company("MRF Ltd", "MRF", "Tyres", "NSE", 1946, "Chennai", "https://www.mrftyres.com", stocks);
        JsonData jsonData = new JsonData(company);

        Stock newStock = new Stock("Feb-2024", 133500L, 138000L, 132500L, 137200L, 1100L);

        when(jsonUtilMock.read()).thenReturn(jsonData);
        when(jsonUtilMock.findStockIndex(stocks, "Feb-2024")).thenReturn(-1);

        // Act
        Stock result = stockService.createStock(newStock);

        // Assert
        assertNotNull(result);
        assertEquals("Feb-2024", result.getMonth());
        verify(jsonUtilMock, times(1)).write(jsonData);
    }

    @Test
    @DisplayName("Should throw when creating stock with duplicate month")
    void testCreateStockDuplicate() {
        // Arrange
        List<Stock> stocks = new ArrayList<>();
        Stock existingStock = new Stock("Feb-2024", 133500L, 138000L, 132500L, 137200L, 1100L);
        stocks.add(existingStock);

        Company company = new Company("MRF Ltd", "MRF", "Tyres", "NSE", 1946, "Chennai", "https://www.mrftyres.com", stocks);
        JsonData jsonData = new JsonData(company);

        Stock newStock = new Stock("Feb-2024", 140000L, 145000L, 139000L, 144000L, 1200L);

        when(jsonUtilMock.read()).thenReturn(jsonData);
        when(jsonUtilMock.findStockIndex(stocks, "Feb-2024")).thenReturn(0);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> stockService.createStock(newStock));
    }

    @Test
    @DisplayName("Should retrieve stock by month")
    void testGetStockByMonth() {
        // Arrange
        List<Stock> stocks = new ArrayList<>();
        Stock stock = new Stock("Feb-2024", 133500L, 138000L, 132500L, 137200L, 1100L);
        stocks.add(stock);

        Company company = new Company("MRF Ltd", "MRF", "Tyres", "NSE", 1946, "Chennai", "https://www.mrftyres.com", stocks);
        JsonData jsonData = new JsonData(company);

        when(jsonUtilMock.read()).thenReturn(jsonData);
        when(jsonUtilMock.findStockIndex(stocks, "Feb-2024")).thenReturn(0);

        // Act
        Stock result = stockService.getStockByMonth("Feb-2024");

        // Assert
        assertNotNull(result);
        assertEquals("Feb-2024", result.getMonth());
    }

    @Test
    @DisplayName("Should throw when stock not found by month")
    void testGetStockByMonthNotFound() {
        // Arrange
        List<Stock> stocks = new ArrayList<>();
        Company company = new Company("MRF Ltd", "MRF", "Tyres", "NSE", 1946, "Chennai", "https://www.mrftyres.com", stocks);
        JsonData jsonData = new JsonData(company);

        when(jsonUtilMock.read()).thenReturn(jsonData);
        when(jsonUtilMock.findStockIndex(stocks, "Invalid-2024")).thenReturn(-1);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> stockService.getStockByMonth("Invalid-2024"));
    }

    @Test
    @DisplayName("Should update stock")
    void testUpdateStock() {
        // Arrange
        List<Stock> stocks = new ArrayList<>();
        Stock existingStock = new Stock("Feb-2024", 133500L, 138000L, 132500L, 137200L, 1100L);
        stocks.add(existingStock);

        Company company = new Company("MRF Ltd", "MRF", "Tyres", "NSE", 1946, "Chennai", "https://www.mrftyres.com", stocks);
        JsonData jsonData = new JsonData(company);

        Stock updateData = new Stock(null, null, null, null, 137500L, 1200L);

        when(jsonUtilMock.read()).thenReturn(jsonData);
        when(jsonUtilMock.findStockIndex(stocks, "Feb-2024")).thenReturn(0);

        // Act
        Stock result = stockService.updateStock("Feb-2024", updateData);

        // Assert
        assertNotNull(result);
        assertEquals(137500L, result.getClose());
        assertEquals(1200L, result.getVolume());
        verify(jsonUtilMock, times(1)).write(jsonData);
    }

    @Test
    @DisplayName("Should delete stock")
    void testDeleteStock() {
        // Arrange
        List<Stock> stocks = new ArrayList<>();
        Stock stock = new Stock("Feb-2024", 133500L, 138000L, 132500L, 137200L, 1100L);
        stocks.add(stock);

        Company company = new Company("MRF Ltd", "MRF", "Tyres", "NSE", 1946, "Chennai", "https://www.mrftyres.com", stocks);
        JsonData jsonData = new JsonData(company);

        when(jsonUtilMock.read()).thenReturn(jsonData);
        when(jsonUtilMock.findStockIndex(stocks, "Feb-2024")).thenReturn(0);

        // Act
        stockService.deleteStock("Feb-2024");

        // Assert
        assertEquals(0, stocks.size());
        verify(jsonUtilMock, times(1)).write(jsonData);
    }
}
