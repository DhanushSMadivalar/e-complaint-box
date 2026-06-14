package com.ecomplaint.dto;

import java.util.Map;
import java.util.List;

public class SolutionsAnalysisResponse {
    private long totalResolved;
    private double averageResolutionTime; // in days
    private double fastestResolutionTime; // in days
    private double slowestResolutionTime; // in days
    private Map<String, Double> averageResolutionTimeByDepartment; // Department -> Average days
    private Map<String, Long> resolvedByDepartment; // Department -> Count
    private Map<String, Long> pendingByDepartment; // Department -> Count
    private double resolutionRate; // Percentage
    private List<DepartmentPerformance> departmentPerformance;
    
    public SolutionsAnalysisResponse() {}
    
    // Getters and Setters
    public long getTotalResolved() {
        return totalResolved;
    }
    
    public void setTotalResolved(long totalResolved) {
        this.totalResolved = totalResolved;
    }
    
    public double getAverageResolutionTime() {
        return averageResolutionTime;
    }
    
    public void setAverageResolutionTime(double averageResolutionTime) {
        this.averageResolutionTime = averageResolutionTime;
    }
    
    public double getFastestResolutionTime() {
        return fastestResolutionTime;
    }
    
    public void setFastestResolutionTime(double fastestResolutionTime) {
        this.fastestResolutionTime = fastestResolutionTime;
    }
    
    public double getSlowestResolutionTime() {
        return slowestResolutionTime;
    }
    
    public void setSlowestResolutionTime(double slowestResolutionTime) {
        this.slowestResolutionTime = slowestResolutionTime;
    }
    
    public Map<String, Double> getAverageResolutionTimeByDepartment() {
        return averageResolutionTimeByDepartment;
    }
    
    public void setAverageResolutionTimeByDepartment(Map<String, Double> averageResolutionTimeByDepartment) {
        this.averageResolutionTimeByDepartment = averageResolutionTimeByDepartment;
    }
    
    public Map<String, Long> getResolvedByDepartment() {
        return resolvedByDepartment;
    }
    
    public void setResolvedByDepartment(Map<String, Long> resolvedByDepartment) {
        this.resolvedByDepartment = resolvedByDepartment;
    }
    
    public Map<String, Long> getPendingByDepartment() {
        return pendingByDepartment;
    }
    
    public void setPendingByDepartment(Map<String, Long> pendingByDepartment) {
        this.pendingByDepartment = pendingByDepartment;
    }
    
    public double getResolutionRate() {
        return resolutionRate;
    }
    
    public void setResolutionRate(double resolutionRate) {
        this.resolutionRate = resolutionRate;
    }
    
    public List<DepartmentPerformance> getDepartmentPerformance() {
        return departmentPerformance;
    }
    
    public void setDepartmentPerformance(List<DepartmentPerformance> departmentPerformance) {
        this.departmentPerformance = departmentPerformance;
    }
    
    // Inner class for department performance
    public static class DepartmentPerformance {
        private String department;
        private long totalComplaints;
        private long resolved;
        private long pending;
        private double averageResolutionTime;
        private double resolutionRate;
        
        public DepartmentPerformance() {}
        
        public DepartmentPerformance(String department, long totalComplaints, long resolved, long pending, double averageResolutionTime, double resolutionRate) {
            this.department = department;
            this.totalComplaints = totalComplaints;
            this.resolved = resolved;
            this.pending = pending;
            this.averageResolutionTime = averageResolutionTime;
            this.resolutionRate = resolutionRate;
        }
        
        // Getters and Setters
        public String getDepartment() {
            return department;
        }
        
        public void setDepartment(String department) {
            this.department = department;
        }
        
        public long getTotalComplaints() {
            return totalComplaints;
        }
        
        public void setTotalComplaints(long totalComplaints) {
            this.totalComplaints = totalComplaints;
        }
        
        public long getResolved() {
            return resolved;
        }
        
        public void setResolved(long resolved) {
            this.resolved = resolved;
        }
        
        public long getPending() {
            return pending;
        }
        
        public void setPending(long pending) {
            this.pending = pending;
        }
        
        public double getAverageResolutionTime() {
            return averageResolutionTime;
        }
        
        public void setAverageResolutionTime(double averageResolutionTime) {
            this.averageResolutionTime = averageResolutionTime;
        }
        
        public double getResolutionRate() {
            return resolutionRate;
        }
        
        public void setResolutionRate(double resolutionRate) {
            this.resolutionRate = resolutionRate;
        }
    }
}

