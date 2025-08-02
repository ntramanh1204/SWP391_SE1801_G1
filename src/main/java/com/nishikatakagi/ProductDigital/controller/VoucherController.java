package com.nishikatakagi.ProductDigital.controller;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.nishikatakagi.ProductDigital.dto.UserSessionDto;
import com.nishikatakagi.ProductDigital.model.CustomerVoucher;
import com.nishikatakagi.ProductDigital.model.User;
import com.nishikatakagi.ProductDigital.model.Voucher;
import com.nishikatakagi.ProductDigital.service.CustomerVoucherService;
import com.nishikatakagi.ProductDigital.service.UserService;
import com.nishikatakagi.ProductDigital.service.VoucherService;

import jakarta.servlet.http.HttpSession;

@RequestMapping("/voucher")
@Controller
public class VoucherController {

    @Autowired
    UserService userService;
    @Autowired
    HttpSession session;
    @Autowired
    CustomerVoucherService customerVoucherService;
    @Autowired
    VoucherService voucherService;

    @GetMapping("")
    public String getListOfVouchers(Model model) {
        User user = userService.findUserDBByUserSession((UserSessionDto) session.getAttribute("user_sess"));
        List<CustomerVoucher> vouchers = customerVoucherService.getCustomerVouchersByUser(user);
        model.addAttribute("customerVouchers", vouchers);
        return "publics/voucher-list";
    }

    @GetMapping("/detail")
    public String getVoucherDetail(@RequestParam Integer id, Model model) {
        CustomerVoucher voucher = customerVoucherService.getCustomerVoucherById(id);
        model.addAttribute("customerVoucher", voucher);
        return "publics/voucher-detail";
    }

    @GetMapping("/create")
    public String createVoucher(Model model, RedirectAttributes redirectAttributes) {
        User user = userService.findUserDBByUserSession((UserSessionDto) session.getAttribute("user_sess"));
        // check if user have voucher in one month
        List<CustomerVoucher> vouchersCustomer = customerVoucherService.getCustomerVouchersByUser(user);
        // pick the lattest received date
        Date lattestReceivedDate = new Date(0);
        for (CustomerVoucher customerVoucher : vouchersCustomer) {
            if (customerVoucher.getReceivedDate().after(lattestReceivedDate)) {
                lattestReceivedDate = customerVoucher.getReceivedDate();
            }
        }
        // Assuming lattestReceivedDate is of type Date
        LocalDate lattestReceivedLocalDate = lattestReceivedDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        // Check if the latest received date is in the same month and year
        if (lattestReceivedLocalDate.getMonth() == LocalDate.now().getMonth() &&
                lattestReceivedLocalDate.getYear() == LocalDate.now().getYear()) {
            redirectAttributes.addFlashAttribute("message", "Bạn đã nhận voucher trong tháng này");
            return "redirect:/voucher";
        }
        // Pick a random voucher in the database
        List<Voucher> raw_vouchers = voucherService.getAllVouchers();
        // pick active voucher
        List<Voucher> vouchers = new ArrayList<>();

        for (Voucher voucher : raw_vouchers) {
            if (voucher.getIsActive()&&voucher.getExpiredDate().after(new Date())) { 
                vouchers.add(voucher);
            }
        }
        if (vouchers.isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "Hiện tại không có voucher nào khả dụng");
            return "redirect:/voucher";
        }
        Voucher voucher = vouchers.get((int) (Math.random() * vouchers.size()));
        model.addAttribute("voucher", voucher);
        // create user voucher
        CustomerVoucher customerVoucher = new CustomerVoucher();
        customerVoucher.setVoucher(voucher);
        customerVoucher.setUser(user);
        customerVoucher.setReceivedDate(java.sql.Date.valueOf(LocalDate.now()));
        customerVoucherService.saveCustomerVoucher(customerVoucher);
        // deactive voucher
        voucher.setIsActive(false);
        voucherService.saveVoucher(voucher);
        return "redirect:/voucher/detail?id=" + customerVoucher.getId();
    }

}
