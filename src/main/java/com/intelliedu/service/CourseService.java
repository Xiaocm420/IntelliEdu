package com.intelliedu.service;

import com.intelliedu.common.BusinessException;
import com.intelliedu.common.PageResult;
import com.intelliedu.common.Validate;
import com.intelliedu.entity.Course;
import com.intelliedu.mapper.CourseMapper;
import com.intelliedu.mapper.TeacherMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

/**
 * 课程业务：分页查询、新增、修改、删除，校验课程编号唯一、教师存在与容量。
 */
@Service
public class CourseService {

    private static final Pattern COURSE_NO = Pattern.compile("^[0-9A-Za-z-]{2,20}$");
    private static final Pattern SEMESTER = Pattern.compile("^\\d{4}-\\d{4}-[12]$");

    private final CourseMapper courseMapper;
    private final TeacherMapper teacherMapper;

    public CourseService(CourseMapper courseMapper, TeacherMapper teacherMapper) {
        this.courseMapper = courseMapper;
        this.teacherMapper = teacherMapper;
    }

    public PageResult<Course> findPage(int page, int size, String keyword, Long teacherId, String semester) {
        int safePage = Math.max(page, 1);
        int safeSize = size <= 0 ? 10 : Math.min(size, 200);
        String safeKeyword = keyword == null ? null : keyword.trim();
        String safeSemester = semester == null || semester.trim().isEmpty() ? null : semester.trim();

        long total = courseMapper.count(safeKeyword, teacherId, safeSemester);
        List<Course> list = courseMapper.findPage(safeKeyword, teacherId, safeSemester,
                (safePage - 1) * safeSize, safeSize);
        return new PageResult<>(list, total, safePage, safeSize);
    }

    public Course findById(Long id) {
        Course course = courseMapper.findById(Validate.id(id, "课程"));
        if (course == null) {
            throw new BusinessException(404, "课程不存在或已被删除");
        }
        return course;
    }

    @Transactional
    public Course create(Course form) {
        Course course = normalize(form);
        if (courseMapper.findByCourseNo(course.getCourseNo()) != null) {
            throw new BusinessException(409, "课程编号 " + course.getCourseNo() + " 已存在，请勿重复添加");
        }
        courseMapper.insert(course);
        return courseMapper.findById(course.getId());
    }

    @Transactional
    public Course update(Long id, Course form) {
        Course existing = findById(id);
        Course course = normalize(form);
        course.setId(existing.getId());

        Course sameNo = courseMapper.findByCourseNo(course.getCourseNo());
        if (sameNo != null && !sameNo.getId().equals(course.getId())) {
            throw new BusinessException(409, "课程编号 " + course.getCourseNo() + " 已被其他课程使用");
        }

        long enrolled = courseMapper.countEnrollments(course.getId());
        if (course.getCapacity() < enrolled) {
            throw new BusinessException("课程容量不能小于当前已选人数 " + enrolled);
        }

        courseMapper.update(course);
        return courseMapper.findById(course.getId());
    }

    @Transactional
    public void delete(Long id) {
        Course course = findById(id);
        long enrolled = courseMapper.countEnrollments(course.getId());
        if (enrolled > 0) {
            throw new BusinessException(409, "该课程已有 " + enrolled + " 条选课记录，请先退课再删除");
        }
        courseMapper.deleteById(id);
    }

    private Course normalize(Course form) {
        if (form == null) {
            throw new BusinessException("请求内容不能为空");
        }
        Course course = new Course();
        course.setId(form.getId());

        String no = Validate.required(form.getCourseNo(), "课程编号", 20);
        Validate.pattern(no, COURSE_NO, "课程编号需为 2-20 位字母、数字或短横线");
        course.setCourseNo(no);

        course.setName(Validate.required(form.getName(), "课程名称", 80));
        course.setCredit(Validate.decimal(form.getCredit(), "学分", 0.5, 20));
        course.setHours(Validate.integer(form.getHours(), "学时", 1, 300));

        Long teacherId = Validate.id(form.getTeacherId(), "授课教师");
        if (teacherMapper.findById(teacherId) == null) {
            throw new BusinessException("授课教师不存在，请重新选择");
        }
        course.setTeacherId(teacherId);

        String semester = Validate.required(form.getSemester(), "开课学期", 20);
        Validate.pattern(semester, SEMESTER, "开课学期格式应为 2026-2027-1");
        course.setSemester(semester);

        course.setCapacity(Validate.integer(form.getCapacity(), "课程容量", 1, 500));
        course.setDescription(Validate.optional(form.getDescription(), "课程简介", 255));
        return course;
    }
}
