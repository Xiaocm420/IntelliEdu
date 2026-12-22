package com.intelliedu.service;

import com.intelliedu.entity.CourseRecommendation;
import com.intelliedu.entity.Course;
import com.intelliedu.entity.Student;
import com.intelliedu.mapper.CourseMapper;
import com.intelliedu.mapper.EnrollmentMapper;
import com.intelliedu.mapper.StudentMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 课程推荐：基于可解释规则的加权打分，排除已选课程，按得分返回前 5 门。
 *
 * 评分规则（总分不超过 100）：
 * 1. 专业匹配 +30：课程编号前缀与专业培养方向一致；
 * 2. 选课热度 +25/20/15：按选课人数排名，前 3 名分别加 25、20、15 分；
 * 3. 教师熟悉度 +15：授课教师也教过该学生已选课程；
 * 4. 余量充足 +10：剩余名额不低于容量的 30%；
 * 5. 学分进度 +5：学分不低于 4 分。
 */
@Service
public class RecommendationService {

    private final StudentMapper studentMapper;
    private final CourseMapper courseMapper;
    private final EnrollmentMapper enrollmentMapper;

    public RecommendationService(StudentMapper studentMapper, CourseMapper courseMapper,
                                 EnrollmentMapper enrollmentMapper) {
        this.studentMapper = studentMapper;
        this.courseMapper = courseMapper;
        this.enrollmentMapper = enrollmentMapper;
    }

    public Map<String, Object> recommend(Long studentId) {
        Student student = studentMapper.findById(studentId);
        if (student == null) {
            return null;
        }

        List<Long> enrolledCourseIds = enrollmentMapper.findCourseIdsByStudent(studentId);
        List<Long> familiarTeacherIds = enrollmentMapper.findTeacherIdsByStudent(studentId);

        List<Course> courses = courseMapper.findAllWithStats();

        // 选课人数排名，用于热度加分
        List<Course> sortedByPopularity = new ArrayList<>(courses);
        sortedByPopularity.sort(Comparator.comparingInt(
                (Course c) -> c.getEnrolledCount() == null ? 0 : c.getEnrolledCount()).reversed());
        Map<Long, Integer> popularityRank = new HashMap<>();
        for (int i = 0; i < sortedByPopularity.size(); i++) {
            popularityRank.put(sortedByPopularity.get(i).getId(), i + 1);
        }

        List<CourseRecommendation> recommendations = new ArrayList<>();
        for (Course course : courses) {
            if (enrolledCourseIds.contains(course.getId())) {
                continue;
            }
            CourseRecommendation item = evaluate(student, course,
                    popularityRank.getOrDefault(course.getId(), Integer.MAX_VALUE),
                    familiarTeacherIds);
            recommendations.add(item);
        }

        recommendations.sort(Comparator.comparingInt(CourseRecommendation::getScore).reversed());
        if (recommendations.size() > 5) {
            recommendations = recommendations.subList(0, 5);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("studentId", student.getId());
        result.put("studentNo", student.getStudentNo());
        result.put("studentName", student.getName());
        result.put("major", student.getMajor());
        result.put("className", student.getClassName());
        result.put("recommendations", recommendations);
        return result;
    }

    private CourseRecommendation evaluate(Student student, Course course, int rank,
                                          List<Long> familiarTeacherIds) {
        CourseRecommendation item = new CourseRecommendation();
        item.setCourseId(course.getId());
        item.setCourseNo(course.getCourseNo());
        item.setCourseName(course.getName());
        item.setTeacherName(course.getTeacherName());
        item.setCredit(course.getCredit());
        item.setSemester(course.getSemester());
        item.setCapacity(course.getCapacity());
        item.setEnrolledCount(course.getEnrolledCount() == null ? 0L : course.getEnrolledCount().longValue());
        item.setRemaining(course.getRemaining());

        int score = 0;
        List<String> reasons = new ArrayList<>();

        if (matchesMajor(student.getMajor(), course.getCourseNo())) {
            score += 30;
            reasons.add("课程方向与你的专业（" + student.getMajor() + "）匹配");
        }

        long enrolled = item.getEnrolledCount();
        if (rank == 1) {
            score += 25;
            reasons.add("当前选课人数最多，共 " + enrolled + " 人，属于热门课程");
        } else if (rank == 2) {
            score += 20;
            reasons.add("选课热度排名第 2，共 " + enrolled + " 人");
        } else if (rank == 3) {
            score += 15;
            reasons.add("选课热度排名第 3，共 " + enrolled + " 人");
        }

        if (course.getTeacherId() != null && familiarTeacherIds.contains(course.getTeacherId())) {
            score += 15;
            reasons.add("授课教师 " + course.getTeacherName() + " 也为你已选课程的任课教师");
        }

        int capacity = course.getCapacity() == null ? 0 : course.getCapacity();
        int remaining = item.getRemaining() == null ? 0 : item.getRemaining();
        if (capacity > 0 && remaining >= Math.max(1, capacity * 30 / 100)) {
            score += 10;
            reasons.add("剩余名额 " + remaining + " 个，选课成功率较高");
        }

        if (course.getCredit() != null && course.getCredit() >= 4.0) {
            score += 5;
            reasons.add("学分较高（" + course.getCredit() + " 学分），有利于学分进度");
        }

        if (reasons.isEmpty()) {
            reasons.add("该课程仍有余量，可作为本学期的拓展选择");
        }

        item.setScore(Math.min(score, 100));
        item.setReasons(reasons);
        return item;
    }

    /** 专业与课程编号前缀的对应关系，规则写死在服务中，便于答辩解释 */
    private boolean matchesMajor(String major, String courseNo) {
        if (major == null || courseNo == null) {
            return false;
        }
        String no = courseNo.toUpperCase();
        if (major.contains("计算机")) {
            return no.startsWith("CS");
        }
        if (major.contains("软件")) {
            return no.startsWith("SE") || no.startsWith("CS");
        }
        if (major.contains("数据")) {
            return no.startsWith("DS") || "CS202".equals(no);
        }
        if (major.contains("信息安全") || major.contains("网络")) {
            return no.startsWith("IS") || "CS203".equals(no);
        }
        return false;
    }
}
