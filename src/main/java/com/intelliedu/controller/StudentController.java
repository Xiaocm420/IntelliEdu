package com.intelliedu.controller;

import com.intelliedu.common.ApiResult;
import com.intelliedu.common.PageResult;
import com.intelliedu.entity.Student;
import com.intelliedu.service.StudentService;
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
 * 学生管理接口：列表、详情、新增、修改、删除，对应 student.html。
 */
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public ApiResult<PageResult<Student>> list(@RequestParam(defaultValue = "1") int page,
                                                @RequestParam(defaultValue = "10") int size,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) String major) {
        return ApiResult.ok(studentService.findPage(page, size, keyword, major));
    }

    /** 供下拉框使用，路径字面量优先于 /{id} 匹配 */
    @GetMapping("/majors")
    public ApiResult<List<String>> majors() {
        return ApiResult.ok(studentService.findMajors());
    }

    @GetMapping("/options")
    public ApiResult<List<Student>> options() {
        return ApiResult.ok(studentService.findAll());
    }

    @GetMapping("/{id}")
    public ApiResult<Student> detail(@PathVariable Long id) {
        return ApiResult.ok(studentService.findById(id));
    }

    @PostMapping
    public ApiResult<Student> create(@RequestBody Student form) {
        return ApiResult.ok("新增学生成功", studentService.create(form));
    }

    @PutMapping("/{id}")
    public ApiResult<Student> update(@PathVariable Long id, @RequestBody Student form) {
        return ApiResult.ok("修改学生成功", studentService.update(id, form));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return ApiResult.ok("删除学生成功", null);
    }
}
