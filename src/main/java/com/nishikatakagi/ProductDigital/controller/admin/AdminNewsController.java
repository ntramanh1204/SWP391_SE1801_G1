package com.nishikatakagi.ProductDigital.controller.admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.nishikatakagi.ProductDigital.dto.UserSessionDto;
import com.nishikatakagi.ProductDigital.model.News;
import com.nishikatakagi.ProductDigital.model.User;
import com.nishikatakagi.ProductDigital.service.NewsService;
import com.nishikatakagi.ProductDigital.service.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Calendar;
import java.util.List;

@Controller
@RequestMapping("/admin-news")
public class AdminNewsController {
    @Autowired
    private NewsService newsService;
    @Autowired
    private UserService userService;

    private final String UPLOAD_DIR = "src/main/resources/static/assets/images/news/";

    @GetMapping
    public String listNews(Model model) {
        List<News> newsList = newsService.findAll();
        model.addAttribute("newsList", newsList);
        return "pages/news/listNews";
    }

    @GetMapping("/create")
    public String createNewsForm(Model model) {
        News news = new News();
        news.setDate(Calendar.getInstance().getTime());
        model.addAttribute("news", news);
        return "pages/news/detailNews";
    }

    @GetMapping("/edit/{id}")
    public String editNewsForm(@PathVariable int id, Model model) {
        News news = newsService.findById(id);
        if (news == null) {
            return "publics/404";
        }
        model.addAttribute("news", news);
        return "pages/news/detailNews";
    }

    @PostMapping(value = { "/create", "/edit/{id}" })
    public String saveOrUpdateNews(
            @PathVariable(required = false) Integer id,
            @Valid @ModelAttribute("news") News news,
            BindingResult result,
            @RequestParam(value = "imageType", required = false) String imageType,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam(value = "imageUrl", required = false) String imageUrl,
            HttpSession session) {
        if (result.hasErrors()) {
            if (id != null) {
                news.setId(id);
            }
            return "pages/news/detailNews";
        }

        UserSessionDto userDtoSession = (UserSessionDto) session.getAttribute("user_sess");
        User user = userService.findUserDBByUserSession(userDtoSession);
        news.setAuthor(user);

        // Handle image upload
        if ("file".equals(imageType) && imageFile != null && !imageFile.isEmpty()) {
            String storageFileName = imageFile.getOriginalFilename();
            try {
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                Files.copy(imageFile.getInputStream(), Paths.get(UPLOAD_DIR + storageFileName),
                        StandardCopyOption.REPLACE_EXISTING);
                news.setImage(storageFileName);
            } catch (IOException e) {
                result.rejectValue("image", "error.image", "Failed to upload image.");
                return "pages/news/detailNews";
            }
        } else if ("url".equals(imageType) && imageUrl != null && !imageUrl.isEmpty()) {
            if (isValidImageUrl(imageUrl)) {
                news.setImage(imageUrl);
            } else {
                result.rejectValue("image", "error.image", "Invalid image URL or file not found in assets.");
                return "pages/news/detailNews";
            }
        }

        if (id != null) { // It's an update operation
            News existingNews = newsService.findById(id);
            if (existingNews != null && existingNews.getImage() != null && !existingNews.getImage().isEmpty()) {
                if ("file".equals(imageType) && imageFile != null && !imageFile.isEmpty()) {
                    // If a new file is being uploaded, delete the old image only if it was a local
                    // file
                    if (!isValidImageUrl(existingNews.getImage())) { // Check if old image is a local file
                        String oldImagePath = UPLOAD_DIR + existingNews.getImage();
                        try {
                            Path path = Paths.get(oldImagePath);
                            if (Files.exists(path)) {
                                Files.delete(path);
                            }
                        } catch (IOException e) {
                            throw new RuntimeException("Error deleting old image for news with ID: " + id, e);
                        }
                    }
                }
            }
            news.setId(id);
        }
        newsService.save(news);
        return "redirect:/admin-news";
    }

    private boolean isValidImageUrl(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }
        // Check if it's a local asset path
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            String absolutePath = System.getProperty("user.dir") + "/src/main/resources/static" + url;
            Path path = Paths.get(absolutePath);
            return Files.exists(path);
        }
        // It's an external URL, so keep the existing check
        return url.startsWith("http://") || url.startsWith("https://");
    }

    @GetMapping("/delete/{id}")
    public String deleteNews(@PathVariable int id) {
        if (newsService.findById(id) == null) {
            return "publics/404";
        }
        newsService.deleteById(id);
        return "redirect:/admin-news";
    }
}
