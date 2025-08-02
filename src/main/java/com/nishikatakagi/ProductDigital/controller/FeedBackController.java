package com.nishikatakagi.ProductDigital.controller;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.nishikatakagi.ProductDigital.dto.UserSessionDto;
import com.nishikatakagi.ProductDigital.model.Feedback;
import com.nishikatakagi.ProductDigital.model.User;
import com.nishikatakagi.ProductDigital.service.FeedbackService;
import com.nishikatakagi.ProductDigital.service.UserService;

import jakarta.servlet.http.HttpSession;

@RequestMapping("/feedback")
@Controller
public class FeedBackController {
    @Autowired
    FeedbackService feedbackService;
    @Autowired
    UserService userService;
    @Autowired
    HttpSession session;
    @GetMapping("")
    public String getListOfFeedbacks(Model model) {
        User user = userService.findUserDBByUserSession((UserSessionDto) session.getAttribute("user_sess"));
        List<Feedback> feedbacks = feedbackService.getAllFeedbacksByUser(user);
        model.addAttribute("feedbacks", feedbacks);
        return "publics/feedback.html";
    }
    @GetMapping("/create")
    public String addFeedback(Model model) {
        Feedback feedback = new Feedback();
        model.addAttribute("feedback", feedback);
        return "publics/create-feedback.html";
    }

    @PostMapping("/create")
    public String addFeedback(@RequestParam("rating") String ratingRaw, @RequestParam("feedbackContent") String feedbackContent,RedirectAttributes redirectAttributes) {
        //check rating from 1-5
        Integer rating = 0;
        try {
            rating = Integer.parseInt(ratingRaw);
        } catch (NumberFormatException e) {
            redirectAttributes.addFlashAttribute("error", "Rating phải là số");
            return "redirect:/feedback/create";
        }
        if (rating < 1 || rating > 5) {
            redirectAttributes.addFlashAttribute("error", "Rating phải từ 1-5");
            return "redirect:/feedback/create";
        }
        //check feedback content is full of space
        if (feedbackContent.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Nội dung phản hồi không được để trống");
            return "redirect:/feedback/create";
        }
        User user = userService.findUserDBByUserSession((UserSessionDto) session.getAttribute("user_sess"));
        Feedback feedback = new Feedback();
        feedback.setCreatedBy(user);
        feedback.setRating(rating);
        feedback.setFeedbackContent(feedbackContent);
        feedback.setStatus("Unread");
        feedback.setCreatedDate(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
        feedbackService.saveFeedback(feedback);
        return "redirect:/feedback";
    }
    @GetMapping("/delete")
    public String deleteFeedback(@RequestParam("id") Integer id) {
        //check feedback is belong to user
        User user = userService.findUserDBByUserSession((UserSessionDto) session.getAttribute("user_sess"));
        Feedback feedback = feedbackService.getFeedbackById(id);
        if(feedback == null) {
            return "publics/404.html";
        }
        if (!feedback.getCreatedBy().equals(user)) {
            return "publics/404.html";
        }
        feedbackService.deleteFeedback(feedback);
        return "redirect:/feedback";
    }
    @GetMapping("/update")
    public String updateFeedback(@RequestParam("id") Integer id, Model model, RedirectAttributes attributes) {
        //check feedback is belong to user
        User user = userService.findUserDBByUserSession((UserSessionDto) session.getAttribute("user_sess"));
        Feedback feedback = feedbackService.getFeedbackById(id);
        if(feedback == null) {
            return "publics/404.html";
        }
        if (!feedback.getCreatedBy().equals(user)) {
            return "publics/404.html";
        }
        //check if feedback is completed
        if(feedback.getStatus().equals("completed")) {
            attributes.addFlashAttribute("error", "Phản hồi đã hoàn thành không thể chỉnh sửa");
            return "redirect:/feedback";
        }
        model.addAttribute("feedback", feedback);
        return "publics/update-feedback.html";
    }
    @PostMapping("/update")
    public String updateFeedback(@RequestParam("id") Integer id, @RequestParam("rating") String rating, @RequestParam("feedbackContent") String feedbackContent, RedirectAttributes redirectAttributes) {
        //check rating from 1-5
        int ratingConvert = 0;
        try{
            ratingConvert= Integer.parseInt(rating);
        } catch (NumberFormatException e) {
            redirectAttributes.addFlashAttribute("error", "Rating phải là số");
            return "redirect:/feedback/update?id=" + id;
        }
        if (ratingConvert < 1 || ratingConvert > 5) {
            redirectAttributes.addFlashAttribute("error", "Rating phải từ 1-5");
            return "redirect:/feedback/update?id=" + id;
        }
        //check feedback content is full of space
        if (feedbackContent.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Nội dung phản hồi không được để trống");
            return "redirect:/feedback/update?id=" + id;
        }
        //check feedback is belong to user
        User user = userService.findUserDBByUserSession((UserSessionDto) session.getAttribute("user_sess"));
        Feedback feedback = feedbackService.getFeedbackById(id);
        if(feedback == null) {
            return "publics/404.html";
        }
        if (!feedback.getCreatedBy().equals(user)) {
            return "publics/404.html";
        }
        //check if feedback is completed
        if(feedback.getStatus().equals("completed")) {
            redirectAttributes.addFlashAttribute("error", "Phản hồi đã hoàn thành không thể chỉnh sửa");
            return "redirect:/feedback";
        }
        feedback.setRating(ratingConvert);
        feedback.setFeedbackContent(feedbackContent);
        feedbackService.saveFeedback(feedback);
        return "redirect:/feedback";
    }
    @GetMapping("/detail")
    public String detailFeedback(@RequestParam("id") Integer id, Model model) {
        //check feedback is belong to user
        User user = userService.findUserDBByUserSession((UserSessionDto) session.getAttribute("user_sess"));
        Feedback feedback = feedbackService.getFeedbackById(id);
        if(feedback == null) {
            return "publics/404.html";
        }
        if (user.getRoleId()!=1&&!feedback.getCreatedBy().equals(user)) {
            return "publics/404.html";
        }
        //check if feedback is completed
        if(!feedback.getStatus().equals("Completed")) {
            return "publics/404.html";
        }
        model.addAttribute("feedback", feedback);
        return "publics/detail-feedback.html";
    }

}
