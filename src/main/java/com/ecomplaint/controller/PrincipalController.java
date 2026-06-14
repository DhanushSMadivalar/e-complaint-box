package com.ecomplaint.controller;

import com.ecomplaint.dto.ApiResponse;
import com.ecomplaint.dto.PrincipalComplaintResponse;
import com.ecomplaint.dto.PrincipalStatisticsResponse;
import com.ecomplaint.dto.RegisterRequest;
import com.ecomplaint.model.User;
import com.ecomplaint.service.ComplaintService;
import com.ecomplaint.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/principals")
@CrossOrigin(origins = "*")
public class PrincipalController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ComplaintService complaintService;
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            if (!"PRINCIPAL".equals(registerRequest.getRole())) {
                return ResponseEntity.badRequest().body(new ApiResponse(false, "Invalid role for Principal registration"));
            }
            
            User user = userService.registerUser(registerRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Principal registered successfully", user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/complaints")
    public ResponseEntity<ApiResponse> getAllComplaints() {
        try {
            List<PrincipalComplaintResponse> complaints = complaintService.getAllComplaintsForPrincipal();
            return ResponseEntity.ok(new ApiResponse(true, "All complaints retrieved successfully", complaints));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/complaints/sorted-by-days")
    public ResponseEntity<ApiResponse> getComplaintsSortedByDaysToSolve() {
        try {
            List<PrincipalComplaintResponse> complaints = complaintService.getAllComplaintsSortedByDaysToSolve();
            return ResponseEntity.ok(new ApiResponse(true, "Complaints sorted by days to solve retrieved successfully", complaints));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse> getStatistics() {
        try {
            PrincipalStatisticsResponse statistics = complaintService.getPrincipalStatistics();
            return ResponseEntity.ok(new ApiResponse(true, "Statistics retrieved successfully", statistics));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
}

