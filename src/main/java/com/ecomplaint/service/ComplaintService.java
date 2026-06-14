package com.ecomplaint.service;

import com.ecomplaint.dto.ComplaintRequest;
import com.ecomplaint.dto.PrincipalComplaintResponse;
import com.ecomplaint.dto.PrincipalStatisticsResponse;
import com.ecomplaint.dto.PublicComplaintResponse;
import com.ecomplaint.model.Complaint;
import com.ecomplaint.model.User;
import com.ecomplaint.repository.ComplaintRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ComplaintService {
    
    @Autowired
    private ComplaintRepository complaintRepository;
    
    @Autowired
    private UserService userService;
    
    public Complaint submitComplaint(ComplaintRequest complaintRequest, String userEmail) {
        return submitComplaint(complaintRequest, userEmail, null);
    }
    
    public Complaint submitComplaint(ComplaintRequest complaintRequest, String userEmail, List<String> imageUrls) {
        User user = userService.getUserByEmail(userEmail);
        
        Complaint complaint = new Complaint();
        complaint.setTitle(complaintRequest.getTitle());
        complaint.setDescription(complaintRequest.getDescription());
        complaint.setDepartment(complaintRequest.getDepartment());
        complaint.setAnonymous(complaintRequest.isAnonymous());
        
        if (imageUrls != null && !imageUrls.isEmpty()) {
            complaint.setImageUrls(imageUrls);
        }
        
        if (complaintRequest.isAnonymous()) {
            // For anonymous complaints, explicitly set student details to null
            complaint.setStudentId(null);
            complaint.setStudentName(null);
            complaint.setStudentEmail(null);
        } else {
            // For non-anonymous complaints, set the actual student details
            complaint.setStudentId(user.getId());
            complaint.setStudentName(user.getName());
            complaint.setStudentEmail(user.getEmail());
        }
        
        return complaintRepository.save(complaint);
    }
    
    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAllByOrderByLikeCountDesc();
    }
    
    public List<PublicComplaintResponse> getAllComplaintsPublic() {
        List<Complaint> complaints = complaintRepository.findAllByOrderByLikeCountDesc();
        return complaints.stream()
                .map(PublicComplaintResponse::new)
                .collect(Collectors.toList());
    }
    
    public List<Complaint> getComplaintsByDepartment(String department) {
        return complaintRepository.findByDepartmentOrderByLikeCountDesc(department);
    }
    
    public List<PublicComplaintResponse> getComplaintsByDepartmentPublic(String department) {
        List<Complaint> complaints = complaintRepository.findByDepartmentOrderByLikeCountDesc(department);
        return complaints.stream()
                .map(PublicComplaintResponse::new)
                .collect(Collectors.toList());
    }
    
    public List<Complaint> getUserComplaints(String userEmail) {
        User user = userService.getUserByEmail(userEmail);
        return complaintRepository.findByStudentIdOrderByCreatedAtDesc(user.getId());
    }
    
    public Complaint likeComplaint(String complaintId, String userEmail) {
        User user = userService.getUserByEmail(userEmail);
        Optional<Complaint> complaintOptional = complaintRepository.findById(complaintId);
        
        if (complaintOptional.isEmpty()) {
            throw new RuntimeException("Complaint not found");
        }
        
        Complaint complaint = complaintOptional.get();
        
        if (complaint.getLikedBy().contains(user.getId())) {
            // Unlike
            complaint.getLikedBy().remove(user.getId());
            complaint.setLikeCount(complaint.getLikeCount() - 1);
        } else {
            // Like
            complaint.getLikedBy().add(user.getId());
            complaint.setLikeCount(complaint.getLikeCount() + 1);
        }
        
        return complaintRepository.save(complaint);
    }
    
    public Complaint resolveComplaint(String complaintId, String resolutionDescription) {
        Optional<Complaint> complaintOptional = complaintRepository.findById(complaintId);
        
        if (complaintOptional.isEmpty()) {
            throw new RuntimeException("Complaint not found");
        }
        
        Complaint complaint = complaintOptional.get();
        complaint.setStatus("RESOLVED");
        complaint.setResolutionDescription(resolutionDescription);
        complaint.setUpdatedAt(java.time.LocalDateTime.now());
        
        return complaintRepository.save(complaint);
    }
    
    public Optional<Complaint> getComplaintById(String complaintId) {
        return complaintRepository.findById(complaintId);
    }
    
    // Principal dashboard methods
    public List<PrincipalComplaintResponse> getAllComplaintsForPrincipal() {
        List<Complaint> complaints = complaintRepository.findAll();
        return complaints.stream()
                .map(PrincipalComplaintResponse::new)
                .collect(Collectors.toList());
    }
    
    public List<PrincipalComplaintResponse> getAllComplaintsSortedByDaysToSolve() {
        List<Complaint> complaints = complaintRepository.findAll();
        return complaints.stream()
                .map(PrincipalComplaintResponse::new)
                .sorted((c1, c2) -> {
                    // Sort resolved complaints by days to solve (ascending - fastest first)
                    // Then pending complaints at the end
                    if (c1.getDaysToSolve() == null && c2.getDaysToSolve() == null) {
                        return 0; // Both pending
                    }
                    if (c1.getDaysToSolve() == null) {
                        return 1; // c1 is pending, put it after
                    }
                    if (c2.getDaysToSolve() == null) {
                        return -1; // c2 is pending, put it after
                    }
                    return Long.compare(c1.getDaysToSolve(), c2.getDaysToSolve());
                })
                .collect(Collectors.toList());
    }
    
    public PrincipalStatisticsResponse getPrincipalStatistics() {
        List<Complaint> allComplaints = complaintRepository.findAll();
        
        long totalComplaints = allComplaints.size();
        long pendingComplaints = allComplaints.stream()
                .filter(c -> "PENDING".equals(c.getStatus()))
                .count();
        long resolvedComplaints = allComplaints.stream()
                .filter(c -> "RESOLVED".equals(c.getStatus()))
                .count();
        
        // Count complaints by department
        Map<String, Long> complaintsByDepartment = allComplaints.stream()
                .collect(Collectors.groupingBy(
                        Complaint::getDepartment,
                        Collectors.counting()
                ));
        
        return new PrincipalStatisticsResponse(
                totalComplaints,
                pendingComplaints,
                resolvedComplaints,
                complaintsByDepartment
        );
    }
}


