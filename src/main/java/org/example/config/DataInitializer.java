package org.example.config;

import org.example.model.Property;
import org.example.model.PropertyType;
import org.example.model.Role;
import org.example.model.User;
import org.example.repository.PropertyRepository;
import org.example.repository.RoleRepository;
import org.example.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Создаем роли
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> {
                    Role role = new Role("ROLE_ADMIN");
                    return roleRepository.save(role);
                });

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> {
                    Role role = new Role("ROLE_USER");
                    return roleRepository.save(role);
                });

        // Создаем админа, если его нет
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin"));
            admin.setEmail("admin@example.com");
            admin.setFullName("Администратор");
            admin.addRole(adminRole);
            admin.addRole(userRole);
            userRepository.save(admin);
        }

        // Создаем тестовые данные, если их нет
        if (propertyRepository.count() == 0) {
            User testUser = userRepository.findByUsername("admin")
                    .orElseGet(() -> {
                        User user = new User();
                        user.setUsername("testuser");
                        user.setPassword(passwordEncoder.encode("test"));
                        user.setEmail("test@example.com");
                        user.setFullName("Тест Пайдаланушы");
                        user.addRole(userRole);
                        return userRepository.save(user);
                    });

            Property p1 = new Property("Орталықтағы заманауи пәтер",
                    "Заманауи жөндеу, жиһаз және техникамен кең пәтер. Қала орталығындағы тамаша орналасу.",
                    "Ленин көшесі, 15 үй, 42 пәтер", PropertyType.APARTMENT,
                    new BigDecimal("45000"), 2, 65.5, "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?w=800");
            p1.setOwner(testUser);
            propertyRepository.save(p1);

            Property p2 = new Property("Баумен жұбайлық үй",
                    "Үлкен бау мен гаражы бар жеке үй. Отбасы үшін идеалды. Тыныш аудан.",
                    "Бау көшесі, 8 үй", PropertyType.HOUSE,
                    new BigDecimal("85000"), 4, 120.0, "https://images.unsplash.com/photo-1568605114967-8130f3a36994?w=800");
            p2.setOwner(testUser);
            propertyRepository.save(p2);

            Property p3 = new Property("Кеңсе бөлмесі",
                    "Бизнес-орталықтағы жарық кеңсе бөлмесі. Пайдалануға дайын.",
                    "Бейбітшілік даңғылы, 25 үй, 301 кеңсе", PropertyType.OFFICE,
                    new BigDecimal("120000"), 1, 85.0, "https://images.unsplash.com/photo-1497366216548-37526070297c?w=800");
            p3.setOwner(testUser);
            propertyRepository.save(p3);

            Property p4 = new Property("Сауда бөлмесі",
                    "Бірінші қабаттағы сауда үшін бөлме. Жоғары ағындылық.",
                    "Сауда көшесі, 12 үй", PropertyType.COMMERCIAL,
                    new BigDecimal("95000"), 0, 150.0, "https://images.unsplash.com/photo-1441986300917-64674bd600d8?w=800");
            p4.setOwner(testUser);
            propertyRepository.save(p4);

            Property p5 = new Property("Жаңа құрылыстағы студия",
                    "Панорамалық терезелері бар жаңа студия. Заманауи жоспарлау.",
                    "Жаңа көше, 5 үй, 12 пәтер", PropertyType.APARTMENT,
                    new BigDecimal("35000"), 1, 35.0, "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=800");
            p5.setOwner(testUser);
            propertyRepository.save(p5);
        }
    }
}

