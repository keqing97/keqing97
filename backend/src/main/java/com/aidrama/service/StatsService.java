package com.aidrama.service;

import com.aidrama.common.Constants;
import com.aidrama.dto.StatsDtos.CategoryStat;
import com.aidrama.dto.StatsDtos.Overview;
import com.aidrama.dto.StatsDtos.TopDrama;
import com.aidrama.dto.StatsDtos.TrendPoint;
import com.aidrama.entity.Drama;
import com.aidrama.entity.DramaStatus;
import com.aidrama.repository.DramaRepository;
import com.aidrama.repository.EpisodeRepository;
import com.aidrama.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class StatsService {

    private final DramaRepository dramaRepository;
    private final EpisodeRepository episodeRepository;
    private final UserRepository userRepository;

    public StatsService(DramaRepository dramaRepository, EpisodeRepository episodeRepository,
                        UserRepository userRepository) {
        this.dramaRepository = dramaRepository;
        this.episodeRepository = episodeRepository;
        this.userRepository = userRepository;
    }

    public Overview overview() {
        List<Long> approvedIds = dramaRepository.findAll().stream()
                .filter(d -> d.getStatus() == DramaStatus.APPROVED)
                .map(Drama::getId)
                .toList();
        long episodeCount = approvedIds.isEmpty() ? 0 : episodeRepository.countByDramaIdIn(approvedIds);
        long totalPlay = dramaRepository.sumPlayCountByStatus(DramaStatus.APPROVED);
        long categoryCount = dramaRepository.countByCategory(DramaStatus.APPROVED).size();
        return new Overview(
                dramaRepository.countByStatus(DramaStatus.APPROVED),
                episodeCount,
                totalPlay,
                userRepository.count(),
                dramaRepository.countByStatus(DramaStatus.PENDING),
                categoryCount);
    }

    public List<CategoryStat> categoryStats() {
        return dramaRepository.countByCategory(DramaStatus.APPROVED).stream()
                .map(item -> new CategoryStat(item.getCategory(), item.getTotal()))
                .toList();
    }

    public List<TopDrama> topDramas(int limit) {
        int safe = Math.min(Math.max(limit, 1), 20);
        return dramaRepository.findTop10ByStatusOrderByPlayCountDesc(DramaStatus.APPROVED).stream()
                .limit(safe)
                .map(d -> new TopDrama(d.getId(), d.getTitle(), d.getCoverUrl(), d.getCategory(),
                        d.getPlayCount(), d.getStatus().name()))
                .toList();
    }

    public List<TrendPoint> trend(int days) {
        int safeDays = Math.min(Math.max(days, 1), 30);
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(safeDays - 1);
        LocalDateTime from = startDate.atStartOfDay();

        Map<String, Long> counts = new LinkedHashMap<>();
        for (int i = 0; i < safeDays; i++) {
            counts.put(startDate.plusDays(i).toString(), 0L);
        }
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;
        for (Drama drama : dramaRepository.findByStatusCreatedAfter(DramaStatus.APPROVED, from)) {
            String key = drama.getCreatedAt().toLocalDate().format(formatter);
            if (counts.containsKey(key)) {
                counts.put(key, counts.get(key) + 1);
            }
        }
        List<TrendPoint> result = new ArrayList<>();
        counts.forEach((date, count) -> result.add(new TrendPoint(date, count)));
        result.sort(Comparator.comparing(TrendPoint::date));
        return result;
    }
}
