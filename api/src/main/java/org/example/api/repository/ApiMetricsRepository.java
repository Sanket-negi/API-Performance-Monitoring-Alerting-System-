package org.example.api.repository;

import org.example.api.model.ApiMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface ApiMetricsRepository extends JpaRepository<ApiMetrics, Long> {

    @Query("SELECT m FROM ApiMetrics m ORDER BY m.id DESC LIMIT 10")
    List<ApiMetrics> findLatest();
    List<ApiMetrics> findByTimestampAfter(LocalDateTime time);
    List<ApiMetrics> findByApiNameOrderByIdDesc(String apiName);
}
