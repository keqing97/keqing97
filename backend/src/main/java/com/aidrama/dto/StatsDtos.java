package com.aidrama.dto;

public final class StatsDtos {

    private StatsDtos() {
    }

    public record Overview(long dramaCount, long episodeCount, long totalPlayCount,
                           long userCount, long pendingCount, long categoryCount) {
    }

    public record CategoryStat(String category, long total) {
    }

    public record TopDrama(Long id, String title, String coverUrl, String category,
                           long playCount, String status) {
    }

    public record TrendPoint(String date, long count) {
    }
}
