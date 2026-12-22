package com.intelliedu.controller;

import com.intelliedu.common.ApiResult;
import com.intelliedu.common.PageResult;
import com.intelliedu.entity.Score;
import com.intelliedu.service.ScoreService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 成绩接口：查询、录入、修改，对应 score.html。
 */
@RestController
@RequestMapping("/api/scores")
public class ScoreController {

    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    @GetMapping
    public ApiResult<PageResult<Score>> list(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(required = false) Long courseId,
                                              @RequestParam(required = false) Long studentId) {
        return ApiResult.ok(scoreService.findPage(page, size, keyword, courseId, studentId));
    }

    @PostMapping
    public ApiResult<Score> create(@RequestBody Map<String, Object> body) {
        Long enrollmentId = toLong(body.get("enrollmentId"));
        return ApiResult.ok("成绩录入成功", scoreService.create(enrollmentId, toDouble(body.get("score"))));
    }

    @PutMapping("/{id}")
    public ApiResult<Score> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResult.ok("成绩修改成功", scoreService.update(id, toDouble(body.get("score"))));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        scoreService.delete(id);
        return ApiResult.ok("成绩删除成功", null);
    }

    private Long toLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof String text && !text.isBlank()) {
            try {
                return Long.valueOf(text.trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private Double toDouble(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        if (value instanceof String text && !text.isBlank()) {
            try {
                return Double.valueOf(text.trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}
