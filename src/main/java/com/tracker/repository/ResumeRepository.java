package com.tracker.repository;

import com.tracker.model.Resume;
import com.tracker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {
    Optional<Resume> findTopByOrderByUploadDateDesc();
    Optional<Resume> findTopByUserOrderByUploadDateDesc(User user);

    List<Resume> findAllByOrderByUploadDateDesc();
    List<Resume> findAllByUserOrderByUploadDateDesc(User user);

    Optional<Resume> findByIdAndUser(Long id, User user);
    Optional<Resume> findByOriginalFileNameAndUser(String originalFileName, User user);

    boolean existsByOriginalFileName(String originalFileName);
    boolean existsByOriginalFileNameAndUser(String originalFileName, User user);

    List<Resume> findByUserIsNull();

    long countByUserAndIsDemoTrue(User user);

    @Modifying
    @Query("DELETE FROM Resume r WHERE r.user = :user AND r.isDemo = true")
    void deleteByUserAndIsDemoTrue(@Param("user") User user);
}
