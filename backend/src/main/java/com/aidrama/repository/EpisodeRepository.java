package com.aidrama.repository;

import com.aidrama.entity.Episode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EpisodeRepository extends JpaRepository<Episode, Long> {

    List<Episode> findByDramaIdOrderByEpisodeNoAsc(Long dramaId);

    long countByDramaId(Long dramaId);

    long countByDramaIdIn(Collection<Long> dramaIds);

    boolean existsByDramaIdAndEpisodeNo(Long dramaId, Integer episodeNo);

    boolean existsByDramaIdAndEpisodeNoAndIdNot(Long dramaId, Integer episodeNo, Long id);

    Optional<Episode> findFirstByDramaIdOrderByEpisodeNoDesc(Long dramaId);

    void deleteByDramaId(Long dramaId);

    @Query("select coalesce(sum(e.playCount), 0) from Episode e where e.dramaId in :dramaIds")
    long sumPlayCountByDramaIds(@Param("dramaIds") Collection<Long> dramaIds);
}
