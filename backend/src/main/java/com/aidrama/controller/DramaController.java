package com.aidrama.controller;

import com.aidrama.common.ApiResponse;
import com.aidrama.common.PageView;
import com.aidrama.dto.DramaDtos.AuditLogView;
import com.aidrama.dto.DramaDtos.DramaDetailView;
import com.aidrama.dto.DramaDtos.DramaRequest;
import com.aidrama.dto.DramaDtos.DramaView;
import com.aidrama.dto.EpisodeDtos.EpisodeRequest;
import com.aidrama.dto.EpisodeDtos.EpisodeView;
import com.aidrama.service.DramaService;
import com.aidrama.service.EpisodeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dramas")
public class DramaController {

    private final DramaService dramaService;
    private final EpisodeService episodeService;

    public DramaController(DramaService dramaService, EpisodeService episodeService) {
        this.dramaService = dramaService;
        this.episodeService = episodeService;
    }

    @GetMapping
    public ApiResponse<PageView<DramaView>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "hot") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ApiResponse.ok(dramaService.publicPage(keyword, category, sort, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<DramaDetailView> detail(@PathVariable Long id) {
        return ApiResponse.ok(dramaService.detail(id));
    }

    @PostMapping
    public ApiResponse<DramaView> create(@Valid @RequestBody DramaRequest request) {
        return ApiResponse.ok(dramaService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<DramaView> update(@PathVariable Long id, @Valid @RequestBody DramaRequest request) {
        return ApiResponse.ok(dramaService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        dramaService.delete(id);
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/play")
    public ApiResponse<DramaView> play(@PathVariable Long id) {
        return ApiResponse.ok(dramaService.play(id));
    }

    @PostMapping("/{id}/favorite")
    public ApiResponse<Boolean> favorite(@PathVariable Long id) {
        return ApiResponse.ok(dramaService.toggleFavorite(id, true));
    }

    @DeleteMapping("/{id}/favorite")
    public ApiResponse<Boolean> unfavorite(@PathVariable Long id) {
        return ApiResponse.ok(dramaService.toggleFavorite(id, false));
    }

    @PostMapping("/{id}/offline")
    public ApiResponse<DramaView> offline(@PathVariable Long id) {
        return ApiResponse.ok(dramaService.offline(id));
    }

    @PostMapping("/{id}/resubmit")
    public ApiResponse<DramaView> resubmit(@PathVariable Long id) {
        return ApiResponse.ok(dramaService.resubmit(id));
    }

    @GetMapping("/{id}/audit-logs")
    public ApiResponse<List<AuditLogView>> auditLogs(@PathVariable Long id) {
        return ApiResponse.ok(dramaService.auditLogs(id));
    }

    @GetMapping("/{dramaId}/episodes")
    public ApiResponse<List<EpisodeView>> episodes(@PathVariable Long dramaId) {
        return ApiResponse.ok(episodeService.list(dramaId));
    }

    @PostMapping("/{dramaId}/episodes")
    public ApiResponse<EpisodeView> createEpisode(@PathVariable Long dramaId,
                                                  @Valid @RequestBody EpisodeRequest request) {
        return ApiResponse.ok(episodeService.create(dramaId, request));
    }
}
