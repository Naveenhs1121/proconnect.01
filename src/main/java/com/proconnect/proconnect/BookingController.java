package com.proconnect.proconnect;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    @Autowired
    private BookingRepository repo;

    @Autowired
    private ProfessionalRepository professionalRepository;

    @Autowired
    private EscrowService escrowService;

    @Autowired
    private BlockedSlotRepository blockedSlotRepository;

    @Autowired
    private NotificationService notificationService;

    // 2) Get bookings by User
    @GetMapping("/user/{userId}")
    public List<Booking> getBookingsByUser(@PathVariable Long userId) {
        return repo.findByUserId(userId);
    }

    // 3) Get bookings by Professional
    @GetMapping("/professional/{professionalId}")
    public List<Booking> getBookingsByProfessional(@PathVariable Long professionalId) {
        System.out.println("Fetching bookings for Professional ID: " + professionalId);
        List<Booking> bookings = repo.findByProfessionalId(professionalId);
        System.out.println("Found " + bookings.size() + " bookings.");
        return bookings;
    }

    @org.springframework.transaction.annotation.Transactional

    // 1) Create a booking with conflict check
    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody Booking booking) {
        System.out.println("Creating booking: User=" + booking.getUserId() + ", Pro=" + booking.getProfessionalId() + ", Date=" + booking.getDate() + ", Time=" + booking.getTimeSlot());
        
        // ... (existing conflict checks)
        // default status if not set
        if (booking.getStatus() == null || booking.getStatus().isEmpty()) {
            booking.setStatus("PENDING");
        }

        // Set payment status to UNPAID by default
        if (booking.getPaymentStatus() == null || booking.getPaymentStatus().isEmpty()) {
            booking.setPaymentStatus("UNPAID");
        }

        // Calculate total amount based on professional's hourly rate
        Professional professional = professionalRepository.findById(booking.getProfessionalId())
                .orElseThrow(() -> new RuntimeException("Professional not found"));
        
        Double hourlyRate = professional.getHourlyRate() != null ? professional.getHourlyRate() : 50.0;
        booking.setTotalAmount(hourlyRate);

        // Check for conflicts in BOOKINGS
        List<Booking> existing = repo.findByProfessionalIdAndDateAndStatusNot(
                booking.getProfessionalId(), 
                booking.getDate(), 
                "CANCELLED"
        );
        
        for (Booking b : existing) {
            if (b.getTimeSlot().equals(booking.getTimeSlot())) {
                System.out.println("Conflict detected! Slot already booked.");
                return ResponseEntity.status(409).body("Time slot already booked by another client");
            }
        }

        // Check for conflicts in BLOCKED SLOTS
        if (blockedSlotRepository.existsByProfessionalIdAndDateAndTimeSlot(
                booking.getProfessionalId(), booking.getDate(), booking.getTimeSlot())) {
             System.out.println("Conflict detected! Slot blocked by professional.");
            return ResponseEntity.status(409).body("Time slot is unavailable (blocked by professional)");
        }
        
        Booking saved = repo.save(booking);
        System.out.println("Booking saved successfully with ID: " + saved.getId());

        // NOTIFY PROFESSIONAL
        notificationService.send(saved.getProfessionalId(), 
            "New Booking Request! Date: " + saved.getDate() + ", Time: " + saved.getTimeSlot(), 
            "INFO");

        return ResponseEntity.ok(saved);
    }

    // ... (existing methods 2, 3, 3.5)

    // 4) Update booking status (CONFIRMED, COMPLETED, CANCELLED)
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        System.out.println("Updating booking " + id + " to status: " + status);
        Optional<Booking> bookingOpt = repo.findById(id);

        if (bookingOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Booking not found");
        }

        Booking booking = bookingOpt.get();
        booking.setStatus(status);
        repo.save(booking);

        // If booking is completed, release escrow funds
        if ("COMPLETED".equals(status)) {
            escrowService.releaseFunds(id);
        }

        // NOTIFY USER
        String msg = "Your booking with Pro #" + booking.getProfessionalId() + " is now " + status;
        if ("CONFIRMED".equals(status)) msg += ". You can now make a payment.";
        notificationService.send(booking.getUserId(), msg, "INFO");

        return ResponseEntity.ok(booking);
    }

    // 5) Get Busy Slots (Bookings + Blocked)
    @GetMapping("/busy-slots")
    public List<?> getBusySlots(@RequestParam Long professionalId, @RequestParam String date) {
        System.out.println("Fetching busy slots for Pro ID: " + professionalId + " on " + date);
        // 1. Get confirmed/pending bookings
        List<Booking> bookings = repo.findByProfessionalIdAndDateAndStatusNot(professionalId, date, "CANCELLED");
        
        // 2. Get blocked slots
        List<BlockedSlot> blocked = blockedSlotRepository.findByProfessionalIdAndDate(professionalId, date);

        // 3. Merge into a simple DTO list
        // Using a Map for simplicity or a custom DTO class
        List<java.util.Map<String, String>> result = new java.util.ArrayList<>();

        for (Booking b : bookings) {
            result.add(java.util.Map.of(
                "timeSlot", b.getTimeSlot(),
                "type", "BOOKING",
                "status", b.getStatus()
            ));
        }

        for (BlockedSlot bs : blocked) {
            result.add(java.util.Map.of(
                "timeSlot", bs.getTimeSlot(),
                "type", "BLOCKED",
                "status", "BLOCKED"
            ));
        }

        return result;
    }

    // 6) Block a slot
    @PostMapping("/block-slot")
    public ResponseEntity<?> blockSlot(@RequestBody BlockedSlot slot) {
        // Check if already booked
        List<Booking> bookings = repo.findByProfessionalIdAndDateAndStatusNot(
            slot.getProfessionalId(), slot.getDate(), "CANCELLED");
            
        for(Booking b : bookings) {
            if(b.getTimeSlot().equals(slot.getTimeSlot())) {
                return ResponseEntity.status(409).body("Cannot block: Slot already booked by a client.");
            }
        }

        if (blockedSlotRepository.existsByProfessionalIdAndDateAndTimeSlot(
            slot.getProfessionalId(), slot.getDate(), slot.getTimeSlot())) {
             return ResponseEntity.ok("Already blocked");
        }

        return ResponseEntity.ok(blockedSlotRepository.save(slot));
    }

    // 7) Unblock a slot
    @DeleteMapping("/block-slot")
    public ResponseEntity<?> unblockSlot(
            @RequestParam Long professionalId, 
            @RequestParam String date, 
            @RequestParam String timeSlot) {
        
        blockedSlotRepository.deleteByProfessionalIdAndDateAndTimeSlot(professionalId, date, timeSlot);
        return ResponseEntity.ok("Unblocked");
    }
}
