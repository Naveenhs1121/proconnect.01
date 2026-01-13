package com.proconnect.proconnect;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private ProfessionalRepository professionalRepo;

    @Autowired
    private BookingRepository bookingRepo;

    @Autowired
    private PaymentRepository paymentRepo;



    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        long totalUsers = userRepo.count();
        long totalPros = professionalRepo.count();
        long totalBookings = bookingRepo.count();
        double totalRevenue = paymentRepo.findAll().stream()
                .mapToDouble(Payment::getAmount)
                .sum();
        
        return Map.of(
            "totalUsers", totalUsers,
            "totalPros", totalPros,
            "totalBookings", totalBookings,
            "totalRevenue", totalRevenue
        );
    }

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    @GetMapping("/professionals")
    public List<Professional> getAllProfessionals() {
        return professionalRepo.findAll();
    }

    @PostMapping("/verify/{proId}")
    public ResponseEntity<?> verifyProfessional(@PathVariable Long proId) {
        return professionalRepo.findById(proId).map(pro -> {
            pro.setVerified(true);
            professionalRepo.save(pro);
            return ResponseEntity.ok("Professional verified");
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/user/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        if (userRepo.existsById(id)) {
            userRepo.deleteById(id);
            return ResponseEntity.ok("User deleted");
        }
        return ResponseEntity.notFound().build();
    }
}
