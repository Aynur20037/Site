package org.example.service;

import org.example.model.Property;
import org.example.model.PropertyType;
import org.example.model.User;
import org.example.repository.PropertyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PropertyService {
    
    @Autowired
    private PropertyRepository propertyRepository;

    public List<Property> getAllProperties() {
        return propertyRepository.findAll();
    }

    public List<Property> getPropertiesByType(PropertyType type) {
        return propertyRepository.findByType(type);
    }

    public Optional<Property> getPropertyById(Long id) {
        return propertyRepository.findById(id);
    }

    public List<Property> searchProperties(String query) {
        return propertyRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrAddressContainingIgnoreCase(
                query, query, query);
    }

    @Transactional
    public Property saveProperty(Property property, User owner) {
        property.setOwner(owner);
        return propertyRepository.save(property);
    }

    public List<Property> getPropertiesByOwner(User owner) {
        return propertyRepository.findByOwnerId(owner.getId());
    }

    @Transactional
    public void deleteProperty(Long id) {
        propertyRepository.deleteById(id);
    }
}
