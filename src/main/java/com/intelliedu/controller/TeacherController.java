package com.intelliedu.controller;

import com.intelliedu.common.ApiResult;
import com.intelliedu.common.PageResult;
import com.intelliedu.entity.Teacher;
import com.intelliedu.service.TeacherService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 教师管理接口，对应 teacher.html。
 */
@RestController
@RequestMapping("/api/teachers")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping
    public ApiResult<PageResult<Teacher>> list(@RequestParam(defaultValue = "1") int page,
                                                @RequestParam(defaultValue = "10") int size,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) String department) {
        return ApiResult.ok(teacherService.findPage(page, size, keyword, department));
    }

    @GetMapping("/departments")
    public ApiResult<List<String>> departments() {
        return ApiResult.ok(teacherService.findDepartments());
    }

    @GetMapping("/options")
    public ApiResult<List<Teacher>> options() {
        return ApiResult.ok(teacherService.findAll());
    }

    @GetMapping("/{id}")
    public ApiResult<Teacher> detail(@PathVariable Long id) {
        return ApiResult.ok(teacherService.findById(id));
    }

    @PostMapping
    public ApiResult<Teacher> create(@RequestBody Teacher form) {
        return ApiResult.ok("新增教师成功", teacherService.create(form));
    }

    @PutMapping("/{id}")
    public ApiResult<Teacher> update(@PathVariable Long id, @RequestBody Teacher form) {
        return ApiResult.ok("修改教师成功", teacherService.update(id, form));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        teacherService.delete(id);
        return ApiResult.ok("删除教师成功", null);
    }
}
