package com.ecomplaint.controller;

import com.ecomplaint.dto.ApiResponse;
import com.ecomplaint.dto.ProblemsAnalysisResponse;
import com.ecomplaint.dto.SolutionsAnalysisResponse;
import com.ecomplaint.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {
    
    @Autowired
    private AnalyticsService analyticsService;
    
    @GetMapping("/problems")
    public ResponseEntity<ApiResponse> getProblemsAnalysis() {
        try {
            ProblemsAnalysisResponse analysis = analyticsService.getProblemsAnalysis();
            return ResponseEntity.ok(new ApiResponse(true, "Problems analysis retrieved successfully", analysis));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/solutions")
    public ResponseEntity<ApiResponse> getSolutionsAnalysis() {
        try {
            SolutionsAnalysisResponse analysis = analyticsService.getSolutionsAnalysis();
            return ResponseEntity.ok(new ApiResponse(true, "Solutions analysis retrieved successfully", analysis));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
}

