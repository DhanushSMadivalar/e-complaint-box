package com.ecomplaint.dto;

import java.util.Map;

public class ProblemsAnalysisResponse {
    private long totalComplaints;
    private long pendingComplaints;
    private long resolvedComplaints;
    private Map<String, Long> complaintsByDepartment;
    private Map<String, Long> complaintsByStatus;
    private double averageLikesPerComplaint;
    private long anonymousComplaints;
    private long nonAnonymousComplaints;
    private Map<String, Long> complaintsByMonth; // Month -> Count
    
    public ProblemsAnalysisResponse() {}
    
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
    
    public Map<String, Long> getComplaintsByStatus() {
        return complaintsByStatus;
    }
    
    public void setComplaintsByStatus(Map<String, Long> complaintsByStatus) {
        this.complaintsByStatus = complaintsByStatus;
    }
    
    public double getAverageLikesPerComplaint() {
        return averageLikesPerComplaint;
    }
    
    public void setAverageLikesPerComplaint(double averageLikesPerComplaint) {
        this.averageLikesPerComplaint = averageLikesPerComplaint;
    }
    
    public long getAnonymousComplaints() {
        return anonymousComplaints;
    }
    
    public void setAnonymousComplaints(long anonymousComplaints) {
        this.anonymousComplaints = anonymousComplaints;
    }
    
    public long getNonAnonymousComplaints() {
        return nonAnonymousComplaints;
    }
    
    public void setNonAnonymousComplaints(long nonAnonymousComplaints) {
        this.nonAnonymousComplaints = nonAnonymousComplaints;
    }
    
    public Map<String, Long> getComplaintsByMonth() {
        return complaintsByMonth;
    }
    
    public void setComplaintsByMonth(Map<String, Long> complaintsByMonth) {
        this.complaintsByMonth = complaintsByMonth;
    }
}

