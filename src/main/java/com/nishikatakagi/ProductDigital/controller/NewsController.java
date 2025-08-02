package com.nishikatakagi.ProductDigital.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.nishikatakagi.ProductDigital.model.News;
import com.nishikatakagi.ProductDigital.service.NewsService;

@RequestMapping("/news")
@Controller
public class NewsController {
    @Autowired
    private NewsService newsService;

    @GetMapping("")
    public String showNewsPage(Model model) {
        List<News> newsList = newsService.findAll();
        model.addAttribute("newsList", newsList);
        return "publics/news.html";
    }

    @GetMapping("/detail/{id}")
    public String showNewsDetailPage(@PathVariable int id, Model model) {
        News news = newsService.findById(id);
        if (news != null) {
            model.addAttribute("news", news);
        } else {
            model.addAttribute("message", "News not found");
        }
        return "publics/news-detail.html";
    }
}
