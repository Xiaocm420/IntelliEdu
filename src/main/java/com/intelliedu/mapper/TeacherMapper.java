package com.intelliedu.mapper;

import com.intelliedu.entity.Teacher;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 教师表访问接口，SQL 见 resources/mapper/TeacherMapper.xml。
 */
public interface TeacherMapper {

    List<Teacher> findPage(@Param("keyword") String keyword,
                           @Param("department") String department,
                           @Param("offset") int offset,
                           @Param("size") int size);

    long count(@Param("keyword") String keyword, @Param("department") String department);

    Teacher findById(@Param("id") Long id);

    Teacher findByTeacherNo(@Param("teacherNo") String teacherNo);

    List<String> findDepartments();

    List<Teacher> findAll();

    int insert(Teacher teacher);

    int update(Teacher teacher);

    int deleteById(@Param("id") Long id);

    int countCourses(@Param("teacherId") Long teacherId);
}
