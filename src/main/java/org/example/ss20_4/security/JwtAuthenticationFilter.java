package org.example.ss20_4.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.ss20_4.entity.Student;
import org.example.ss20_4.repository.StudentRepository;
import org.example.ss20_4.repository.StudentTokenRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final StudentRepository studentRepository;
    private final StudentTokenRepository studentTokenRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7);
        try {
            DecodedJWT decodedJWT = jwtService.verify(token);
            if (jwtService.isAccessToken(decodedJWT) && SecurityContextHolder.getContext().getAuthentication() == null) {
                Long studentId = jwtService.getStudentId(decodedJWT);
                Long tokenId = jwtService.getTokenId(decodedJWT);
                studentTokenRepository.findByIdAndStudentIdAndRevokedFalseAndExpiredFalse(tokenId, studentId)
                        .flatMap(studentToken -> studentRepository.findById(studentId))
                        .filter(Student::isEnabled)
                        .ifPresent(student -> {
                            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(student, null, student.getAuthorities());
                            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                            SecurityContextHolder.getContext().setAuthentication(authentication);
                        });
            }
        } catch (JWTVerificationException | IllegalArgumentException exception) {
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
