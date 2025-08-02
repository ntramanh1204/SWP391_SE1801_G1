package com.nishikatakagi.ProductDigital.controller.admin;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.nishikatakagi.ProductDigital.dto.UserSessionDto;
import com.nishikatakagi.ProductDigital.model.Feedback;
import com.nishikatakagi.ProductDigital.model.User;
import com.nishikatakagi.ProductDigital.service.FeedbackService;
import com.nishikatakagi.ProductDigital.service.UserService;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
@RequestMapping("/feedbackAdmin")
public class AdminFeedbackController {
    @Autowired
    FeedbackService feedbackService;
    @Autowired
    UserService userService;
    @Autowired
    HttpSession session;

    @GetMapping("")
    public String showFeedbackList(Model model) {
        List<Feedback> feedbacks = feedbackService.getAllFeedbacks();
        model.addAttribute("feedbacks", feedbacks);
        return "pages/feedback/feedback-list";
    }

    @GetMapping("/pending")
    public String pendingFeedback(@RequestParam String id) {
        Feedback feedback = feedbackService.getFeedbackById(Integer.parseInt(id));
        feedback.setStatus("Pending");
        feedbackService.saveFeedback(feedback);
        return "redirect:/feedbackAdmin";
    }

    @GetMapping("/answer")
    public String answerFeedback(@RequestParam String id, Model model, RedirectAttributes redirectAttributes) {
        Feedback feedback = feedbackService.getFeedbackById(Integer.parseInt(id));
        // check if feedback is null
        if (feedback == null) {
            redirectAttributes.addFlashAttribute("error", "Phản hồi không tồn tại");
            return "redirect:/feedbackAdmin";
        }
        // check if feedback is already answered
        if (feedback.getStatus().equals("Completed")) {
            redirectAttributes.addFlashAttribute("error", "Phản hồi đã được trả lời");
            return "redirect:/feedbackAdmin";
        }
        // show feedback answer form
        model.addAttribute("feedback", feedback);
        return "pages/feedback/feedback-answer";
    }

    @PostMapping("/answer")
    public String answerFeedback(@RequestParam String id, @RequestParam String answerContent,
            RedirectAttributes redirectAttributes) {
        User user = userService.findUserDBByUserSession((UserSessionDto) session.getAttribute("user_sess"));
        Feedback feedback = feedbackService.getFeedbackById(Integer.parseInt(id));
        // check if feedback is null
        if (feedback == null) {
            redirectAttributes.addFlashAttribute("error", "Phản hồi không tồn tại");
            return "redirect:/feedbackAdmin";
        }
        // check if feedback is already answered
        if (feedback.getStatus().equals("Completed")) {
            redirectAttributes.addFlashAttribute("error", "Phản hồi đã được trả lời");
            return "redirect:/feedbackAdmin";
        }
        // check if answer is empty
        if (answerContent.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Nội dung trả lời không được để trống");
            return "redirect:/feedbackAdmin/answer?id=" + id;
        }
        feedback.setAnsweredBy(user);
        feedback.setAnsweredDate(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
        feedback.setAnswerContent(answerContent);
        feedback.setStatus("Completed");
        feedbackService.saveFeedback(feedback);
        return "redirect:/feedbackAdmin";
    }

    @GetMapping("/updateAnswer")
    public String updateAnswerFeedback(@RequestParam String id, Model model, RedirectAttributes redirectAttributes) {
        Feedback feedback = feedbackService.getFeedbackById(Integer.parseInt(id));
        // check if feedback is null
        if (feedback == null) {
            redirectAttributes.addFlashAttribute("error", "Phản hồi không tồn tại");
            return "redirect:/feedbackAdmin";
        }
        // check if feedback is already answered
        if (feedback.getStatus().equals("Pending")) {
            redirectAttributes.addFlashAttribute("error", "Phản hồi chưa được trả lời");
            return "redirect:/feedbackAdmin";
        }

        // show feedback answer form
        model.addAttribute("feedback", feedback);
        return "pages/feedback/update-answer";
    }

    @PostMapping("/updateAnswer")
    public String updateAnswerFeedback(@RequestParam String id, @RequestParam String answerContent,
            RedirectAttributes redirectAttributes) {
        User user = userService.findUserDBByUserSession((UserSessionDto) session.getAttribute("user_sess"));
        Feedback feedback = feedbackService.getFeedbackById(Integer.parseInt(id));
        // check if feedback is null
        if (feedback == null) {
            redirectAttributes.addFlashAttribute("error", "Phản hồi không tồn tại");
            return "redirect:/feedbackAdmin";
        }
        // check if feedback is already answered
        if (feedback.getStatus().equals("Pending")) {
            redirectAttributes.addFlashAttribute("error", "Phản hồi chưa được trả lời");
            return "redirect:/feedbackAdmin";
        }

        // check if answer is empty
        if (answerContent.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Nội dung trả lời không được để trống");
            return "redirect:/feedbackAdmin/updateAnswer?id=" + id;
        }
        feedback.setAnsweredBy(user);
        feedback.setAnsweredDate(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
        feedback.setAnswerContent(answerContent);
        feedbackService.saveFeedback(feedback);
        return "redirect:/feedbackAdmin";
    }
}
