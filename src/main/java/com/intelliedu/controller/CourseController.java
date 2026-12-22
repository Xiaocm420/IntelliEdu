package com.intelliedu.controller;

import com.intelliedu.common.ApiResult;
import com.intelliedu.common.PageResult;
import com.intelliedu.entity.Course;
import com.intelliedu.service.CourseService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 课程管理接口，对应 course.html。
 */
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ApiResult<PageResult<Course>> list(@RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int size,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) Long teacherId,
                                               @RequestParam(required = false) String semester) {
        return ApiResult.ok(courseService.findPage(page, size, keyword, teacherId, semester));
    }

    @GetMapping("/{id}")
    public ApiResult<Course> detail(@PathVariable Long id) {
        return ApiResult.ok(courseService.findById(id));
    }

    @PostMapping
    public ApiResult<Course> create(@RequestBody Course form) {
        return ApiResult.ok("新增课程成功", courseService.create(form));
    }

    @PutMapping("/{id}")
    public ApiResult<Course> update(@PathVariable Long id, @RequestBody Course form) {
        return ApiResult.ok("修改课程成功", courseService.update(id, form));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return ApiResult.ok("删除课程成功", null);
    }
}
