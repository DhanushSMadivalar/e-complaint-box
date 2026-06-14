package com.ecomplaint.controller;

import com.ecomplaint.dto.ApiResponse;
import com.ecomplaint.dto.LoginRequest;
import com.ecomplaint.dto.RegisterRequest;
import com.ecomplaint.model.User;
import com.ecomplaint.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            String token = userService.authenticateUser(loginRequest);
            User user = userService.getUserByEmail(loginRequest.getEmail());
            
            Map<String, Object> data = new HashMap();
            data.put("token", token);
            data.put("user", user);
            
            return ResponseEntity.ok(new ApiResponse(true, "Login successful", data));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
}







