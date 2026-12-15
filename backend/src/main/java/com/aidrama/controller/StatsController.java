package com.aidrama.controller;

import com.aidrama.common.ApiResponse;
import com.aidrama.dto.StatsDtos.CategoryStat;
import com.aidrama.dto.StatsDtos.Overview;
import com.aidrama.dto.StatsDtos.TopDrama;
import com.aidrama.dto.StatsDtos.TrendPoint;
import com.aidrama.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/overview")
    public ApiResponse<Overview> overview() {
        return ApiResponse.ok(statsService.overview());
    }

    @GetMapping("/category")
    public ApiResponse<List<CategoryStat>> category() {
        return ApiResponse.ok(statsService.categoryStats());
    }

    @GetMapping("/top")
    public ApiResponse<List<TopDrama>> top(@RequestParam(defaultValue = "10") int limit) {
        return ApiResponse.ok(statsService.topDramas(limit));
    }

    @GetMapping("/trend")
    public ApiResponse<List<TrendPoint>> trend(@RequestParam(defaultValue = "7") int days) {
        return ApiResponse.ok(statsService.trend(days));
    }
}
