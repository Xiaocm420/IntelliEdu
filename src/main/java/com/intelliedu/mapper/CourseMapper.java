package com.intelliedu.mapper;

import com.intelliedu.entity.Course;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 课程表访问接口，SQL 见 resources/mapper/CourseMapper.xml。
 */
public interface CourseMapper {

    List<Course> findPage(@Param("keyword") String keyword,
                          @Param("teacherId") Long teacherId,
                          @Param("semester") String semester,
                          @Param("offset") int offset,
                          @Param("size") int size);

    long count(@Param("keyword") String keyword,
               @Param("teacherId") Long teacherId,
               @Param("semester") String semester);

    Course findById(@Param("id") Long id);

    Course findByCourseNo(@Param("courseNo") String courseNo);

    List<Course> findAllWithStats();

    List<Course> findByTeacherId(@Param("teacherId") Long teacherId);

    int insert(Course course);

    int update(Course course);

    int deleteById(@Param("id") Long id);

    long countEnrollments(@Param("courseId") Long courseId);
}
