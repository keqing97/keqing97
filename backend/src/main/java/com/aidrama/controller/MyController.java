package com.aidrama.controller;

import com.aidrama.common.ApiResponse;
import com.aidrama.common.PageView;
import com.aidrama.dto.DramaDtos.DramaView;
import com.aidrama.service.DramaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/my")
public class MyController {

    private final DramaService dramaService;

    public MyController(DramaService dramaService) {
        this.dramaService = dramaService;
    }

    @GetMapping("/dramas")
    public ApiResponse<PageView<DramaView>> myDramas(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ApiResponse.ok(dramaService.myPage(status, keyword, page, size));
    }

    @GetMapping("/favorites")
    public ApiResponse<PageView<DramaView>> favorites(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ApiResponse.ok(dramaService.favoritePage(page, size));
    }
}
