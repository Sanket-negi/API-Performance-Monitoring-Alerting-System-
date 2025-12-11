package org.example.api.controller;

import org.example.api.model.ApiMetrics;
import org.example.api.repository.ApiMetricsRepository;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/metrics")
public class MetricsController {

    private final ApiMetricsRepository repo;

    public MetricsController(ApiMetricsRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/latest")
    public List<ApiMetrics> getLatest() {
        return repo.findLatest();
    }

    @GetMapping("/api/{name}")
    public List<ApiMetrics> getByApi(@PathVariable String name) {
        return repo.findByApiNameOrderByIdDesc(name);
    }

    @GetMapping("/summary")
    public Map<String, Object> getSummary() {
        List<ApiMetrics> all = repo.findAll();

        Map<String, Object> summary = new HashMap<>();

        Map<String, List<ApiMetrics>> perApi = new HashMap<>();
        for (ApiMetrics m : all) {
            perApi.computeIfAbsent(m.getApiName(), k -> new ArrayList<>()).add(m);
        }

        for (String api : perApi.keySet()) {
            List<ApiMetrics> list = perApi.get(api);

            double avgLatency = list.stream().mapToInt(ApiMetrics::getLatencyMs).average().orElse(0);
            long errorCount = list.stream().filter(x -> x.getStatusCode() == 0).count();

            summary.put(api, Map.of(
                    "avgLatency", avgLatency,
                    "errorCount", errorCount
            ));
        }

        return summary;
    }
}
