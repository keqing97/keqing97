package com.aidrama.controller;

import com.aidrama.common.ApiResponse;
import com.aidrama.dto.EpisodeDtos.EpisodeRequest;
import com.aidrama.dto.EpisodeDtos.EpisodeView;
import com.aidrama.service.EpisodeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/episodes")
public class EpisodeController {

    private final EpisodeService episodeService;

    public EpisodeController(EpisodeService episodeService) {
        this.episodeService = episodeService;
    }

    @PutMapping("/{id}")
    public ApiResponse<EpisodeView> update(@PathVariable Long id, @Valid @RequestBody EpisodeRequest request) {
        return ApiResponse.ok(episodeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        episodeService.delete(id);
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/play")
    public ApiResponse<EpisodeView> play(@PathVariable Long id) {
        return ApiResponse.ok(episodeService.play(id));
    }
}
