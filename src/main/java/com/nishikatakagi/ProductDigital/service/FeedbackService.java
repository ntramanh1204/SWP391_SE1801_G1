package com.nishikatakagi.ProductDigital.service;

import java.util.List;
import com.nishikatakagi.ProductDigital.model.Feedback;
import com.nishikatakagi.ProductDigital.model.User;

public interface FeedbackService {

    List<Feedback> getAllFeedbacksByUser(User user);

    void saveFeedback(Feedback feedback);

    void deleteFeedback(Feedback feedback);

    Feedback getFeedbackById(Integer id);

    List<Feedback> getAllFeedbacks();

}
