package com.intelliedu.service;

import com.intelliedu.common.BusinessException;
import com.intelliedu.common.PageResult;
import com.intelliedu.common.Validate;
import com.intelliedu.entity.Teacher;
import com.intelliedu.mapper.TeacherMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

/**
 * 教师业务：分页查询、新增、修改、删除，删除前检查是否仍有课程。
 */
@Service
public class TeacherService {

    private static final Pattern TEACHER_NO = Pattern.compile("^[0-9A-Za-z]{3,20}$");

    private final TeacherMapper teacherMapper;

    public TeacherService(TeacherMapper teacherMapper) {
        this.teacherMapper = teacherMapper;
    }

    public PageResult<Teacher> findPage(int page, int size, String keyword, String department) {
        int safePage = Math.max(page, 1);
        int safeSize = size <= 0 ? 10 : Math.min(size, 200);
        String safeKeyword = keyword == null ? null : keyword.trim();
        String safeDepartment = department == null || department.trim().isEmpty() ? null : department.trim();

        long total = teacherMapper.count(safeKeyword, safeDepartment);
        List<Teacher> list = teacherMapper.findPage(safeKeyword, safeDepartment,
                (safePage - 1) * safeSize, safeSize);
        return new PageResult<>(list, total, safePage, safeSize);
    }

    public Teacher findById(Long id) {
        Teacher teacher = teacherMapper.findById(Validate.id(id, "教师"));
        if (teacher == null) {
            throw new BusinessException(404, "教师不存在或已被删除");
        }
        return teacher;
    }

    public List<Teacher> findAll() {
        return teacherMapper.findAll();
    }

    public List<String> findDepartments() {
        return teacherMapper.findDepartments();
    }

    @Transactional
    public Teacher create(Teacher form) {
        Teacher teacher = normalize(form);
        if (teacherMapper.findByTeacherNo(teacher.getTeacherNo()) != null) {
            throw new BusinessException(409, "教师编号 " + teacher.getTeacherNo() + " 已存在，请勿重复添加");
        }
        teacherMapper.insert(teacher);
        return teacherMapper.findById(teacher.getId());
    }

    @Transactional
    public Teacher update(Long id, Teacher form) {
        Teacher existing = findById(id);
        Teacher teacher = normalize(form);
        teacher.setId(existing.getId());

        Teacher sameNo = teacherMapper.findByTeacherNo(teacher.getTeacherNo());
        if (sameNo != null && !sameNo.getId().equals(teacher.getId())) {
            throw new BusinessException(409, "教师编号 " + teacher.getTeacherNo() + " 已被其他教师使用");
        }

        teacherMapper.update(teacher);
        return teacherMapper.findById(teacher.getId());
    }

    @Transactional
    public void delete(Long id) {
        Teacher teacher = findById(id);
        int courseCount = teacherMapper.countCourses(teacher.getId());
        if (courseCount > 0) {
            throw new BusinessException(409, "该教师仍有 " + courseCount + " 门课程，请先更换课程授课教师");
        }
        teacherMapper.deleteById(id);
    }

    private Teacher normalize(Teacher form) {
        if (form == null) {
            throw new BusinessException("请求内容不能为空");
        }
        Teacher teacher = new Teacher();
        teacher.setId(form.getId());

        String no = Validate.required(form.getTeacherNo(), "教师编号", 20);
        Validate.pattern(no, TEACHER_NO, "教师编号需为 3-20 位字母或数字");
        teacher.setTeacherNo(no);

        teacher.setName(Validate.required(form.getName(), "姓名", 50));

        String title = Validate.optional(form.getTitle(), "职称", 20);
        teacher.setTitle(title == null ? "讲师" : title);

        teacher.setDepartment(Validate.required(form.getDepartment(), "所属院系", 64));
        teacher.setPhone(Validate.phone(form.getPhone()));
        teacher.setEmail(Validate.email(form.getEmail()));
        return teacher;
    }
}
