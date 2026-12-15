package com.aidrama.repository;

import com.aidrama.entity.Drama;
import com.aidrama.entity.DramaStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface DramaRepository extends JpaRepository<Drama, Long>, JpaSpecificationExecutor<Drama> {

    long countByStatus(DramaStatus status);

    @Query("select coalesce(sum(d.playCount), 0) from Drama d where d.status = :status")
    long sumPlayCountByStatus(@Param("status") DramaStatus status);

    @Query("select d.category as category, count(d) as total from Drama d where d.status = :status group by d.category order by count(d) desc")
    List<CategoryCount> countByCategory(@Param("status") DramaStatus status);

    List<Drama> findTop10ByStatusOrderByPlayCountDesc(DramaStatus status);

    @Query("select d from Drama d where d.status = :status and d.createdAt >= :from order by d.createdAt asc")
    List<Drama> findByStatusCreatedAfter(@Param("status") DramaStatus status, @Param("from") LocalDateTime from);

    interface CategoryCount {
        String getCategory();

        long getTotal();
    }
}
