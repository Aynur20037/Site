package org.example.controller;

import org.example.model.Property;
import org.example.model.PropertyType;
import org.example.service.PropertyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private PropertyService propertyService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("properties", propertyService.getAllProperties());
        return "index";
    }

    @GetMapping("/property/{id}")
    public String propertyDetails(@PathVariable Long id, Model model) {
        return propertyService.getPropertyById(id)
                .map(property -> {
                    model.addAttribute("property", property);
                    return "property-details";
                })
                .orElse("redirect:/");
    }

    @GetMapping("/search")
    public String search(@RequestParam(required = false) String q, 
                        @RequestParam(required = false) String type,
                        Model model) {
        List<Property> properties;
        
        if (q != null && !q.isEmpty()) {
            properties = propertyService.searchProperties(q);
            model.addAttribute("searchQuery", q);
        } else if (type != null && !type.isEmpty()) {
            try {
                PropertyType propertyType = PropertyType.valueOf(type.toUpperCase());
                properties = propertyService.getPropertiesByType(propertyType);
                model.addAttribute("selectedType", propertyType);
            } catch (IllegalArgumentException e) {
                properties = propertyService.getAllProperties();
            }
        } else {
            properties = propertyService.getAllProperties();
        }
        
        model.addAttribute("properties", properties);
        return "search";
    }
}

