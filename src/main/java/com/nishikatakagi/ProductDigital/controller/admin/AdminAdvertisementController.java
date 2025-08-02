package com.nishikatakagi.ProductDigital.controller.admin;

import com.nishikatakagi.ProductDigital.model.Advertisement;
import com.nishikatakagi.ProductDigital.service.AdvertisementService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/admin-ads")
public class AdminAdvertisementController {

    @Autowired
    private AdvertisementService advertisementService;

    private final String UPLOAD_DIR = "src/main/resources/static/assets/images/ads/";

    @GetMapping
    public String listAds(Model model) {
        List<Advertisement> adsList = advertisementService.findAll();
        model.addAttribute("adsList", adsList);
        return "pages/ads/listAds";
    }

    @GetMapping("/create")
    public String createAdForm(Model model) {
        model.addAttribute("advertisement", new Advertisement());
        return "pages/ads/detailAd";
    }

    @GetMapping("/edit/{id}")
    public String editAdForm(@PathVariable int id, Model model) {
        Advertisement ad = advertisementService.findById(id);
        if (ad == null) {
            return "publics/404";
        }
        model.addAttribute("advertisement", ad);
        return "pages/ads/detailAd";
    }

    @PostMapping(value = { "/create", "/edit/{id}" })
    public String saveOrUpdateAd(
            @PathVariable(required = false) Integer id,
            @Valid @ModelAttribute("advertisement") Advertisement advertisement,
            BindingResult result,
            @RequestParam(value = "imageType", required = false) String imageType,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam(value = "imageUrl", required = false) String imageUrl,
            Model model) {

        if (result.hasErrors()) {
            return "pages/ads/detailAd";
        }

        // Handle image upload or URL
        if ("file".equals(imageType) && imageFile != null && !imageFile.isEmpty()) {
            String fileName = processImageUpload(imageFile);
            if (fileName == null) {
                result.rejectValue("image", "error.advertisement", "Failed to upload image");
            } else {
                advertisement.setImage(fileName);
            }
        } else if ("url".equals(imageType) && imageUrl != null && !imageUrl.isEmpty()) {
            advertisement.setImage(imageUrl);
        } else {
            result.rejectValue("image", "error.advertisement", "Please upload an image or provide a valid URL");
        }

        // Validate dates
        if (advertisement.getStartDate() != null && advertisement.getEndDate() != null) {
            if (advertisement.getEndDate().before(advertisement.getStartDate())) {
                result.rejectValue("endDate", "error.advertisement", "End date must be after or equal to start date");
            }

            Date today = new Date(); // Get the current date

            // Check if endDate is after today
            if (!advertisement.getEndDate().after(today)) {
                result.rejectValue("endDate", "error.advertisement", "End date must be after today");
            }

            // Calculate the difference in days between the two dates
            LocalDate startLocalDate = advertisement.getStartDate().toInstant().atZone(ZoneId.systemDefault())
                    .toLocalDate();
            LocalDate endLocalDate = advertisement.getEndDate().toInstant().atZone(ZoneId.systemDefault())
                    .toLocalDate();

            long daysDifference = ChronoUnit.DAYS.between(startLocalDate, endLocalDate);

            if (daysDifference < 1) {
                result.rejectValue("endDate", "error.advertisement",
                        "End date must be at least one day after the start date");
            }
        }

        if (result.hasErrors()) {
            return "pages/ads/detailAd";
        }

        advertisementService.save(advertisement);
        return "redirect:/admin-ads";
    }

    private String processImageUpload(MultipartFile imageFile) {
        try {
            String fileName = imageFile.getOriginalFilename();
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            Files.copy(imageFile.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private boolean isValidImageUrl(String url) {
        // You can implement more sophisticated URL validation here
        return url.matches("^(http|https)://.*\\.(png|jpg|jpeg|gif)$");
    }

    @GetMapping("/delete/{id}")
    public String deleteAd(@PathVariable int id) {
        if (advertisementService.findById(id) == null) {
            return "publics/404";
        }
        advertisementService.deleteById(id);
        return "redirect:/admin-ads";
    }
}