package com.intelliedu.controller;

import com.intelliedu.common.ApiResult;
import com.intelliedu.common.BusinessException;
import com.intelliedu.entity.DashboardStatistics;
import com.intelliedu.service.RecommendationService;
import com.intelliedu.service.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 首页统计与课程推荐接口，供 Dashboard 和推荐列表使用。
 */
@RestController
@RequestMapping("/api")
public class DashboardController {

    private final StatisticsService statisticsService;
    private final RecommendationService recommendationService;

    public DashboardController(StatisticsService statisticsService,
                               RecommendationService recommendationService) {
        this.statisticsService = statisticsService;
        this.recommendationService = recommendationService;
    }

    @GetMapping("/dashboard/statistics")
    public ApiResult<DashboardStatistics> statistics() {
        return ApiResult.ok(statisticsService.statistics());
    }

    @GetMapping("/recommendations/{studentId}")
    public ApiResult<Map<String, Object>> recommendations(@PathVariable Long studentId) {
        Map<String, Object> result = recommendationService.recommend(studentId);
        if (result == null) {
            throw new BusinessException(404, "学生不存在，无法生成推荐");
        }
        return ApiResult.ok(result);
    }
}
