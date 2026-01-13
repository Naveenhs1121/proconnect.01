package com.proconnect.proconnect;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ProfessionalRepository professionalRepository;

    @Autowired
    private BookingRepository bookingRepository;

    public Review addReview(Review review) {
        // 1. Verify booking exists and belongs to pro? (Optional validation layer)
        // For simplicity, we assume bookingId is valid and correct.
        
        // Save the review
        Review saved = reviewRepository.save(review);

        // 2. Update Professional's stats
        updateProfessionalRating(review.getProfessionalId());

        return saved;
    }

    public List<Review> getReviewsForProfessional(Long professionalId) {
        return reviewRepository.findByProfessionalId(professionalId);
    }

    private void updateProfessionalRating(Long professionalId) {
        Professional pro = professionalRepository.findById(professionalId).orElse(null);
        if (pro == null) return;

        List<Review> reviews = reviewRepository.findByProfessionalId(professionalId);
        int count = reviews.size();
        if (count == 0) {
            pro.setRating(0.0);
            pro.setReviewsCount(0);
        } else {
            double sum = 0;
            for (Review r : reviews) {
                sum += r.getRating();
            }
            double avg = sum / count;
            // Round to 1 decimal place
            avg = Math.round(avg * 10.0) / 10.0;
            
            pro.setRating(avg);
            pro.setReviewsCount(count);
        }
        professionalRepository.save(pro);
    }
}
