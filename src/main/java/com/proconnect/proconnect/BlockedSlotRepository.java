package com.proconnect.proconnect;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BlockedSlotRepository extends JpaRepository<BlockedSlot, Long> {
    List<BlockedSlot> findByProfessionalIdAndDate(Long professionalId, String date);
    void deleteByProfessionalIdAndDateAndTimeSlot(Long professionalId, String date, String timeSlot);
    boolean existsByProfessionalIdAndDateAndTimeSlot(Long professionalId, String date, String timeSlot);
}
