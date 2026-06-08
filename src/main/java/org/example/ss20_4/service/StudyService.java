package org.example.ss20_4.service;

import lombok.RequiredArgsConstructor;
import org.example.ss20_4.client.CertificateClient;
import org.example.ss20_4.dto.CertificateIssueRequest;
import org.example.ss20_4.dto.CertificateIssueResponse;
import org.example.ss20_4.dto.ClaimCertificateResponse;
import org.example.ss20_4.dto.ProgressResponse;
import org.example.ss20_4.entity.Course;
import org.example.ss20_4.entity.Enrollment;
import org.example.ss20_4.entity.Student;
import org.example.ss20_4.exception.CourseNotCompletedException;
import org.example.ss20_4.exception.ResourceNotFoundException;
import org.example.ss20_4.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StudyService {

    private final EnrollmentRepository enrollmentRepository;
    private final CertificateClient certificateClient;

    @Transactional(readOnly = true)
    public ProgressResponse getMyProgress(Student student) {
        List<Enrollment> enrollments = enrollmentRepository.findAllByStudentId(student.getId());
        List<String> completedCourses = enrollments.stream()
                .filter(this::isCompleted)
                .map(Enrollment::getCourse)
                .map(Course::getTitle)
                .toList();
        int totalLessonsCompleted = enrollments.stream()
                .mapToInt(Enrollment::getLessonsCompleted)
                .sum();
        return new ProgressResponse(totalLessonsCompleted, completedCourses);
    }

    @Transactional(readOnly = true)
    public ClaimCertificateResponse claimCertificate(Student student, Long courseId) {
        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(student.getId(), courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đăng ký khóa học"));
        if (!isCompleted(enrollment)) {
            throw new CourseNotCompletedException("Sinh viên chưa hoàn thành 100% khóa học");
        }
        Course course = enrollment.getCourse();
        CertificateIssueResponse response = certificateClient.issueCertificate(new CertificateIssueRequest(student.getFullName(), course.getTitle()));
        String certificateUrl = Optional.ofNullable(response.certificateUrl())
                .filter(url -> !url.isBlank())
                .orElseGet(() -> "https://certificates.example.com/" + String.valueOf(response.id()));
        return new ClaimCertificateResponse("Nhận chứng chỉ thành công", certificateUrl);
    }

    private boolean isCompleted(Enrollment enrollment) {
        Course course = enrollment.getCourse();
        return course.getTotalLessons() > 0 && enrollment.getLessonsCompleted() >= course.getTotalLessons();
    }
}
