package com.proconnect.proconnect;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Random;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initDatabase(ProfessionalRepository proRepo, UserRepository userRepo) {
        return args -> {
            // Seed User
            // Clear old "foreign" data to apply new Indian context
            if (proRepo.count() > 0) {
                System.out.println("Cleaning up old data...");
                proRepo.deleteAll();
            }

            // Seed Admin User if not exists
            if (userRepo.findByEmail("admin@proconnect.com").isEmpty()) {
                User admin = new User();
                admin.setName("Admin User");
                admin.setEmail("admin@proconnect.com");
                admin.setPassword("admin123"); // Consider hashing passwords in a real application
                admin.setRole("ADMIN");
                userRepo.save(admin);
                System.out.println("Admin user seeded: admin@proconnect.com / admin123 (ID: " + admin.getId() + ")");
            }

            // 1. Demo Client
            if (userRepo.findByEmail("client@gmail.com").isEmpty()) {
                User u = new User();
                u.setName("Demo Client");
                u.setEmail("client@gmail.com");
                u.setPassword("password");
                u.setPhone("9999988888");
                u.setCity("Chennai");
                u.setRole("USER");
                userRepo.save(u);
                System.out.println("Seeded Demo User: client@gmail.com");
            }

            // 2. Demo Professional (User Account)
            if (userRepo.findByEmail("pro@proconnect.com").isEmpty()) {
                User proUser = new User();
                proUser.setName("Demo Professional");
                proUser.setEmail("pro@proconnect.com");
                proUser.setPassword("password");
                proUser.setPhone("9876543210");
                proUser.setCity("Bangalore");
                proUser.setRole("PROFESSIONAL");
                userRepo.save(proUser);
                
                Professional p = new Professional();
                p.setUserId(proUser.getId());
                p.setName(proUser.getName());
                p.setEmail(proUser.getEmail());
                p.setPhone(proUser.getPhone());
                p.setCity(proUser.getCity());
                p.setServiceType("Plumber");
                p.setHourlyRate(250.0);
                p.setExperienceYears(5);
                p.setDescription("Expert plumber with 5 years experience.");
                p.setVerified(true);
                proRepo.save(p);
                System.out.println("Seeded pro@proconnect.com");
            }

            // 3. Demo Professional 2 (Electrician)
            if (userRepo.findByEmail("pro2@proconnect.com").isEmpty()) {
                User proUser2 = new User();
                proUser2.setName("Demo Electrician");
                proUser2.setEmail("pro2@proconnect.com");
                proUser2.setPassword("password");
                proUser2.setPhone("9876543211");
                proUser2.setCity("Chennai");
                proUser2.setRole("PROFESSIONAL");
                userRepo.save(proUser2);
                
                Professional p2 = new Professional();
                p2.setUserId(proUser2.getId());
                p2.setName(proUser2.getName());
                p2.setEmail(proUser2.getEmail());
                p2.setPhone(proUser2.getPhone());
                p2.setCity(proUser2.getCity());
                p2.setServiceType("Electrician");
                p2.setHourlyRate(200.0);
                p2.setExperienceYears(3);
                p2.setDescription("Licensed electrician for home repairs.");
                p2.setVerified(true);
                proRepo.save(p2);
                System.out.println("Seeded pro2@proconnect.com");
            }

            // 4. Demo Professional 3 (Carpenter - Gmail)
            if (userRepo.findByEmail("pro3@gmail.com").isEmpty()) {
                User proUser3 = new User();
                proUser3.setName("Demo Carpenter");
                proUser3.setEmail("pro3@gmail.com");
                proUser3.setPassword("password");
                proUser3.setPhone("9876543212");
                proUser3.setCity("Bangalore");
                proUser3.setRole("PROFESSIONAL");
                userRepo.save(proUser3);
                
                Professional p3 = new Professional();
                p3.setUserId(proUser3.getId());
                p3.setName(proUser3.getName());
                p3.setEmail(proUser3.getEmail());
                p3.setPhone(proUser3.getPhone());
                p3.setCity(proUser3.getCity());
                p3.setServiceType("Carpenter");
                p3.setHourlyRate(180.0);
                p3.setExperienceYears(7);
                p3.setDescription("Skilled carpenter for furniture and repairs.");
                p3.setVerified(true);
                proRepo.save(p3);
                System.out.println("Seeded pro3@gmail.com");
            }

            System.out.println("Seeding database with 50+ South Indian professionals...");

            String[] services = {"Plumber", "Electrician", "Carpenter", "Mechanic", "Tutor", "Cleaner", "Painter", "Gardener", "Chef", "Photographer"};
            String[] cities = {"Chennai", "Bangalore", "Hyderabad", "Kochi", "Mysore", "Coimbatore", "Trivandrum", "Madurai", "Visakhapatnam", "Vijayawada"};
            String[] names = {"Ravi", "Suresh", "Ramesh", "Priya", "Lakshmi", "Anita", "Vijay", "Karthik", "Arun", "Meena", "Divya", "Sanjay", "Vikram", "Deepa", "Swati"};
            String[] lastNames = {"Kumar", "Reddy", "Nair", "Iyer", "Rao", "Menon", "Pillai", "Chettiar", "Gowda", "Balaji", "Krishnan", "Subramaniam", "Venkatesh"};

            Random rand = new Random();

            // Create 2 professionals for EACH City + Service combination to ensure even distribution
            // 10 Cities * 10 Services * 2 Pros = 200 Professionals
            for (String city : cities) {
                for (String service : services) {
                    for (int k = 0; k < 2; k++) { // 2 pros per category
                        Professional p = new Professional();
                        String firstName = names[rand.nextInt(names.length)];
                        String lastName = lastNames[rand.nextInt(lastNames.length)];

                        p.setName(firstName + " " + lastName);
                        // Make email unique
                        p.setEmail(firstName.toLowerCase() + "." + lastName.toLowerCase() + "." + city.substring(0,3).toLowerCase() + service.substring(0,3).toLowerCase() + k + "@gmail.com");
                        p.setPhone("98" + String.format("%08d", rand.nextInt(100000000)));
                        p.setServiceType(service);
                        p.setCity(city);
                        
                        // Set basic lat/lng based on city with small random offset for neighborhood effect
                        double lat = 0.0, lng = 0.0;
                        switch (city) {
                            case "Chennai" -> { lat = 13.0827; lng = 80.2707; }
                            case "Bangalore" -> { lat = 12.9716; lng = 77.5946; }
                            case "Hyderabad" -> { lat = 17.3850; lng = 78.4867; }
                            case "Kochi" -> { lat = 9.9312; lng = 76.2673; }
                            case "Mysore" -> { lat = 12.2958; lng = 76.6394; }
                            case "Coimbatore" -> { lat = 11.0168; lng = 76.9558; }
                            case "Trivandrum" -> { lat = 8.5241; lng = 76.9366; }
                            case "Madurai" -> { lat = 9.9252; lng = 78.1198; }
                            case "Visakhapatnam" -> { lat = 17.6868; lng = 83.2185; }
                            case "Vijayawada" -> { lat = 16.5062; lng = 80.6480; }
                            default -> { lat = 20.5937; lng = 78.9629; } // India center
                        }
                        
                        // Add random offset ~2-3km
                        p.setLatitude(lat + (rand.nextDouble() * 0.04) - 0.02);
                        p.setLongitude(lng + (rand.nextDouble() * 0.04) - 0.02);
                        
                        // New Profile Data
                        p.setRating(3.5 + (rand.nextDouble() * 1.5)); // 3.5 to 5.0
                        p.setExperienceYears(rand.nextInt(15) + 1);
                        p.setReviewsCount(rand.nextInt(100) + 5);
                        p.setDescription("Experienced " + service + " with over " + p.getExperienceYears() + " years of fieldwork. Specializing in residential and commercial projects in " + city + ".");

                        // Set hourly rate (varies by service type)
                        double baseRate = 50.0;
                        if (service.equals("Plumber") || service.equals("Electrician")) {
                            baseRate = 80.0;
                        } else if (service.equals("Tutor") || service.equals("Photographer")) {
                            baseRate = 100.0;
                        } else if (service.equals("Chef")) {
                            baseRate = 120.0;
                        }
                        p.setHourlyRate(baseRate + (rand.nextDouble() * 20)); // Add some variation

                        // Add sample photos
                        p.setPhotos(List.of(
                            "https://placehold.co/600x400?text=Work+Sample+1",
                            "https://placehold.co/600x400?text=Work+Sample+2",
                            "https://placehold.co/600x400?text=Work+Sample+3"
                        ));

                        proRepo.save(p);
                    }
                }
            }

            System.out.println("Database seeded successfully!");
        };
    }
}
