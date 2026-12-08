package ru.blagguide.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.blagguide.backend.dto.RouteBuildRequest;
import ru.blagguide.backend.dto.RouteBuildResponse;
import ru.blagguide.backend.service.OpenRouteServiceClient;
import ru.blagguide.backend.service.OpenRouteServiceClient.RouteProxyException;
import ru.blagguide.backend.service.RateLimiterService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/routes")
public class RouteController {

    private final OpenRouteServiceClient orsClient;
    private final RateLimiterService rateLimiterService;
    private final int maxWaypoints;

    public RouteController(
            OpenRouteServiceClient orsClient,
            RateLimiterService rateLimiterService,
            @Value("${ors.max-waypoints:20}") int maxWaypoints
    ) {
        this.orsClient = orsClient;
        this.rateLimiterService = rateLimiterService;
        this.maxWaypoints = maxWaypoints;
    }

    @PostMapping
    public ResponseEntity<?> buildRoute(
            @RequestBody(required = false) RouteBuildRequest request,
            HttpServletRequest servletRequest
    ) {
        String clientIp = extractClientIp(servletRequest);
        if (!rateLimiterService.tryAcquire(clientIp)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("error", "Слишком много запросов на построение маршрута, подождите минуту"));
        }

        if (request == null || request.coordinates() == null || request.coordinates().size() < 2) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Укажите минимум 2 точки в формате coordinates: [[lon, lat], ...]"));
        }

        List<List<Double>> coords = request.coordinates();
        if (coords.size() > maxWaypoints) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Слишком много точек маршрута (максимум " + maxWaypoints + ")"));
        }

        for (List<Double> point : coords) {
            if (point == null || point.size() != 2 || point.get(0) == null || point.get(1) == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Каждая точка должна содержать ровно 2 числа: [долгота, широта]"));
            }
            double lon = point.get(0);
            double lat = point.get(1);
            if (!Double.isFinite(lon) || !Double.isFinite(lat) || lon < -180 || lon > 180 || lat < -90 || lat > 90) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Координаты вне допустимого диапазона: [долгота -180..180, широта -90..90]"));
            }
        }

        try {
            RouteBuildResponse response = orsClient.buildFootWalkingRoute(coords);
            return ResponseEntity.ok(response);
        } catch (RouteProxyException ex) {
            return ResponseEntity.status(ex.getStatus())
                    .body(Map.of("error", ex.getMessage()));
        }
    }

    private String extractClientIp(HttpServletRequest request) {
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
