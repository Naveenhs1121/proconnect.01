package com.proconnect.proconnect;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
public class FavoriteController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private ProfessionalRepository proRepo;

    @PostMapping("/{userId}/favorites/{proId}")
    public ResponseEntity<?> addFavorite(@PathVariable Long userId, @PathVariable Long proId) {
        return userRepo.findById(userId).map(user -> {
            user.getFavoriteProIds().add(proId);
            userRepo.save(user);
            return ResponseEntity.ok("Added to favorites");
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{userId}/favorites/{proId}")
    public ResponseEntity<?> removeFavorite(@PathVariable Long userId, @PathVariable Long proId) {
        return userRepo.findById(userId).map(user -> {
            user.getFavoriteProIds().remove(proId);
            userRepo.save(user);
            return ResponseEntity.ok("Removed from favorites");
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{userId}/favorites")
    public ResponseEntity<List<Professional>> getFavorites(@PathVariable Long userId) {
        return userRepo.findById(userId).map(user -> {
            List<Professional> favorites = proRepo.findAllById(user.getFavoriteProIds());
            return ResponseEntity.ok(favorites);
        }).orElse(ResponseEntity.notFound().build());
    }
}
