package com.auth.system.repository;

import com.auth.system.entity.SecurityQuestion;
import com.auth.system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SecurityQuestionRepository extends JpaRepository<SecurityQuestion, Long> {
    List<SecurityQuestion> findByUser(User user);
    List<SecurityQuestion> findByUserId(Long userId);
}