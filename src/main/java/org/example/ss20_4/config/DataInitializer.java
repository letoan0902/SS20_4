package org.example.ss20_4.config;

import lombok.RequiredArgsConstructor;
import org.example.ss20_4.entity.Course;
import org.example.ss20_4.entity.Enrollment;
import org.example.ss20_4.entity.Student;
import org.example.ss20_4.repository.CourseRepository;
import org.example.ss20_4.repository.EnrollmentRepository;
import org.example.ss20_4.repository.StudentRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (studentRepository.count() > 0) {
            return;
        }

        Student student = new Student();
        student.setEmail("student@example.com");
        student.setPassword(passwordEncoder.encode("123456"));
        student.setFullName("Nguyen Van A");
        student.setActive(true);
        studentRepository.save(student);

        Course javaCourse = new Course();
        javaCourse.setTitle("Java Core");
        javaCourse.setTotalLessons(10);
        courseRepository.save(javaCourse);

        Course securityCourse = new Course();
        securityCourse.setTitle("Spring Security JWT");
        securityCourse.setTotalLessons(12);
        courseRepository.save(securityCourse);

        Enrollment completedEnrollment = new Enrollment();
        completedEnrollment.setStudent(student);
        completedEnrollment.setCourse(javaCourse);
        completedEnrollment.setLessonsCompleted(10);
        completedEnrollment.setEnrolledDate(LocalDate.now().minusDays(20));
        enrollmentRepository.save(completedEnrollment);

        Enrollment learningEnrollment = new Enrollment();
        learningEnrollment.setStudent(student);
        learningEnrollment.setCourse(securityCourse);
        learningEnrollment.setLessonsCompleted(6);
        learningEnrollment.setEnrolledDate(LocalDate.now().minusDays(7));
        enrollmentRepository.save(learningEnrollment);
    }
}
