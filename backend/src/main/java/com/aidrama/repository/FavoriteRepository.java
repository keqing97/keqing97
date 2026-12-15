package com.aidrama.repository;

import com.aidrama.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    List<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Favorite> findByUserIdAndDramaId(Long userId, Long dramaId);

    boolean existsByUserIdAndDramaId(Long userId, Long dramaId);

    long countByDramaId(Long dramaId);

    void deleteByUserIdAndDramaId(Long userId, Long dramaId);

    void deleteByDramaId(Long dramaId);
}
