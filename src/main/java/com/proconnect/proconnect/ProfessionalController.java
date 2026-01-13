package com.proconnect.proconnect;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/professionals")
public class ProfessionalController {

    @Autowired
    private ProfessionalRepository repo;

    @Autowired
    private UserRepository userRepo;

    // add new professional
    @PostMapping("/register")
    public Professional register(@RequestBody Professional professional) {
        return repo.save(professional);
    }

    // search professionals by city + service
    @GetMapping("/search")
    public List<Professional> search(
            @RequestParam(required = false) String serviceType,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) Double maxPrice
    ) {
        // Handle empty strings as nulls for the query
        if (serviceType != null && serviceType.isBlank()) serviceType = null;
        if (city != null && city.isBlank()) city = null;
        
        return repo.searchPros(serviceType, city, minRating, maxPrice);
    }

    @GetMapping("/cities")
    public List<String> getCities() {
        return repo.findDistinctCities();
    }

    @GetMapping("/services")
    public List<String> getServices() {
        return repo.findDistinctServiceTypes();
    }

    @GetMapping("/{id}")
    public org.springframework.http.ResponseEntity<Professional> getById(@PathVariable Long id) {
        return repo.findById(id).map(org.springframework.http.ResponseEntity::ok).orElse(org.springframework.http.ResponseEntity.notFound().build());
    }

    @GetMapping("/by-user/{userId}")
    public org.springframework.http.ResponseEntity<Professional> getByUserId(@PathVariable Long userId) {
        System.out.println("Fetching Professional profile for User ID: " + userId);

        // 1. Try direct lookup
        java.util.Optional<Professional> proOpt = repo.findByUserId(userId);
        if (proOpt.isPresent()) {
            System.out.println("Found existing profile by userId.");
            return org.springframework.http.ResponseEntity.ok(proOpt.get());
        }

        // 2. Lookup User
        java.util.Optional<User> userOpt = userRepo.findById(userId);
        if (userOpt.isEmpty()) {
            System.out.println("User not found: " + userId);
            return org.springframework.http.ResponseEntity.notFound().build();
        }

        User user = userOpt.get();
        System.out.println("User found: " + user.getName() + ", Role: " + user.getRole());

        // 3. Try email match (Self-healing)
        java.util.Optional<Professional> emailMatch = repo.findByEmail(user.getEmail());
        if (emailMatch.isPresent()) {
            System.out.println("Found orphan profile by email. Linking...");
            Professional p = emailMatch.get();
            p.setUserId(userId);
            return org.springframework.http.ResponseEntity.ok(repo.save(p));
        }

        // 4. Auto-Create (Self-Healing & Role Upgrade)
        // If we reached here, the User exists but no Professional profile exists.
        // We assume valid intent since they are accessing this endpoint.
             System.out.println("Creating NEW Professional profile (Auto-Healing)...");
             try {
                 // Ensure User has correct role
                 if (!"PROFESSIONAL".equalsIgnoreCase(user.getRole())) {
                     System.out.println("Upgrading User role to PROFESSIONAL");
                     user.setRole("PROFESSIONAL");
                     userRepo.save(user);
                 }

                 Professional newPro = new Professional();
                 newPro.setUserId(userId);
                 newPro.setEmail(user.getEmail());
                 newPro.setName(user.getName());
                 newPro.setPhone(user.getPhone());
                 newPro.setCity(user.getCity());
                 newPro.setServiceType(user.getServiceType() != null ? user.getServiceType() : "Unspecified");
                 newPro.setVerified(false);
                 
                 Professional saved = repo.save(newPro);
                 System.out.println("New profile created successfully: " + saved.getId());
                 return org.springframework.http.ResponseEntity.ok(saved);
             } catch (Exception e) {
                 e.printStackTrace();
                 System.out.println("FAILED to create profile: " + e.getMessage());
                 // Return the actual error message in header or body if possible, or just 500
                 return org.springframework.http.ResponseEntity.status(500).header("X-Error-Message", e.getMessage()).build();
             }


    }

    @GetMapping("/top-rated")
    public List<Professional> getTopRated() {
        return repo.findTop6ByOrderByRatingDesc();
    }

    // Update profile description
    @PutMapping("/{id}")
    public Professional updateProfile(@PathVariable Long id, @RequestBody Professional updated) {
        return repo.findById(id).map(p -> {
            if (updated.getName() != null) p.setName(updated.getName());
            if (updated.getPhone() != null) p.setPhone(updated.getPhone());
            if (updated.getCity() != null) p.setCity(updated.getCity());
            if (updated.getHourlyRate() != null) p.setHourlyRate(updated.getHourlyRate());
            if (updated.getExperienceYears() > 0) p.setExperienceYears(updated.getExperienceYears());
            if (updated.getDescription() != null) p.setDescription(updated.getDescription());
            return repo.save(p);
        }).orElseThrow(() -> new RuntimeException("Professional not found"));
    }

    // Add photo
    @PostMapping("/{id}/photos")
    public Professional addPhoto(@PathVariable Long id, @RequestBody String photoUrl) {
         // Remove quotes if present (raw string body often comes with quotes)
        String cleanUrl = photoUrl.replace("\"", "");
        return repo.findById(id).map(p -> {
            p.getPhotos().add(cleanUrl);
            return repo.save(p);
        }).orElseThrow(() -> new RuntimeException("Professional not found"));
    }

    // Remove photo
    @DeleteMapping("/{id}/photos")
    public Professional removePhoto(@PathVariable Long id, @RequestParam String photoUrl) {
        return repo.findById(id).map(p -> {
            p.getPhotos().remove(photoUrl);
            return repo.save(p);
        }).orElseThrow(() -> new RuntimeException("Professional not found"));
    }
}
