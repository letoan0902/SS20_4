package org.example.ss20_4.service;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import lombok.RequiredArgsConstructor;
import org.example.ss20_4.dto.AuthResponse;
import org.example.ss20_4.dto.LoginRequest;
import org.example.ss20_4.dto.MessageResponse;
import org.example.ss20_4.dto.RefreshTokenRequest;
import org.example.ss20_4.entity.Student;
import org.example.ss20_4.entity.StudentToken;
import org.example.ss20_4.exception.InvalidTokenException;
import org.example.ss20_4.repository.StudentTokenRepository;
import org.example.ss20_4.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final StudentTokenRepository studentTokenRepository;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        Student student = (Student) authentication.getPrincipal();
        String refreshToken = jwtService.generateRefreshToken(student);
        StudentToken savedToken = studentTokenRepository.save(new StudentToken(null, refreshToken, false, false, student));
        String accessToken = jwtService.generateAccessToken(student, savedToken.getId());
        return new AuthResponse(accessToken, refreshToken, "Bearer", jwtService.getAccessTokenSeconds());
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        try {
            DecodedJWT decodedJWT = jwtService.verify(request.refreshToken());
            if (!jwtService.isRefreshToken(decodedJWT)) {
                throw new InvalidTokenException("Refresh token không hợp lệ");
            }
            StudentToken storedToken = studentTokenRepository.findByTokenString(request.refreshToken())
                    .orElseThrow(() -> new InvalidTokenException("Refresh token không tồn tại"));
            if (storedToken.isRevoked() || storedToken.isExpired() || !storedToken.getStudent().isEnabled()) {
                throw new InvalidTokenException("Refresh token đã bị thu hồi hoặc hết hạn");
            }
            String accessToken = jwtService.generateAccessToken(storedToken.getStudent(), storedToken.getId());
            return new AuthResponse(accessToken, storedToken.getTokenString(), "Bearer", jwtService.getAccessTokenSeconds());
        } catch (JWTVerificationException exception) {
            throw new InvalidTokenException("Refresh token không hợp lệ");
        }
    }

    @Transactional
    public MessageResponse logout(Student student) {
        List<StudentToken> activeTokens = studentTokenRepository.findAllByStudentIdAndRevokedFalseAndExpiredFalse(student.getId())
                .stream()
                .peek(token -> token.setRevoked(true))
                .toList();
        studentTokenRepository.saveAll(activeTokens);
        SecurityContextHolder.clearContext();
        return new MessageResponse("Đăng xuất thành công");
    }
}
