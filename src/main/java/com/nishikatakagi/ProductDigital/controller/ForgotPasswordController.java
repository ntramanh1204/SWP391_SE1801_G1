package com.nishikatakagi.ProductDigital.controller;

import java.util.Date;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.nishikatakagi.ProductDigital.dto.UserRecoverPasswordDto;
import com.nishikatakagi.ProductDigital.dto.UserRecoverPasswordSmsDto;
import com.nishikatakagi.ProductDigital.dto.UserResetPasswordDto;
import com.nishikatakagi.ProductDigital.dto.UserSessionDto;
import com.nishikatakagi.ProductDigital.model.Token;
import com.nishikatakagi.ProductDigital.model.TokenType;
import com.nishikatakagi.ProductDigital.model.User;
import com.nishikatakagi.ProductDigital.repository.TokenRepository;
import com.nishikatakagi.ProductDigital.service.EmailService;
import com.nishikatakagi.ProductDigital.service.OtpService;
import com.nishikatakagi.ProductDigital.service.TokenService;
import com.nishikatakagi.ProductDigital.service.SecurityService;
import com.nishikatakagi.ProductDigital.service.SmsService;
import com.nishikatakagi.ProductDigital.service.UserService;

@Controller
@EnableAsync
public class ForgotPasswordController {

    @Autowired
    HttpSession session;

    @Autowired
    private UserService userService;

    @Autowired
    EmailService emailService;

    @Autowired
    SecurityService security;

    @Autowired
    TokenRepository tokenRepository;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private SmsService smsService;

    @Autowired
    private OtpService otpService;

    @GetMapping("/forgotPassword")
    public String forgotPassword(Model model) {
        // Check if the user is login or not
        UserSessionDto user = (UserSessionDto) session.getAttribute("user_sess");
        if (user != null) {
            return "redirect:/";
        } else {
            UserRecoverPasswordDto userDTO = new UserRecoverPasswordDto();
            model.addAttribute("user", userDTO);
            return "/publics/forgot-password";
        }
    }

    @PostMapping("/forgotPassword")
    @Transactional
    public String forgotPasswordProcess(@ModelAttribute UserRecoverPasswordDto userDTO, Model model,
            RedirectAttributes redirectAttributes) {

        User user = userService.findUserDBByUserEmail(userDTO.getEmail());
        if (user != null && !user.isDeleted()) {
            // Delete existing password reset tokens for this user
            tokenRepository.deleteByUserAndTokenType(user, TokenType.PASSWORD_RESET);

            // Generate and save a new reset token
            String token = tokenService.generateToken(user, TokenType.PASSWORD_RESET);
            session.setAttribute("passwordResetToken_" + user.getEmail(), token);
            CompletableFuture.runAsync(() -> {
                try {
                    emailService.sendPasswordResetEmail(user.getEmail(), token);
                } catch (MessagingException e) {
                    e.printStackTrace();
                }
            });
            return "publics/sent-email-success.html";
        } else {
            model.addAttribute("user", userDTO);
            if (user == null) {
                model.addAttribute("error", "Tài khoản không tồn tại");
            } else {
                model.addAttribute("error", "Tài khoản của bạn đã bị khóa");
            }
            return "publics/forgot-password";
        }
    }

    @GetMapping("/forgotPasswordSms")
    public String forgotPasswordSms(Model model) {
        UserRecoverPasswordSmsDto userDTO = new UserRecoverPasswordSmsDto();
        model.addAttribute("user", userDTO);
        return "/publics/forgot-password-sms";
    }

    @PostMapping("/forgotPasswordSms")
    @Transactional
    public String forgotPasswordSmsProcess(@Valid @ModelAttribute("user") UserRecoverPasswordSmsDto userDTO,
            BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "publics/forgot-password-sms";
        }

        User user = userService.findUserByPhone(userDTO.getPhone());
        if (user != null && !user.isDeleted()) {
            String otp = otpService.generateOtp(user.getPhone());
            smsService.sendSms(user.getPhone(), "Your password reset OTP: " + otp);
            session.setAttribute("passwordResetOtp_" + user.getPhone(), otp);
            model.addAttribute("userId", user.getId());
            return "publics/verify-otp";
        } else {
            if (user == null) {
                model.addAttribute("error", "Số điện thoại không tồn tại trong hệ thống");
            } else if (user.isDeleted()) {
                model.addAttribute("error", "Tài khoản của bạn đã bị khóa");
            }
            return "publics/forgot-password-sms";
        }
    }

    @GetMapping("/forgotPassword/reset")
    public String showResetPasswordPage(Model model, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("passwordResetUserId");
        if (userId == null) {
            return "redirect:/forgotPassword";
        }
        model.addAttribute("user", new UserResetPasswordDto());
        return "publics/reset-password";
    }

    @GetMapping("/forgotPassword/reset/{token}")
    public String showPage(@PathVariable String token, Model model, RedirectAttributes redirectAttributes) {
        if (token == null || token.isEmpty()) {
            return "redirect:/forgotPassword";
        }
        Token resetToken = tokenRepository.findByTokenAndTokenType(token, TokenType.PASSWORD_RESET);

        // if resetToken is not null and not expired
        if (resetToken != null && resetToken.getExpiryDateTime().after(new Date())) {
            model.addAttribute("email", resetToken.getUser().getEmail());
            model.addAttribute("user", new UserResetPasswordDto());
            return "publics/reset-password.html";
        }

        redirectAttributes.addFlashAttribute("resetTokenExpired", true);
        return "redirect:/forgotPassword";
    }

    @PostMapping("/forgotPassword/reset")
    public String resetPassword(@Valid @ModelAttribute("user") UserResetPasswordDto userResetPasswordDto,
            BindingResult bindingResult, Model model,
            RedirectAttributes redirectAttributes,
            HttpSession session) {

        if (bindingResult.hasErrors()) {
            return "publics/reset-password";
        }

        Integer userId = (Integer) session.getAttribute("passwordResetUserId");
        if (userId == null) {
            redirectAttributes.addFlashAttribute("error", "Invalid password reset session");
            return "redirect:/forgotPassword";
        }

        // User user = userService.findById(userId);
        userService.changePassword(userId, userResetPasswordDto.getNewPassword());

        // Remove user ID from session after successful reset
        session.removeAttribute("passwordResetUserId");

        redirectAttributes.addFlashAttribute("passwordResetted", true);
        return "redirect:/login";
    }

    @PostMapping("/forgotPassword/verify-otp/{userId}")
    public String verifyOtp(
            @PathVariable int userId,
            @RequestParam("otp") String otp,
            RedirectAttributes redirectAttributes) {
        User user = userService.findById(userId);
        String storedOtp = (String) session.getAttribute("passwordResetOtp_" + user.getPhone());

        if (storedOtp != null && storedOtp.equals(otp)) {
            session.removeAttribute("passwordResetOtp_" + user.getPhone());

            // Store the user ID in the session for the password reset process
            session.setAttribute("passwordResetUserId", userId);

            // Redirect to the reset password page
            return "redirect:/forgotPassword/reset";
        } else {
            redirectAttributes.addFlashAttribute("error", "Invalid OTP. Please try again.");
            return "redirect:/forgotPassword/verify-otp/" + userId;
        }
    }
}
