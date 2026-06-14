package com.ecomplaint.dto;

import java.util.Map;

public class PrincipalStatisticsResponse {
    private long totalComplaints;
    private long pendingComplaints;
    private long resolvedComplaints;
    private Map<String, Long> complaintsByDepartment; // Department -> Count
    
    public PrincipalStatisticsResponse() {}
    
    public PrincipalStatisticsResponse(long totalComplaints, long pendingComplaints, long resolvedComplaints, Map<String, Long> complaintsByDepartment) {
        this.totalComplaints = totalComplaints;
        this.pendingComplaints = pendingComplaints;
        this.resolvedComplaints = resolvedComplaints;
        this.complaintsByDepartment = complaintsByDepartment;
    }
    
    // Getters and Setters
    public long getTotalComplaints() {
        return totalComplaints;
    }
    
    public void setTotalComplaints(long totalComplaints) {
        this.totalComplaints = totalComplaints;
    }
    
    public long getPendingComplaints() {
        return pendingComplaints;
    }
    
    public void setPendingComplaints(long pendingComplaints) {
        this.pendingComplaints = pendingComplaints;
    }
    
    public long getResolvedComplaints() {
        return resolvedComplaints;
    }
    
    public void setResolvedComplaints(long resolvedComplaints) {
        this.resolvedComplaints = resolvedComplaints;
    }
    
    public Map<String, Long> getComplaintsByDepartment() {
        return complaintsByDepartment;
    }
    
    public void setComplaintsByDepartment(Map<String, Long> complaintsByDepartment) {
        this.complaintsByDepartment = complaintsByDepartment;
    }
}

