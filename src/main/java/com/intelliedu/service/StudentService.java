package com.intelliedu.service;

import com.intelliedu.common.BusinessException;
import com.intelliedu.common.PageResult;
import com.intelliedu.common.Validate;
import com.intelliedu.entity.Student;
import com.intelliedu.mapper.EnrollmentMapper;
import com.intelliedu.mapper.StudentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

/**
 * 学生业务：分页查询、新增、修改、删除，以及学号唯一与字段校验。
 */
@Service
public class StudentService {

    private static final Pattern STUDENT_NO = Pattern.compile("^[0-9A-Za-z]{4,20}$");

    private final StudentMapper studentMapper;
    private final EnrollmentMapper enrollmentMapper;

    public StudentService(StudentMapper studentMapper, EnrollmentMapper enrollmentMapper) {
        this.studentMapper = studentMapper;
        this.enrollmentMapper = enrollmentMapper;
    }

    public PageResult<Student> findPage(int page, int size, String keyword, String major) {
        int safePage = Math.max(page, 1);
        int safeSize = size <= 0 ? 10 : Math.min(size, 200);
        String safeKeyword = keyword == null ? null : keyword.trim();
        String safeMajor = major == null || major.trim().isEmpty() ? null : major.trim();

        long total = studentMapper.count(safeKeyword, safeMajor);
        List<Student> list = studentMapper.findPage(safeKeyword, safeMajor,
                (safePage - 1) * safeSize, safeSize);
        return new PageResult<>(list, total, safePage, safeSize);
    }

    public Student findById(Long id) {
        Student student = studentMapper.findById(Validate.id(id, "学生"));
        if (student == null) {
            throw new BusinessException(404, "学生不存在或已被删除");
        }
        return student;
    }

    public List<Student> findAll() {
        return studentMapper.findAll();
    }

    public List<String> findMajors() {
        return studentMapper.findMajors();
    }

    @Transactional
    public Student create(Student form) {
        Student student = normalize(form);
        if (studentMapper.findByStudentNo(student.getStudentNo()) != null) {
            throw new BusinessException(409, "学号 " + student.getStudentNo() + " 已存在，请勿重复添加");
        }
        studentMapper.insert(student);
        return studentMapper.findById(student.getId());
    }

    @Transactional
    public Student update(Long id, Student form) {
        Student existing = findById(id);
        Student student = normalize(form);
        student.setId(existing.getId());

        Student sameNo = studentMapper.findByStudentNo(student.getStudentNo());
        if (sameNo != null && !sameNo.getId().equals(student.getId())) {
            throw new BusinessException(409, "学号 " + student.getStudentNo() + " 已被其他学生使用");
        }

        studentMapper.update(student);
        return studentMapper.findById(student.getId());
    }

    @Transactional
    public void delete(Long id) {
        findById(id);
        long enrollmentCount = enrollmentMapper.countByStudent(id);
        if (enrollmentCount > 0) {
            throw new BusinessException(409, "该学生还有 " + enrollmentCount + " 条选课记录，请先在选课管理中退课");
        }
        studentMapper.deleteById(id);
    }

    /** 统一去空格并校验必填、格式、长度 */
    private Student normalize(Student form) {
        if (form == null) {
            throw new BusinessException("请求内容不能为空");
        }
        Student student = new Student();
        student.setId(form.getId());

        String no = Validate.required(form.getStudentNo(), "学号", 20);
        Validate.pattern(no, STUDENT_NO, "学号需为 4-20 位字母或数字");
        student.setStudentNo(no);

        student.setName(Validate.required(form.getName(), "姓名", 50));

        String gender = Validate.optional(form.getGender(), "性别", 4);
        if (gender == null) {
            gender = "男";
        }
        if (!"男".equals(gender) && !"女".equals(gender)) {
            throw new BusinessException("性别只能选择男或女");
        }
        student.setGender(gender);

        student.setMajor(Validate.required(form.getMajor(), "专业", 64));
        student.setClassName(Validate.required(form.getClassName(), "班级", 64));
        student.setPhone(Validate.phone(form.getPhone()));
        student.setEmail(Validate.email(form.getEmail()));
        return student;
    }
}
