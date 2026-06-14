package com.ecomplaint.service;

import com.ecomplaint.dto.ProblemsAnalysisResponse;
import com.ecomplaint.dto.SolutionsAnalysisResponse;
import com.ecomplaint.model.Complaint;
import com.ecomplaint.repository.ComplaintRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {
    
    @Autowired
    private ComplaintRepository complaintRepository;
    
    public ProblemsAnalysisResponse getProblemsAnalysis() {
        List<Complaint> allComplaints = complaintRepository.findAll();
        
        ProblemsAnalysisResponse response = new ProblemsAnalysisResponse();
        
        // Basic counts
        response.setTotalComplaints(allComplaints.size());
        response.setPendingComplaints(allComplaints.stream()
                .filter(c -> "PENDING".equals(c.getStatus()))
                .count());
        response.setResolvedComplaints(allComplaints.stream()
                .filter(c -> "RESOLVED".equals(c.getStatus()))
                .count());
        
        // Complaints by department
        Map<String, Long> complaintsByDepartment = allComplaints.stream()
                .collect(Collectors.groupingBy(
                        Complaint::getDepartment,
                        Collectors.counting()
                ));
        response.setComplaintsByDepartment(complaintsByDepartment);
        
        // Complaints by status
        Map<String, Long> complaintsByStatus = allComplaints.stream()
                .collect(Collectors.groupingBy(
                        Complaint::getStatus,
                        Collectors.counting()
                ));
        response.setComplaintsByStatus(complaintsByStatus);
        
        // Average likes per complaint
        if (!allComplaints.isEmpty()) {
            double avgLikes = allComplaints.stream()
                    .mapToInt(Complaint::getLikeCount)
                    .average()
                    .orElse(0.0);
            response.setAverageLikesPerComplaint(Math.round(avgLikes * 100.0) / 100.0);
        }
        
        // Anonymous vs non-anonymous
        response.setAnonymousComplaints(allComplaints.stream()
                .filter(Complaint::isAnonymous)
                .count());
        response.setNonAnonymousComplaints(allComplaints.stream()
                .filter(c -> !c.isAnonymous())
                .count());
        
        // Complaints by month
        Map<String, Long> complaintsByMonth = allComplaints.stream()
                .filter(c -> c.getCreatedAt() != null)
                .collect(Collectors.groupingBy(
                        c -> c.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM")),
                        Collectors.counting()
                ));
        response.setComplaintsByMonth(complaintsByMonth);
        
        return response;
    }
    
    public SolutionsAnalysisResponse getSolutionsAnalysis() {
        List<Complaint> allComplaints = complaintRepository.findAll();
        List<Complaint> resolvedComplaints = allComplaints.stream()
                .filter(c -> "RESOLVED".equals(c.getStatus()))
                .collect(Collectors.toList());
        
        SolutionsAnalysisResponse response = new SolutionsAnalysisResponse();
        
        response.setTotalResolved(resolvedComplaints.size());
        
        // Calculate resolution times
        List<Double> resolutionTimes = resolvedComplaints.stream()
                .filter(c -> c.getCreatedAt() != null && c.getUpdatedAt() != null)
                .map(c -> {
                    long days = ChronoUnit.DAYS.between(c.getCreatedAt(), c.getUpdatedAt());
                    return (double) days;
                })
                .collect(Collectors.toList());
        
        if (!resolutionTimes.isEmpty()) {
            // Average resolution time
            double avgTime = resolutionTimes.stream()
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElse(0.0);
            response.setAverageResolutionTime(Math.round(avgTime * 100.0) / 100.0);
            
            // Fastest and slowest
            response.setFastestResolutionTime(Collections.min(resolutionTimes));
            response.setSlowestResolutionTime(Collections.max(resolutionTimes));
        }
        
        // Resolution rate
        if (!allComplaints.isEmpty()) {
            double resolutionRate = (double) resolvedComplaints.size() / allComplaints.size() * 100;
            response.setResolutionRate(Math.round(resolutionRate * 100.0) / 100.0);
        }
        
        // By department
        Map<String, Double> avgResolutionByDept = new HashMap<>();
        Map<String, Long> resolvedByDept = new HashMap<>();
        Map<String, Long> pendingByDept = new HashMap<>();
        
        // Group by department
        Map<String, List<Complaint>> byDepartment = allComplaints.stream()
                .collect(Collectors.groupingBy(Complaint::getDepartment));
        
        for (Map.Entry<String, List<Complaint>> entry : byDepartment.entrySet()) {
            String dept = entry.getKey();
            List<Complaint> deptComplaints = entry.getValue();
            
            // Resolved and pending counts
            long resolved = deptComplaints.stream()
                    .filter(c -> "RESOLVED".equals(c.getStatus()))
                    .count();
            long pending = deptComplaints.stream()
                    .filter(c -> "PENDING".equals(c.getStatus()))
                    .count();
            
            resolvedByDept.put(dept, resolved);
            pendingByDept.put(dept, pending);
            
            // Average resolution time for this department
            List<Double> deptResolutionTimes = deptComplaints.stream()
                    .filter(c -> "RESOLVED".equals(c.getStatus()))
                    .filter(c -> c.getCreatedAt() != null && c.getUpdatedAt() != null)
                    .map(c -> {
                        long days = ChronoUnit.DAYS.between(c.getCreatedAt(), c.getUpdatedAt());
                        return (double) days;
                    })
                    .collect(Collectors.toList());
            
            if (!deptResolutionTimes.isEmpty()) {
                double avgDeptTime = deptResolutionTimes.stream()
                        .mapToDouble(Double::doubleValue)
                        .average()
                        .orElse(0.0);
                avgResolutionByDept.put(dept, Math.round(avgDeptTime * 100.0) / 100.0);
            } else {
                avgResolutionByDept.put(dept, 0.0);
            }
        }
        
        response.setAverageResolutionTimeByDepartment(avgResolutionByDept);
        response.setResolvedByDepartment(resolvedByDept);
        response.setPendingByDepartment(pendingByDept);
        
        // Department performance list
        List<SolutionsAnalysisResponse.DepartmentPerformance> deptPerformance = new ArrayList<>();
        for (Map.Entry<String, List<Complaint>> entry : byDepartment.entrySet()) {
            String dept = entry.getKey();
            List<Complaint> deptComplaints = entry.getValue();
            long total = deptComplaints.size();
            long resolved = resolvedByDept.get(dept);
            long pending = pendingByDept.get(dept);
            double avgTime = avgResolutionByDept.get(dept);
            double resolutionRate = total > 0 ? (double) resolved / total * 100 : 0.0;
            
            deptPerformance.add(new SolutionsAnalysisResponse.DepartmentPerformance(
                    dept, total, resolved, pending, avgTime, Math.round(resolutionRate * 100.0) / 100.0
            ));
        }
        
        // Sort by resolution rate descending
        deptPerformance.sort((a, b) -> Double.compare(b.getResolutionRate(), a.getResolutionRate()));
        response.setDepartmentPerformance(deptPerformance);
        
        return response;
    }
}

