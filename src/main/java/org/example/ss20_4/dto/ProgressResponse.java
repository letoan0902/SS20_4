package org.example.ss20_4.dto;

import java.util.List;

public record ProgressResponse(
        int totalLessonsCompleted,
        List<String> completedCourses
) {
}
