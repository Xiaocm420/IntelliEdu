package com.intelliedu.service;

import com.intelliedu.common.BusinessException;
import com.intelliedu.common.PageResult;
import com.intelliedu.common.Validate;
import com.intelliedu.entity.Enrollment;
import com.intelliedu.entity.Score;
import com.intelliedu.mapper.EnrollmentMapper;
import com.intelliedu.mapper.ScoreMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 成绩业务：按选课记录查询、录入和修改，分数范围 0-100，一条选课只保存一份成绩。
 */
@Service
public class ScoreService {

    private final ScoreMapper scoreMapper;
    private final EnrollmentMapper enrollmentMapper;

    public ScoreService(ScoreMapper scoreMapper, EnrollmentMapper enrollmentMapper) {
        this.scoreMapper = scoreMapper;
        this.enrollmentMapper = enrollmentMapper;
    }

    /** 列表以选课记录为主，未录入成绩的记录 score 为 null，便于页面直接挑记录录入 */
    public PageResult<Score> findPage(int page, int size, String keyword, Long courseId, Long studentId) {
        int safePage = Math.max(page, 1);
        int safeSize = size <= 0 ? 10 : Math.min(size, 200);
        String safeKeyword = keyword == null ? null : keyword.trim();

        long total = scoreMapper.count(safeKeyword, courseId, studentId);
        List<Score> list = scoreMapper.findPage(safeKeyword, courseId, studentId,
                (safePage - 1) * safeSize, safeSize);
        return new PageResult<>(list, total, safePage, safeSize);
    }

    public Score findById(Long id) {
        Score score = scoreMapper.findById(Validate.id(id, "成绩"));
        if (score == null) {
            throw new BusinessException(404, "成绩记录不存在");
        }
        return score;
    }

    @Transactional
    public Score create(Long enrollmentId, Double value) {
        Enrollment enrollment = enrollmentMapper.findById(Validate.id(enrollmentId, "选课记录"));
        if (enrollment == null) {
            throw new BusinessException("选课记录不存在，请先完成选课");
        }
        if (scoreMapper.findByEnrollmentId(enrollmentId) != null) {
            throw new BusinessException(409, "该选课记录已录入成绩，请使用修改功能");
        }

        double score = Validate.decimal(value, "成绩", 0, 100);
        Score entity = new Score();
        entity.setEnrollmentId(enrollmentId);
        entity.setScore(score);
        scoreMapper.insert(entity);
        return scoreMapper.findById(entity.getId());
    }

    @Transactional
    public Score update(Long id, Double value) {
        findById(id);
        double score = Validate.decimal(value, "成绩", 0, 100);
        scoreMapper.update(id, score);
        return scoreMapper.findById(id);
    }

    @Transactional
    public void delete(Long id) {
        findById(id);
        scoreMapper.deleteById(id);
    }
}
