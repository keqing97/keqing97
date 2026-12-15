package com.aidrama.dto;

import com.aidrama.entity.Drama;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class DramaDtos {

    private DramaDtos() {
    }

    public record DramaRequest(
            @NotBlank(message = "漫剧名称不能为空")
            @Size(max = 60, message = "漫剧名称不能超过 60 个字符")
            String title,
            @Size(max = 255, message = "封面地址过长")
            String coverUrl,
            @NotBlank(message = "请选择分类")
            @Size(max = 20, message = "分类名称过长")
            String category,
            @Size(max = 500, message = "剧情简介不能超过 500 个字符")
            String description,
            @DecimalMin(value = "0.0", message = "评分不能小于 0")
            @DecimalMax(value = "10.0", message = "评分不能大于 10")
            BigDecimal rating,
            LocalDate releaseDate) {
    }

    public record DramaView(Long id, String title, String coverUrl, String category, String description,
                            Integer totalEpisodes, String status, Long playCount, BigDecimal rating,
                            LocalDate releaseDate, String rejectReason, Long authorId, String authorName,
                            boolean favorited, LocalDateTime createdAt, LocalDateTime updatedAt) {
    }

    public record DramaDetailView(DramaView drama, List<EpisodeDtos.EpisodeView> episodes) {
    }

    public record AuditRequest(@Size(max = 200, message = "备注最长 200 个字符") String remark,
                               @Size(max = 200, message = "驳回原因最长 200 个字符") String reason) {
    }

    public record AuditLogView(Long id, Long dramaId, String action, Long operatorId, String operatorName,
                               String remark, LocalDateTime createdAt) {
    }
}
