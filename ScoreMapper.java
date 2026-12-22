package com.intelliedu.mapper;

import com.intelliedu.entity.Score;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 成绩表访问接口，SQL 见 resources/mapper/ScoreMapper.xml。
 */
public interface ScoreMapper {

    List<Score> findPage(@Param("keyword") String keyword,
                         @Param("courseId") Long courseId,
                         @Param("studentId") Long studentId,
                         @Param("offset") int offset,
                         @Param("size") int size);

    long count(@Param("keyword") String keyword,
               @Param("courseId") Long courseId,
               @Param("studentId") Long studentId);

    Score findById(@Param("id") Long id);

    Score findByEnrollmentId(@Param("enrollmentId") Long enrollmentId);

    int insert(Score score);

    int update(@Param("id") Long id, @Param("score") Double score);

    int deleteById(@Param("id") Long id);

    int deleteByEnrollmentId(@Param("enrollmentId") Long enrollmentId);
}
