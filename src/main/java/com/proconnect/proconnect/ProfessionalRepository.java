package com.proconnect.proconnect;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProfessionalRepository extends JpaRepository<Professional, Long> {

    // find by city and service type
    // find by city and service type (case-insensitive partial match)
    List<Professional> findByServiceTypeContainingIgnoreCaseAndCityContainingIgnoreCase(String serviceType, String city);

    // find by email
    java.util.Optional<Professional> findByEmail(String email);

    // find by userId
    java.util.Optional<Professional> findByUserId(Long userId);

    @org.springframework.data.jpa.repository.Query("SELECT DISTINCT p.city FROM Professional p")
    List<String> findDistinctCities();

    @org.springframework.data.jpa.repository.Query("SELECT DISTINCT p.serviceType FROM Professional p")
    List<String> findDistinctServiceTypes();

    List<Professional> findTop6ByOrderByRatingDesc();

    @org.springframework.data.jpa.repository.Query("SELECT p FROM Professional p WHERE " +
           "(:serviceType IS NULL OR LOWER(p.serviceType) LIKE LOWER(CONCAT('%', :serviceType, '%'))) AND " +
           "(:city IS NULL OR LOWER(p.city) LIKE LOWER(CONCAT('%', :city, '%'))) AND " +
           "(:minRating IS NULL OR p.rating >= :minRating) AND " +
           "(:maxPrice IS NULL OR p.hourlyRate <= :maxPrice)")
    List<Professional> searchPros(
        @org.springframework.data.repository.query.Param("serviceType") String serviceType,
        @org.springframework.data.repository.query.Param("city") String city,
        @org.springframework.data.repository.query.Param("minRating") Double minRating,
        @org.springframework.data.repository.query.Param("maxPrice") Double maxPrice
    );
}
