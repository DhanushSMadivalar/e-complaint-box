package com.ecomplaint.controller;

import com.ecomplaint.dto.ApiResponse;
import com.ecomplaint.dto.PublicComplaintResponse;
import com.ecomplaint.dto.RegisterRequest;
import com.ecomplaint.model.Complaint;
import com.ecomplaint.model.User;
import com.ecomplaint.service.ComplaintService;
import com.ecomplaint.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/hods")
@CrossOrigin(origins = "*")
public class HodController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ComplaintService complaintService;
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            if (!"HOD".equals(registerRequest.getRole())) {
                return ResponseEntity.badRequest().body(new ApiResponse(false, "Invalid role for HOD registration"));
            }
            
            if (registerRequest.getDepartment() == null || registerRequest.getDepartment().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new ApiResponse(false, "Department is required for HOD registration"));
            }
            
            User user = userService.registerUser(registerRequest);
            return ResponseEntity.ok(new ApiResponse(true, "HOD registered successfully", user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/complaints")
    public ResponseEntity<ApiResponse> getDepartmentComplaints(Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            User hod = userService.getUserByEmail(userEmail);
            String department = hod.getDepartment();
            
            List<PublicComplaintResponse> complaints = complaintService.getComplaintsByDepartmentPublic(department);
            return ResponseEntity.ok(new ApiResponse(true, "Department complaints retrieved successfully", complaints));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PostMapping("/complaints/{complaintId}/resolve")
    public ResponseEntity<ApiResponse> resolveComplaint(
            @PathVariable String complaintId,
            @RequestBody(required = false) java.util.Map<String, String> requestBody) {
        try {
            String resolutionDescription = requestBody != null ? requestBody.get("resolutionDescription") : null;
            if (resolutionDescription == null || resolutionDescription.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new ApiResponse(false, "Resolution description is required"));
            }
            
            Complaint complaint = complaintService.resolveComplaint(complaintId, resolutionDescription);
            return ResponseEntity.ok(new ApiResponse(true, "Complaint resolved successfully", complaint));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/complaints/{complaintId}")
    public ResponseEntity<ApiResponse> getComplaintDetails(@PathVariable String complaintId) {
        try {
            return complaintService.getComplaintById(complaintId)
                    .map(complaint -> ResponseEntity.ok(new ApiResponse(true, "Complaint details retrieved successfully", complaint)))
                    .orElse(ResponseEntity.badRequest().body(new ApiResponse(false, "Complaint not found")));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
}


