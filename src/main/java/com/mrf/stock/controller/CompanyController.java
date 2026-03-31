package com.mrf.stock.controller;

import com.mrf.stock.model.ApiResponse;
import com.mrf.stock.model.Company;
import com.mrf.stock.service.StockService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for company-related endpoints.
 */
@RestController
@RequestMapping("/api/company")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class CompanyController {
    private final StockService stockService;

    public CompanyController(StockService stockService) {
        this.stockService = stockService;
    }

    /**
     * Get company information.
     * GET /api/company
     *
     * @return company details
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Company>> getCompany() {
        Company company = stockService.getCompany();
        return ResponseEntity.ok(ApiResponse.success(company, "Company information retrieved successfully"));
    }
}
