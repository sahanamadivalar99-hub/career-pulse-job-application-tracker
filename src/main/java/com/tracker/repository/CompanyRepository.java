package com.tracker.repository;

import com.tracker.model.Company;
import com.tracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByNameIgnoreCase(String name);

    List<Company> findAllByNameIgnoreCase(String name);

    Optional<Company> findByNameIgnoreCaseAndUser(String name, User user);

    List<Company> findAllByNameIgnoreCaseAndUser(String name, User user);

    Optional<Company> findByIdAndUser(Long id, User user);

    List<Company> findAllByOrderByNameAsc();

    List<Company> findAllByUserOrderByNameAsc(User user);

    @Query("SELECT c FROM Company c WHERE (c.user = :user OR c.user IS NULL) ORDER BY c.name ASC")
    List<Company> findAllByUserOrUserIsNullOrderByNameAsc(@Param("user") User user);

    List<Company> findByUserIsNull();

    long countByUser(User user);

    @Query("SELECT c FROM Company c WHERE (c.user = :user OR c.user IS NULL) AND " +
           "(LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "(c.industry IS NOT NULL AND LOWER(c.industry) LIKE LOWER(CONCAT('%', :keyword, '%'))) OR " +
           "(c.location IS NOT NULL AND LOWER(c.location) LIKE LOWER(CONCAT('%', :keyword, '%')))) " +
           "ORDER BY c.name ASC")
    List<Company> searchCompaniesByUser(@Param("user") User user, @Param("keyword") String keyword);

    List<Company> findByNameContainingIgnoreCaseOrIndustryContainingIgnoreCase(String name, String industry);
}
