package com.intelliedu.controller;

import com.intelliedu.common.ApiResult;
import com.intelliedu.common.PageResult;
import com.intelliedu.entity.Enrollment;
import com.intelliedu.service.EnrollmentService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 选课接口：查询、选课、退课，对应 enrollment.html。
 */
@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @GetMapping
    public ApiResult<PageResult<Enrollment>> list(@RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "10") int size,
                                                   @RequestParam(required = false) String keyword,
                                                   @RequestParam(required = false) Long studentId,
                                                   @RequestParam(required = false) Long courseId) {
        return ApiResult.ok(enrollmentService.findPage(page, size, keyword, studentId, courseId));
    }

    @PostMapping
    public ApiResult<Enrollment> create(@RequestBody Map<String, Object> body) {
        Long studentId = toLong(body.get("studentId"));
        Long courseId = toLong(body.get("courseId"));
        return ApiResult.ok("选课成功", enrollmentService.create(studentId, courseId));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        enrollmentService.delete(id);
        return ApiResult.ok("退课成功", null);
    }

    private Long toLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof String text && !text.isBlank()) {
            try {
                return Long.valueOf(text.trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}
