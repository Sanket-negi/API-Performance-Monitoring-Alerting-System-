package org.example.api.service;

import org.example.api.model.ApiMetrics;
import org.example.api.model.ApiMetrics;
import org.example.api.repository.ApiMetricsRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ApiMetricsService {

    private final ApiMetricsRepository repository;

    public ApiMetricsService(ApiMetricsRepository repository) {
        this.repository = repository;
    }

    public Map<String, Object> getInsightsLastHour() {
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        List<ApiMetrics> lastHourMetrics = repository.findByTimestampAfter(oneHourAgo);

        double avgLatency = lastHourMetrics.stream()
                .mapToInt(ApiMetrics::getLatencyMs)
                .average()
                .orElse(0);

        long errorCount = lastHourMetrics.stream()
                .filter(m -> m.getStatusCode() >= 400)
                .count();

        return Map.of(
                "avgLatencyMs", avgLatency,
                "errorCount", errorCount,
                "metricsCount", lastHourMetrics.size()
        );
    }
}
