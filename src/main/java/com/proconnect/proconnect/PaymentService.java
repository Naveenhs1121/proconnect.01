package com.proconnect.proconnect;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private NotificationService notificationService;

    public Payment processPayment(Long bookingId, Double amount) {
        // Mock payment processing logic with realistic delay
        try {
            Thread.sleep(2000); // Simulate gateway latency
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Simulate random decline (10% chance)
        if (Math.random() < 0.1) {
            throw new RuntimeException("Card Declined by Bank");
        }

        Payment payment = new Payment();
        payment.setBookingId(bookingId);
        payment.setAmount(amount);
        payment.setStatus("SUCCESS");
        payment.setTransactionId(UUID.randomUUID().toString());
        payment.setTimestamp(LocalDateTime.now());
        
        paymentRepository.save(payment);

        // Update booking status
        Booking booking = bookingRepository.findById(bookingId).orElseThrow();
        booking.setPaymentStatus("PAID");
        // We might want to auto-confirm if paid, or keep pending professional approval?
        // Let's keep status as is (PENDING or CONFIRMED depending on flow)
        // Usually, payment confirms the booking slot.
        booking.setStatus("CONFIRMED");
        bookingRepository.save(booking);

        // NOTIFY PROFESSIONAL
        notificationService.send(booking.getProfessionalId(), 
            "Payment Received: ₹" + amount + " for Booking #" + bookingId, 
            "SUCCESS");

        return payment;
    }
}
