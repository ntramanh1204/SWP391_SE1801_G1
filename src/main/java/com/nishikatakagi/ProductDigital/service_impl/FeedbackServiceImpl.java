package com.nishikatakagi.ProductDigital.service_impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nishikatakagi.ProductDigital.model.Feedback;
import com.nishikatakagi.ProductDigital.model.User;
import com.nishikatakagi.ProductDigital.repository.FeedbackRepository;
import com.nishikatakagi.ProductDigital.service.FeedbackService;

@Service
public class FeedbackServiceImpl implements FeedbackService {
    @Autowired
    FeedbackRepository feedbackRepository;
    @Override
    public List<Feedback> getAllFeedbacksByUser(User user) {
        return feedbackRepository.findByCreatedBy(user);
    }
    @Override
    public void saveFeedback(Feedback feedback) {
        feedbackRepository.save(feedback);
    }
    @Override
    public void deleteFeedback(Feedback feedback) {
        feedbackRepository.delete(feedback);
    }
    @Override
    public Feedback getFeedbackById(Integer id) {
        return feedbackRepository.findById(id).get();
    }
    @Override
    public List<Feedback> getAllFeedbacks() {
        return feedbackRepository.findAll();
    }
    
}
