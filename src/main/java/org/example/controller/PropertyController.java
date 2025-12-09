package org.example.controller;

import org.example.model.Property;
import org.example.model.PropertyType;
import org.example.model.User;
import org.example.service.FileStorageService;
import org.example.service.PropertyService;
import org.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Controller
@RequestMapping("/my-properties")
public class PropertyController {

    @Autowired
    private PropertyService propertyService;

    @Autowired
    private UserService userService;

    @Autowired
    private FileStorageService fileStorageService;

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        if (auth == null || !auth.isAuthenticated() || auth.getName() == null || "anonymousUser".equals(auth.getName())) {
            throw new RuntimeException("Пайдаланушы аутентификацияланбаған");
        }
        
        String username = auth.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Пайдаланушы табылмады: " + username));
    }

    @GetMapping("/add")
    public String addPropertyForm(Model model) {
        model.addAttribute("propertyTypes", PropertyType.values());
        return "add-property";
    }

    @PostMapping("/add")
    public String addProperty(@RequestParam String title,
                             @RequestParam String description,
                             @RequestParam String address,
                             @RequestParam PropertyType type,
                             @RequestParam BigDecimal price,
                             @RequestParam int rooms,
                             @RequestParam double area,
                             @RequestParam(required = false) MultipartFile imageFile,
                             @RequestParam(required = false) String imageUrl,
                             Model model) {
        try {
            User user = getCurrentUser();

            Property property = new Property();
            property.setTitle(title);
            property.setDescription(description);
            property.setAddress(address);
            property.setType(type);
            property.setPrice(price);
            property.setRooms(rooms);
            property.setArea(area);
            
            // Приоритет загруженному файлу, если он есть
            if (imageFile != null && !imageFile.isEmpty()) {
                String savedFilePath = fileStorageService.saveFile(imageFile);
                property.setImageUrl(savedFilePath);
            } else if (imageUrl != null && !imageUrl.isEmpty()) {
                property.setImageUrl(imageUrl);
            } else {
                // Дефолтное изображение, если ничего не указано
                property.setImageUrl("https://images.unsplash.com/photo-1568605114967-8130f3a36994?w=800");
            }

            propertyService.saveProperty(property, user);
            return "redirect:/my-properties?success=true";
        } catch (Exception e) {
            model.addAttribute("error", "Қате: " + e.getMessage());
            model.addAttribute("propertyTypes", PropertyType.values());
            return "add-property";
        }
    }

    @GetMapping
    public String myProperties(Model model) {
        try {
            User user = getCurrentUser();

            model.addAttribute("properties", propertyService.getPropertiesByOwner(user));
            return "my-properties";
        } catch (Exception e) {
            model.addAttribute("error", "Қате: " + e.getMessage());
            return "redirect:/login";
        }
    }
}

