package com.ecomplaint.dto;

import com.ecomplaint.model.Complaint;
import java.time.LocalDateTime;
import java.util.List;

public class PublicComplaintResponse {
    private String id;
    private String title;
    private String description;
    private String department;
    private boolean isAnonymous;
    private String studentName; // Will be null or "Anonymous" based on isAnonymous
    private String status;
    private int likeCount;
    private List<String> likedBy;
    private List<String> imageUrls;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public PublicComplaintResponse() {}
    
    public PublicComplaintResponse(Complaint complaint) {
        this.id = complaint.getId();
        this.title = complaint.getTitle();
        this.description = complaint.getDescription();
        this.department = complaint.getDepartment();
        this.isAnonymous = complaint.isAnonymous();
        this.studentName = complaint.isAnonymous() ? "Anonymous" : complaint.getStudentName();
        this.status = complaint.getStatus();
        this.likeCount = complaint.getLikeCount();
        this.likedBy = complaint.getLikedBy();
        this.imageUrls = complaint.getImageUrls();
        this.createdAt = complaint.getCreatedAt();
        this.updatedAt = complaint.getUpdatedAt();
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getDepartment() {
        return department;
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
    
    public boolean isAnonymous() {
        return isAnonymous;
    }
    
    public void setAnonymous(boolean anonymous) {
        isAnonymous = anonymous;
    }
    
    public String getStudentName() {
        return studentName;
    }
    
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public int getLikeCount() {
        return likeCount;
    }
    
    public void setLikeCount(int likeCount) {
        this.likeCount = likeCount;
    }
    
    public List<String> getLikedBy() {
        return likedBy;
    }
    
    public void setLikedBy(List<String> likedBy) {
        this.likedBy = likedBy;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public List<String> getImageUrls() {
        return imageUrls;
    }
    
    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }
}



