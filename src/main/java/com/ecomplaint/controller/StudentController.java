package com.ecomplaint.controller;

import com.ecomplaint.dto.ApiResponse;
import com.ecomplaint.dto.ComplaintRequest;
import com.ecomplaint.dto.PublicComplaintResponse;
import com.ecomplaint.dto.RegisterRequest;
import com.ecomplaint.model.Complaint;
import com.ecomplaint.model.User;
import com.ecomplaint.service.ComplaintService;
import com.ecomplaint.service.FileStorageService;
import com.ecomplaint.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ComplaintService complaintService;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            if (!"STUDENT".equals(registerRequest.getRole())) {
                return ResponseEntity.badRequest().body(new ApiResponse(false, "Invalid role for student registration"));
            }
            
            User user = userService.registerUser(registerRequest);
            return ResponseEntity.ok(new ApiResponse(true, "Student registered successfully", user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PostMapping(value = "/complaints", consumes = {"multipart/form-data"})
    public ResponseEntity<ApiResponse> submitComplaint(
            @RequestPart("title") String title,
            @RequestPart("description") String description,
            @RequestPart("department") String department,
            @RequestPart(value = "isAnonymous", required = false) String isAnonymousStr,
            @RequestPart(value = "images", required = false) MultipartFile[] images,
            Authentication authentication) {
        try {
            boolean isAnonymous = "true".equalsIgnoreCase(isAnonymousStr);
            
            ComplaintRequest complaintRequest = new ComplaintRequest();
            complaintRequest.setTitle(title);
            complaintRequest.setDescription(description);
            complaintRequest.setDepartment(department);
            complaintRequest.setAnonymous(isAnonymous);
            
            String userEmail = authentication.getName();
            List<String> imageUrls = null;
            
            if (images != null && images.length > 0) {
                imageUrls = fileStorageService.storeFiles(images);
            }
            
            Complaint complaint = complaintService.submitComplaint(complaintRequest, userEmail, imageUrls);
            return ResponseEntity.ok(new ApiResponse(true, "Complaint submitted successfully", complaint));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/complaints")
    public ResponseEntity<ApiResponse> getAllComplaints() {
        try {
            List<PublicComplaintResponse> complaints = complaintService.getAllComplaintsPublic();
            return ResponseEntity.ok(new ApiResponse(true, "Complaints retrieved successfully", complaints));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/my-complaints")
    public ResponseEntity<ApiResponse> getMyComplaints(Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            List<Complaint> complaints = complaintService.getUserComplaints(userEmail);
            return ResponseEntity.ok(new ApiResponse(true, "Your complaints retrieved successfully", complaints));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PostMapping("/complaints/{complaintId}/like")
    public ResponseEntity<ApiResponse> likeComplaint(@PathVariable String complaintId, 
                                                    Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            Complaint complaint = complaintService.likeComplaint(complaintId, userEmail);
            return ResponseEntity.ok(new ApiResponse(true, "Complaint liked/unliked successfully", complaint));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
}


