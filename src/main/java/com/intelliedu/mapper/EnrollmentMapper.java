package com.intelliedu.mapper;

import com.intelliedu.entity.Enrollment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 选课表访问接口，SQL 见 resources/mapper/EnrollmentMapper.xml。
 */
public interface EnrollmentMapper {

    List<Enrollment> findPage(@Param("keyword") String keyword,
                              @Param("studentId") Long studentId,
                              @Param("courseId") Long courseId,
                              @Param("offset") int offset,
                              @Param("size") int size);

    long count(@Param("keyword") String keyword,
               @Param("studentId") Long studentId,
               @Param("courseId") Long courseId);

    Enrollment findById(@Param("id") Long id);

    Enrollment findByStudentAndCourse(@Param("studentId") Long studentId,
                                      @Param("courseId") Long courseId);

    List<Long> findCourseIdsByStudent(@Param("studentId") Long studentId);

    List<Long> findTeacherIdsByStudent(@Param("studentId") Long studentId);

    int insert(Enrollment enrollment);

    int deleteById(@Param("id") Long id);

    long countByStudent(@Param("studentId") Long studentId);
}
