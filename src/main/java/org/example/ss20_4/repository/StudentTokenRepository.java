package org.example.ss20_4.repository;

import org.example.ss20_4.entity.StudentToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentTokenRepository extends JpaRepository<StudentToken, Long> {
    Optional<StudentToken> findByTokenString(String tokenString);

    Optional<StudentToken> findByIdAndStudentIdAndRevokedFalseAndExpiredFalse(Long id, Long studentId);

    List<StudentToken> findAllByStudentIdAndRevokedFalseAndExpiredFalse(Long studentId);
}
