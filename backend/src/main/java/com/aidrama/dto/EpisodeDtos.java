package com.aidrama.dto;

import com.aidrama.entity.Episode;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class EpisodeDtos {

    private EpisodeDtos() {
    }

    public record EpisodeRequest(
            @NotNull(message = "集数不能为空")
            @Min(value = 1, message = "集数至少为 1")
            @Max(value = 500, message = "集数不能超过 500")
            Integer episodeNo,
            @NotBlank(message = "分集标题不能为空")
            @Size(max = 60, message = "分集标题不能超过 60 个字符")
            String title,
            @NotNull(message = "时长不能为空")
            @Min(value = 10, message = "时长至少 10 秒")
            @Max(value = 3600, message = "时长不能超过 3600 秒")
            Integer duration,
            @Size(max = 255, message = "播放地址过长")
            String videoUrl) {
    }

    public record EpisodeView(Long id, Long dramaId, Integer episodeNo, String title,
                              Integer duration, String videoUrl, Long playCount, String durationText) {
        public static EpisodeView from(Episode e) {
            int sec = e.getDuration() == null ? 0 : e.getDuration();
            String text = String.format("%02d:%02d", sec / 60, sec % 60);
            return new EpisodeView(e.getId(), e.getDramaId(), e.getEpisodeNo(), e.getTitle(),
                    e.getDuration(), e.getVideoUrl(), e.getPlayCount(), text);
        }
    }
}
