package com.ecomplaint.repository;

import com.ecomplaint.model.Complaint;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends MongoRepository<Complaint, String> {
    List<Complaint> findByDepartmentOrderByLikeCountDesc(String department);
    List<Complaint> findAllByOrderByLikeCountDesc();
    List<Complaint> findByStudentIdOrderByCreatedAtDesc(String studentId);
    List<Complaint> findByStatusOrderByLikeCountDesc(String status);
    
    @Query("{'department': ?0, 'status': ?1}")
    List<Complaint> findByDepartmentAndStatusOrderByLikeCountDesc(String department, String status);
}

