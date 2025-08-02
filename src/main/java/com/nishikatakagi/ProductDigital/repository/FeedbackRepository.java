package com.nishikatakagi.ProductDigital.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.nishikatakagi.ProductDigital.model.Feedback;
import com.nishikatakagi.ProductDigital.model.User;

@Repository

public interface FeedbackRepository extends JpaRepository<Feedback, Integer> {

    List<Feedback> findByCreatedBy(User user);
    
}
