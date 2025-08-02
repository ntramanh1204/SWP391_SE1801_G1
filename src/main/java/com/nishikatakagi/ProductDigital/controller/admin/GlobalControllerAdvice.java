package com.nishikatakagi.ProductDigital.controller.admin;

import com.nishikatakagi.ProductDigital.model.Header;
import com.nishikatakagi.ProductDigital.service.HeaderService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private HeaderService headerService;

    @ModelAttribute("headerItems")
    public List<Header> getHeaderItems() {
        return headerService.getAllHeaders();
    }
}
