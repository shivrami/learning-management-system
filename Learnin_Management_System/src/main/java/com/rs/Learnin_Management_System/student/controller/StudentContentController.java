package com.rs.Learnin_Management_System.student.controller;

import com.rs.Learnin_Management_System.exceptions.ResourceNotFoundException;
import com.rs.Learnin_Management_System.student.dto.*;
import com.rs.Learnin_Management_System.student.service.StudentContentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@RestController
@RequestMapping("/api/student/content")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Student Content", description = "Student content management endpoints")
public class StudentContentController {

    private final StudentContentService studentContentService;

    @GetMapping("/enrolled-courses/{studentId}")
    @Operation(summary = "Get enrolled courses", description = "Get all courses enrolled by a student")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved enrolled courses"),
        @ApiResponse(responseCode = "400", description = "Bad request")
    })
    public ResponseEntity<List<EnrolledCourseDto>> getEnrolledCourses(
            @Parameter(description = "Student ID") @PathVariable Long studentId) {
        try {
            List<EnrolledCourseDto> enrolledCourses = studentContentService.getEnrolledCourses(studentId);
            return ResponseEntity.ok(enrolledCourses);
        } catch (Exception e) {
            log.error("Error retrieving enrolled courses for student {}: {}", studentId, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/course/{studentId}/{courseId}")
    @Operation(summary = "Get course details", description = "Get detailed information about a specific course for a student")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved course details"),
        @ApiResponse(responseCode = "404", description = "Course not found"),
        @ApiResponse(responseCode = "400", description = "Bad request")
    })
    public ResponseEntity<StudentCourseDetailDto> getCourseDetails(
            @Parameter(description = "Student ID") @PathVariable Long studentId, 
            @Parameter(description = "Course ID") @PathVariable Long courseId) {
        try {
            StudentCourseDetailDto courseDetails = studentContentService.getCourseDetails(studentId, courseId);
            return ResponseEntity.ok(courseDetails);
        } catch (ResourceNotFoundException e) {
            log.warn("Course not found: studentId={}, courseId={}", studentId, courseId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (Exception e) {
            log.error("Unexpected error retrieving course details: studentId={}, courseId={}", studentId, courseId, e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/check-enrollment/{studentId}/{courseId}")
    @Operation(summary = "Check enrollment status", description = "Check if a student is enrolled in a specific course")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully checked enrollment status"),
        @ApiResponse(responseCode = "400", description = "Bad request")
    })
    public ResponseEntity<Boolean> checkEnrollment(
            @Parameter(description = "Student ID") @PathVariable Long studentId, 
            @Parameter(description = "Course ID") @PathVariable Long courseId) {
        try {
            boolean isEnrolled = studentContentService.isStudentEnrolled(studentId, courseId);
            return ResponseEntity.ok(isEnrolled);
        } catch (Exception e) {
            log.error("Error checking enrollment: studentId={}, courseId={}", studentId, courseId, e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/module/{studentId}/{courseId}/{moduleId}")
    @Operation(summary = "Get module content", description = "Get content of a specific module for enrolled students")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved module content"),
        @ApiResponse(responseCode = "403", description = "Access forbidden - student not enrolled"),
        @ApiResponse(responseCode = "400", description = "Bad request")
    })
    public ResponseEntity<CourseModuleDTO> getModuleContent(
            @Parameter(description = "Student ID") @PathVariable Long studentId,
            @Parameter(description = "Course ID") @PathVariable Long courseId,
            @Parameter(description = "Module ID") @PathVariable Long moduleId) {
        try {
            CourseModuleDTO moduleContent = studentContentService.getModuleContent(studentId, courseId, moduleId);
            return ResponseEntity.ok(moduleContent);
        } catch (RuntimeException e) {
            log.warn("Access forbidden for module content: studentId={}, courseId={}, moduleId={}", 
                    studentId, courseId, moduleId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception e) {
            log.error("Error retrieving module content: studentId={}, courseId={}, moduleId={}", 
                    studentId, courseId, moduleId, e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/content/{studentId}/{courseId}/{contentId}")
    @Operation(summary = "Get content details", description = "Get detailed information about specific content for enrolled students")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved content details"),
        @ApiResponse(responseCode = "403", description = "Access forbidden - student not enrolled"),
        @ApiResponse(responseCode = "400", description = "Bad request")
    })
    public ResponseEntity<CourseContentDTO> getContentDetails(
            @Parameter(description = "Student ID") @PathVariable Long studentId,
            @Parameter(description = "Course ID") @PathVariable Long courseId,
            @Parameter(description = "Content ID") @PathVariable Long contentId) {
        try {
            CourseContentDTO contentDetails = studentContentService.getContentDetails(studentId, courseId, contentId);
            return ResponseEntity.ok(contentDetails);
        } catch (RuntimeException e) {
            log.warn("Access forbidden for content details: studentId={}, courseId={}, contentId={}", 
                    studentId, courseId, contentId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception e) {
            log.error("Error retrieving content details: studentId={}, courseId={}, contentId={}", 
                    studentId, courseId, contentId, e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/mark-completed/{studentId}/{courseId}/{contentId}")
    @Operation(summary = "Mark content as completed", description = "Mark specific content as completed by the student")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Content marked as completed successfully"),
        @ApiResponse(responseCode = "403", description = "Access forbidden - student not enrolled"),
        @ApiResponse(responseCode = "400", description = "Error marking content as completed")
    })
    public ResponseEntity<String> markContentAsCompleted(
            @Parameter(description = "Student ID") @PathVariable Long studentId,
            @Parameter(description = "Course ID") @PathVariable Long courseId,
            @Parameter(description = "Content ID") @PathVariable Long contentId) {
        try {
            studentContentService.markContentAsCompleted(studentId, courseId, contentId);
            return ResponseEntity.ok("Content marked as completed successfully");
        } catch (RuntimeException e) {
            log.warn("Access forbidden for marking content completed: studentId={}, courseId={}, contentId={}", 
                    studentId, courseId, contentId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception e) {
            log.error("Error marking content as completed: studentId={}, courseId={}, contentId={}", 
                    studentId, courseId, contentId, e);
            return ResponseEntity.badRequest().body("Error marking content as completed");
        }
    }

    @GetMapping("/progress/{studentId}/{courseId}")
    @Operation(summary = "Get course progress", description = "Get completion progress for a specific course")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved course progress"),
        @ApiResponse(responseCode = "403", description = "Access forbidden - student not enrolled"),
        @ApiResponse(responseCode = "400", description = "Bad request")
    })
    public ResponseEntity<Double> getCourseProgress(
            @Parameter(description = "Student ID") @PathVariable Long studentId,
            @Parameter(description = "Course ID") @PathVariable Long courseId) {
        try {
            Double progress = studentContentService.getCourseProgress(studentId, courseId);
            return ResponseEntity.ok(progress);
        } catch (RuntimeException e) {
            log.warn("Access forbidden for course progress: studentId={}, courseId={}", studentId, courseId);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception e) {
            log.error("Error retrieving course progress: studentId={}, courseId={}", studentId, courseId, e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/stream/{contentId}")
    @Operation(summary = "Stream video content", description = "Stream video content only for enrolled students")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully streaming video content"),
        @ApiResponse(responseCode = "403", description = "Access forbidden - student not enrolled or content not accessible"),
        @ApiResponse(responseCode = "404", description = "Content not found"),
        @ApiResponse(responseCode = "416", description = "Range not satisfiable"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<StreamingResponseBody> streamVideo(
            @Parameter(description = "Content ID") @PathVariable Long contentId,
            @Parameter(description = "Student ID") @RequestParam Long studentId,
            @RequestHeader(value = "Range", required = false) String rangeHeader,
            HttpServletRequest request) {
        
        try {
            // Verify student access to content
            if (!studentContentService.hasAccessToContent(studentId, contentId)) {
                log.warn("Access forbidden for streaming content: studentId={}, contentId={}", studentId, contentId);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            // Get content resource
            Resource videoResource = studentContentService.getContentResource(contentId);
            if (!videoResource.exists()) {
                log.warn("Video content not found: contentId={}", contentId);
                return ResponseEntity.notFound().build();
            }

            long contentLength = videoResource.contentLength();
            String contentType = determineContentType(videoResource.getFilename());

            // Handle range requests for video streaming
            if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
                return handleRangeRequest(videoResource, rangeHeader, contentLength, contentType);
            }

            // Full content streaming
            StreamingResponseBody stream = outputStream -> {
                try (InputStream inputStream = videoResource.getInputStream()) {
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                        outputStream.flush();
                    }
                }
            };

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .contentLength(contentLength)
                    .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                    .body(stream);

        } catch (IOException e) {
            log.error("Error streaming video content: contentId={}", contentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (Exception e) {
            log.error("Unexpected error streaming content: contentId={}", contentId, e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/file/{contentId}")
    @Operation(summary = "Download content file", description = "Download content file only for enrolled students")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully downloaded file"),
        @ApiResponse(responseCode = "403", description = "Access forbidden - student not enrolled or content not accessible"),
        @ApiResponse(responseCode = "404", description = "File not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Resource> downloadFile(
            @Parameter(description = "Content ID") @PathVariable Long contentId,
            @Parameter(description = "Student ID") @RequestParam Long studentId) {
        
        try {
            // Verify student access to content
            if (!studentContentService.hasAccessToContent(studentId, contentId)) {
                log.warn("Access forbidden for downloading file: studentId={}, contentId={}", studentId, contentId);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            // Get content resource and metadata
            Resource fileResource = studentContentService.getContentResource(contentId);
            CourseContentDTO contentDetails = studentContentService.getContentById(contentId);
            
            if (!fileResource.exists()) {
                log.warn("File not found: contentId={}", contentId);
                return ResponseEntity.notFound().build();
            }

            String contentType = determineContentType(fileResource.getFilename());
            String filename = contentDetails.getTitle() + getFileExtension(fileResource.getFilename());

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .body(fileResource);

        } catch (io.jsonwebtoken.io.IOException e) {
            log.error("Error downloading file: contentId={}", contentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (Exception e) {
            log.error("Unexpected error downloading file: contentId={}", contentId, e);
            return ResponseEntity.badRequest().build();
        }
    }

    private ResponseEntity<StreamingResponseBody> handleRangeRequest(
            Resource resource, String rangeHeader, long contentLength, String contentType) throws IOException {
        
        String[] ranges = rangeHeader.substring(6).split("-");
        long start = Long.parseLong(ranges[0]);
        long end = ranges.length > 1 && !ranges[1].isEmpty() ? 
                   Long.parseLong(ranges[1]) : contentLength - 1;

        if (start >= contentLength || end >= contentLength || start > end) {
            return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE)
                    .header(HttpHeaders.CONTENT_RANGE, "bytes */" + contentLength)
                    .build();
        }

        long rangeLength = end - start + 1;

        StreamingResponseBody stream = outputStream -> {
            try (InputStream inputStream = resource.getInputStream()) {
                inputStream.skip(start);
                byte[] buffer = new byte[8192];
                long bytesToRead = rangeLength;
                
                while (bytesToRead > 0) {
                    int bytesRead = inputStream.read(buffer, 0, 
                            (int) Math.min(buffer.length, bytesToRead));
                    if (bytesRead == -1) break;
                    
                    outputStream.write(buffer, 0, bytesRead);
                    outputStream.flush();
                    bytesToRead -= bytesRead;
                }
            }
        };

        return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                .contentType(MediaType.parseMediaType(contentType))
                .contentLength(rangeLength)
                .header(HttpHeaders.CONTENT_RANGE, String.format("bytes %d-%d/%d", start, end, contentLength))
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .body(stream);
    }

    private String determineContentType(String filename) {
        if (filename == null) return MediaType.APPLICATION_OCTET_STREAM_VALUE;
        
        String extension = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
        switch (extension) {
            case "mp4": return "video/mp4";
            case "webm": return "video/webm";
            case "avi": return "video/avi";
            case "mov": return "video/quicktime";
            case "pdf": return MediaType.APPLICATION_PDF_VALUE;
            case "doc": return "application/msword";
            case "docx": return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "ppt": return "application/vnd.ms-powerpoint";
            case "pptx": return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
            case "txt": return MediaType.TEXT_PLAIN_VALUE;
            case "jpg": case "jpeg": return MediaType.IMAGE_JPEG_VALUE;
            case "png": return MediaType.IMAGE_PNG_VALUE;
            case "gif": return MediaType.IMAGE_GIF_VALUE;
            default: return MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return filename.substring(filename.lastIndexOf('.'));
    }
}