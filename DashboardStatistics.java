package com.intelliedu.entity;

import java.util.List;

/**
 * 首页统计结果，对应 GET /api/dashboard/statistics。
 */
public class DashboardStatistics {

    private Long studentCount;
    private Long teacherCount;
    private Long courseCount;
    private Long enrollmentCount;
    private Long scoreCount;
    private Double averageScore;
    private List<CoursePopularity> coursePopularity;
    private List<ScoreBucket> scoreDistribution;
    private List<MajorCount> majorDistribution;

    public Long getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(Long studentCount) {
        this.studentCount = studentCount;
    }

    public Long getTeacherCount() {
        return teacherCount;
    }

    public void setTeacherCount(Long teacherCount) {
        this.teacherCount = teacherCount;
    }

    public Long getCourseCount() {
        return courseCount;
    }

    public void setCourseCount(Long courseCount) {
        this.courseCount = courseCount;
    }

    public Long getEnrollmentCount() {
        return enrollmentCount;
    }

    public void setEnrollmentCount(Long enrollmentCount) {
        this.enrollmentCount = enrollmentCount;
    }

    public Long getScoreCount() {
        return scoreCount;
    }

    public void setScoreCount(Long scoreCount) {
        this.scoreCount = scoreCount;
    }

    public Double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(Double averageScore) {
        this.averageScore = averageScore;
    }

    public List<CoursePopularity> getCoursePopularity() {
        return coursePopularity;
    }

    public void setCoursePopularity(List<CoursePopularity> coursePopularity) {
        this.coursePopularity = coursePopularity;
    }

    public List<ScoreBucket> getScoreDistribution() {
        return scoreDistribution;
    }

    public void setScoreDistribution(List<ScoreBucket> scoreDistribution) {
        this.scoreDistribution = scoreDistribution;
    }

    public List<MajorCount> getMajorDistribution() {
        return majorDistribution;
    }

    public void setMajorDistribution(List<MajorCount> majorDistribution) {
        this.majorDistribution = majorDistribution;
    }
}
