package com.intelliedu.mapper;

import com.intelliedu.entity.CoursePopularity;
import com.intelliedu.entity.MajorCount;
import com.intelliedu.entity.ScoreBucket;

import java.util.List;

/**
 * 统计查询接口，供 Dashboard 与课程推荐使用，SQL 见 resources/mapper/StatisticsMapper.xml。
 */
public interface StatisticsMapper {

    long countStudents();

    long countTeachers();

    long countCourses();

    long countEnrollments();

    long countScores();

    Double averageScore();

    List<CoursePopularity> coursePopularity();

    List<ScoreBucket> scoreDistribution();

    List<MajorCount> majorDistribution();
}
