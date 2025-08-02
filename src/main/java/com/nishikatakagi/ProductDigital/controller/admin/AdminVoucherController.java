package com.nishikatakagi.ProductDigital.controller.admin;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.nishikatakagi.ProductDigital.model.Voucher;
import com.nishikatakagi.ProductDigital.service.VoucherService;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/voucherAdmin")
public class AdminVoucherController {
    @Autowired
    private VoucherService voucherService;

    @GetMapping("")
    public String getListOfVouchers(Model model) {
        List<Voucher> vouchers = voucherService.getAllVouchers();
        // check if the voucher is expired then auto deactive
        for (Voucher voucher : vouchers) {
            if (voucher.getExpiredDate().before(new Date())) {
                voucher.setIsActive(false);
                voucherService.saveVoucher(voucher);
            }
        }
        model.addAttribute("vouchers", vouchers);
        return "pages/voucher/voucher-list";
    }

    @GetMapping("/create")
    public String createVoucher(Model model) {
        Voucher voucher = new Voucher();
        model.addAttribute("voucher", voucher);
        return "pages/voucher/voucher-create";
    }

    @PostMapping("/create")
    public String createVoucher(@RequestParam("code") String code, @RequestParam("description") String description,
            @RequestParam("discount") String discount, @RequestParam("expiredDate") String expiredDate,
            @RequestParam("platform") String platform,
            Model model,
            RedirectAttributes redirectAttributes) {
        Boolean isActive = true;
        Date expiredDatePre = new Date();
        
        try {
            expiredDatePre = new SimpleDateFormat("yyyy-MM-dd").parse(expiredDate);
        } catch (ParseException e) {
            redirectAttributes.addFlashAttribute("message", "Ngày hết hạn không hợp lệ");
            return "redirect:/voucherAdmin/create";
        }
        // check if the voucher is expired then do not create
        if (expiredDatePre.before(new Date())) {
            redirectAttributes.addFlashAttribute("message", "Ngày hết hạn phải sau ngày hiện tại");
            return "redirect:/voucherAdmin/create";
        }
        Integer discountInt = 0;
        try{
            discountInt=Integer.parseInt(discount);
        } catch (NumberFormatException e) {
            redirectAttributes.addFlashAttribute("message", "Discount phải là số");
            return "redirect:/voucherAdmin/create";
        }
        //check discount is valid
        if(discountInt<=0 || discountInt>=100){
            redirectAttributes.addFlashAttribute("message", "Discount phải lớn hơn 0 và nhỏ hơn 100");
            return "redirect:/voucherAdmin/create";
        }
        //check input empty
        if(code.isEmpty() || description.isEmpty() || platform.isEmpty()){
            redirectAttributes.addFlashAttribute("message", "Không được để trống thông tin");
            return "redirect:/voucherAdmin/create";
        }
        //check input full of space
        if(code.trim().isEmpty() || description.trim().isEmpty() || platform.trim().isEmpty()){
            redirectAttributes.addFlashAttribute("message", "Không được để trống thông tin");
            return "redirect:/voucherAdmin/create";
        }
        //check code contains space
        if(code.contains(" ")){
            redirectAttributes.addFlashAttribute("message", "Mã giảm giá không được chứa khoảng trắng");
            return "redirect:/voucherAdmin/create";
        }
        //check code is exist
        List<Voucher> vouchers = voucherService.getAllVouchers();
        for (Voucher voucher : vouchers) {
            if (voucher.getCode().equals(code)) {
                redirectAttributes.addFlashAttribute("message", "Mã giảm giá đã tồn tại");
                return "redirect:/voucherAdmin/create";
            }
        }
        Voucher voucher = new Voucher();
        voucher.setCode(code);
        voucher.setDescription(description);
        voucher.setDiscount(discountInt);
        voucher.setExpiredDate(expiredDatePre);
        voucher.setIsActive(isActive);
        voucher.setPlatform(platform);
        voucherService.saveVoucher(voucher);
        redirectAttributes.addFlashAttribute("message", "Tạo mã giảm giá thành công");
        return "redirect:/voucherAdmin";
    }
    @GetMapping("/deactive")
    public String deactiveVoucher(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
        Voucher voucher = voucherService.getVoucherById(id);
        if (voucher == null) {
            redirectAttributes.addFlashAttribute("error", "Mã giảm giá không tồn tại");
            return "redirect:/voucherAdmin";
        }
        voucher.setIsActive(false);
        voucherService.saveVoucher(voucher);
        redirectAttributes.addFlashAttribute("message", "Ngừng hoạt động mã giảm giá thành công");
        return "redirect:/voucherAdmin";
    }
    @GetMapping("update")
    public String updateVoucher(@RequestParam("id") Integer id, Model model, RedirectAttributes redirectAttributes) {
        Voucher voucher = voucherService.getVoucherById(id);
        if (voucher == null) {
            redirectAttributes.addFlashAttribute("error", "Mã giảm giá không tồn tại");
            return "redirect:/voucherAdmin";
        }
        if(voucher.getIsActive()==false){
            redirectAttributes.addFlashAttribute("error", "Mã giảm giá đã ngừng hoạt động");
            return "redirect:/voucherAdmin";
        }
        model.addAttribute("voucher", voucher);
        return "pages/voucher/voucher-update";
    }
    @PostMapping("update")
    public String updateVoucher(@RequestParam("id") Integer id, @RequestParam("code") String code, @RequestParam("description") String description,
            @RequestParam("discount") String discount, @RequestParam("expiredDate") String expiredDate,
            @RequestParam("platform") String platform,
            Model model,
            RedirectAttributes redirectAttributes) {

        Date expiredDatePre = new Date();
        
        try {
            expiredDatePre = new SimpleDateFormat("yyyy-MM-dd").parse(expiredDate);
        } catch (ParseException e) {
            redirectAttributes.addFlashAttribute("message", "Ngày hết hạn không hợp lệ");
            return "redirect:/voucherAdmin/update?id="+id;
        }
        // check if the voucher is expired then do not create
        if (expiredDatePre.before(new Date())) {
            redirectAttributes.addFlashAttribute("message", "Ngày hết hạn phải sau ngày hiện tại");
            return "redirect:/voucherAdmin/update?id="+id;
        }
        Integer discountInt = 0;
        try{
            discountInt=Integer.parseInt(discount);
        } catch (NumberFormatException e) {
            redirectAttributes.addFlashAttribute("message", "Discount phải là số");
            return "redirect:/voucherAdmin/update?id="+id;
        }
        //check discount is valid
        if(discountInt<=0 || discountInt>=100){
            redirectAttributes.addFlashAttribute("message", "Discount phải lớn hơn 0 và nhỏ hơn 100");
            return "redirect:/voucherAdmin/update?id="+id;
        }
        //check input empty
        if(code.isEmpty() || description.isEmpty() || platform.isEmpty()){
            redirectAttributes.addFlashAttribute("message", "Không được để trống thông tin");
            return "redirect:/voucherAdmin/update?id="+id;
        }
        //check input full of space
        if(code.trim().isEmpty() || description.trim().isEmpty() || platform.trim().isEmpty()){
            redirectAttributes.addFlashAttribute("message", "Không được để trống thông tin");
            return "redirect:/voucherAdmin/update?id="+id;
        }
        //check code contains space
        if(code.contains(" ")){
            redirectAttributes.addFlashAttribute("message", "Mã giảm giá không được chứa khoảng trắng");
            return "redirect:/voucherAdmin/update?id="+id;
        }
        Voucher voucher = voucherService.getVoucherById(id);
        voucher.setCode(code);
        voucher.setDescription(description);
        voucher.setDiscount(discountInt);
        voucher.setExpiredDate(expiredDatePre);
        voucher.setPlatform(platform);
        voucherService.saveVoucher(voucher);
        redirectAttributes.addFlashAttribute("message", "Cập nhật mã giảm giá thành công");
        return "redirect:/voucherAdmin";
    }


}
