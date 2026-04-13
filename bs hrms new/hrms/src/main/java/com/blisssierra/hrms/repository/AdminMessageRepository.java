package com.blisssierra.hrms.repository;

 
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.blisssierra.hrms.entity.AdminMessage;

public interface AdminMessageRepository extends JpaRepository<AdminMessage, Long> {

    List<AdminMessage> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);
}
