package com.intelliedu.service;

import com.intelliedu.common.BusinessException;
import com.intelliedu.common.PageResult;
import com.intelliedu.common.Validate;
import com.intelliedu.entity.Course;
import com.intelliedu.entity.Enrollment;
import com.intelliedu.entity.Student;
import com.intelliedu.mapper.CourseMapper;
import com.intelliedu.mapper.EnrollmentMapper;
import com.intelliedu.mapper.ScoreMapper;
import com.intelliedu.mapper.StudentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 选课业务：查询、选课、退课。选课校验重复选课与课程容量，退课同时清理该选课的成绩。
 */
@Service
public class EnrollmentService {

    private final EnrollmentMapper enrollmentMapper;
    private final StudentMapper studentMapper;
    private final CourseMapper courseMapper;
    private final ScoreMapper scoreMapper;

    public EnrollmentService(EnrollmentMapper enrollmentMapper, StudentMapper studentMapper,
                             CourseMapper courseMapper, ScoreMapper scoreMapper) {
        this.enrollmentMapper = enrollmentMapper;
        this.studentMapper = studentMapper;
        this.courseMapper = courseMapper;
        this.scoreMapper = scoreMapper;
    }

    public PageResult<Enrollment> findPage(int page, int size, String keyword, Long studentId, Long courseId) {
        int safePage = Math.max(page, 1);
        int safeSize = size <= 0 ? 10 : Math.min(size, 200);
        String safeKeyword = keyword == null ? null : keyword.trim();

        long total = enrollmentMapper.count(safeKeyword, studentId, courseId);
        List<Enrollment> list = enrollmentMapper.findPage(safeKeyword, studentId, courseId,
                (safePage - 1) * safeSize, safeSize);
        return new PageResult<>(list, total, safePage, safeSize);
    }

    public Enrollment findById(Long id) {
        Enrollment enrollment = enrollmentMapper.findById(Validate.id(id, "选课记录"));
        if (enrollment == null) {
            throw new BusinessException(404, "选课记录不存在或已退课");
        }
        return enrollment;
    }

    @Transactional
    public Enrollment create(Long studentId, Long courseId) {
        Student student = studentMapper.findById(Validate.id(studentId, "学生"));
        if (student == null) {
            throw new BusinessException("学生不存在，请重新选择");
        }

        Course course = courseMapper.findById(Validate.id(courseId, "课程"));
        if (course == null) {
            throw new BusinessException("课程不存在，请重新选择");
        }

        if (enrollmentMapper.findByStudentAndCourse(studentId, courseId) != null) {
            throw new BusinessException(409, student.getName() + " 已选过《" + course.getName() + "》，不能重复选课");
        }

        long enrolled = courseMapper.countEnrollments(courseId);
        if (course.getCapacity() != null && enrolled >= course.getCapacity()) {
            throw new BusinessException("《" + course.getName() + "》已满 " + course.getCapacity() + " 人，无法选课");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(studentId);
        enrollment.setCourseId(courseId);
        enrollment.setSemester(course.getSemester());
        enrollmentMapper.insert(enrollment);
        return enrollmentMapper.findById(enrollment.getId());
    }

    @Transactional
    public void delete(Long id) {
        Enrollment enrollment = findById(id);
        // 成绩依赖选课记录，先删除成绩再退课，否则外键约束会阻止删除
        scoreMapper.deleteByEnrollmentId(enrollment.getId());
        enrollmentMapper.deleteById(enrollment.getId());
    }
}
