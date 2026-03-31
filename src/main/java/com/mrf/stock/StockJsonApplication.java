package com.mrf.stock;

import com.mrf.stock.util.JsonUtil;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

/**
 * Main Spring Boot application for MRF Stock JSON API.
 *
 * Endpoints:
 * - GET  /api/company                    - Get company information
 * - GET  /api/stocks                     - List all stocks
 * - POST /api/stocks                     - Create new stock
 * - GET  /api/stocks/{month}             - Get stock by month
 * - PUT  /api/stocks/{month}             - Update stock by month
 * - DELETE /api/stocks/{month}           - Delete stock by month
 */
@SpringBootApplication
public class StockJsonApplication {

    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(StockJsonApplication.class, args);

        // Initialize data directory on startup
        JsonUtil jsonUtil = context.getBean(JsonUtil.class);
        try {
            jsonUtil.initializeDataDirectory();
            System.out.println("[INFO] Data directory initialized successfully");
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to initialize data directory: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
