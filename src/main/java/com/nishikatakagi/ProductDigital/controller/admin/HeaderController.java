package com.nishikatakagi.ProductDigital.controller.admin;

import com.nishikatakagi.ProductDigital.model.Header;
import com.nishikatakagi.ProductDigital.service.HeaderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/HeaderAdmin")
public class HeaderController {

    @Autowired
    private HeaderService headerService;

    @GetMapping("")
    public String displayHeaders(Model model) {
        List<Header> listHeader = headerService.getAllHeaders();
        if (listHeader.isEmpty()) {
            model.addAttribute("error", "Không có header nào");
        } else {
            model.addAttribute("listHeader", listHeader);
        }
        return "pages/header/HeaderAdmin";
    }

    @GetMapping("/create")
    public String createHeaderForm(Model model) {
        model.addAttribute("header", new Header());
        return "pages/header/CreateHeader";
    }

    @PostMapping("")
    public String saveHeader(@Valid @ModelAttribute Header header, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "pages/header/CreateHeader";
        }
        headerService.createHeader(header);
        return "redirect:/HeaderAdmin"; // Điều hướng về trang danh sách sau khi tạo
    }

    @GetMapping("/{id}")
    public String getHeaderById(@PathVariable Long id, Model model) {
        Header header = headerService.getHeaderById(id);
        if (header == null) {
            model.addAttribute("error", "Header không tồn tại");
            return "redirect:/HeaderAdmin";
        }
        model.addAttribute("header", header);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        model.addAttribute("formattedCreatedAt", header.getCreatedAt() != null ? header.getCreatedAt().format(formatter) : "N/A");
        model.addAttribute("formattedUpdatedAt", header.getUpdatedAt() != null ? header.getUpdatedAt().format(formatter) : "N/A");

        return "pages/header/DetailHeader";
    }

    @PostMapping("/{id}")
    public String updateHeader(@PathVariable Long id, @Valid @ModelAttribute Header headerDetails, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "pages/header/DetailHeader";
        }
        Header existingHeader = headerService.getHeaderById(id);
        if (existingHeader != null) {
            existingHeader.setTitle(headerDetails.getTitle());
            existingHeader.setUrl(headerDetails.getUrl());
            headerService.updateHeader(id, existingHeader);
        }
        return "redirect:/HeaderAdmin";
    }

    @PostMapping("/{id}/delete")
    public String deleteHeader(@PathVariable Long id) {
        headerService.deleteHeader(id);
        return "redirect:/HeaderAdmin";
    }
}
