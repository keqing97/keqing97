package com.aidrama.controller;

import com.aidrama.common.ApiResponse;
import com.aidrama.common.PageView;
import com.aidrama.dto.AuthDtos.UserView;
import com.aidrama.dto.DramaDtos.AuditRequest;
import com.aidrama.dto.DramaDtos.DramaView;
import com.aidrama.service.AuthService;
import com.aidrama.service.DramaService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final DramaService dramaService;
    private final AuthService authService;

    public AdminController(DramaService dramaService, AuthService authService) {
        this.dramaService = dramaService;
        this.authService = authService;
    }

    @GetMapping("/dramas")
    public ApiResponse<PageView<DramaView>> dramas(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ApiResponse.ok(dramaService.adminPage(status, keyword, page, size));
    }

    @PostMapping("/dramas/{id}/approve")
    public ApiResponse<DramaView> approve(@PathVariable Long id,
                                          @RequestBody(required = false) @Valid AuditRequest request) {
        return ApiResponse.ok(dramaService.audit(id, true, request));
    }

    @PostMapping("/dramas/{id}/reject")
    public ApiResponse<DramaView> reject(@PathVariable Long id,
                                         @RequestBody(required = false) @Valid AuditRequest request) {
        return ApiResponse.ok(dramaService.audit(id, false, request));
    }

    @GetMapping("/users")
    public ApiResponse<PageView<UserView>> users(@RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(authService.listUsers(page, size));
    }
}
