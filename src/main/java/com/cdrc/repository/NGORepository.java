package com.cdrc.repository;

import com.cdrc.model.NGO;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NGORepository extends JpaRepository<NGO, Long> {
    List<NGO> findByStatus(NGO.ApprovalStatus status);
    NGO findByEmail(String email);
}