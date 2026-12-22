package com.intelliedu.service;

import com.intelliedu.entity.DashboardStatistics;
import com.intelliedu.mapper.StatisticsMapper;
import org.springframework.stereotype.Service;

/**
 * 首页统计：人数、选课量、课程热度、成绩分布与专业分布，数据全部来自数据库统计查询。
 */
@Service
public class StatisticsService {

    private final StatisticsMapper statisticsMapper;

    public StatisticsService(StatisticsMapper statisticsMapper) {
        this.statisticsMapper = statisticsMapper;
    }

    public DashboardStatistics statistics() {
        DashboardStatistics statistics = new DashboardStatistics();
        statistics.setStudentCount(statisticsMapper.countStudents());
        statistics.setTeacherCount(statisticsMapper.countTeachers());
        statistics.setCourseCount(statisticsMapper.countCourses());
        statistics.setEnrollmentCount(statisticsMapper.countEnrollments());
        statistics.setScoreCount(statisticsMapper.countScores());
        statistics.setAverageScore(statisticsMapper.averageScore());
        statistics.setCoursePopularity(statisticsMapper.coursePopularity());
        statistics.setScoreDistribution(statisticsMapper.scoreDistribution());
        statistics.setMajorDistribution(statisticsMapper.majorDistribution());
        return statistics;
    }
}
