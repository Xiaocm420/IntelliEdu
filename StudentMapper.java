package com.intelliedu.mapper;

import com.intelliedu.entity.Student;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 学生表访问接口，SQL 见 resources/mapper/StudentMapper.xml。
 */
public interface StudentMapper {

    List<Student> findPage(@Param("keyword") String keyword,
                           @Param("major") String major,
                           @Param("offset") int offset,
                           @Param("size") int size);

    long count(@Param("keyword") String keyword, @Param("major") String major);

    Student findById(@Param("id") Long id);

    Student findByStudentNo(@Param("studentNo") String studentNo);

    List<String> findMajors();

    List<Student> findAll();

    int insert(Student student);

    int update(Student student);

    int deleteById(@Param("id") Long id);
}
