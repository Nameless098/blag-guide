package ru.blagguide.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import ru.blagguide.backend.dto.RouteBuildResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OpenRouteServiceClient {

    private static final Logger log = LoggerFactory.getLogger(OpenRouteServiceClient.class);

    private final RestClient restClient;
    private final String apiKey;

    public OpenRouteServiceClient(
            @Value("${ors.base-url:https://api.heigit.org/openrouteservice}") String baseUrl,
            @Value("${ors.api-key:}") String apiKey,
            @Value("${ors.connect-timeout-ms:5000}") int connectTimeoutMs,
            @Value("${ors.read-timeout-ms:10000}") int readTimeoutMs
    ) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeoutMs);
        requestFactory.setReadTimeout(readTimeoutMs);

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
        this.apiKey = apiKey != null ? apiKey.trim() : "";
    }

    public RouteBuildResponse buildFootWalkingRoute(List<List<Double>> coordinates) {
        if (apiKey.isEmpty()) {
            log.warn("OpenRouteService API key is not configured");
            throw new RouteProxyException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Сервис построения маршрутов не настроен (отсутствует ключ OpenRouteService)"
            );
        }

        try {
            JsonNode root = restClient.post()
                    .uri("/v2/directions/foot-walking/geojson")
                    .header("Authorization", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON, MediaType.valueOf("application/geo+json"))
                    .body(Map.of("coordinates", coordinates))
                    .retrieve()
                    .body(JsonNode.class);

            if (root == null || !root.has("features") || root.get("features").isEmpty()) {
                throw new RouteProxyException(
                        HttpStatus.BAD_GATEWAY,
                        "Внешний сервис маршрутизации вернул пустой ответ"
                );
            }

            JsonNode feature = root.get("features").get(0);
            JsonNode summary = feature.path("properties").path("summary");
            double distanceMeters = summary.path("distance").asDouble(-1);
            double durationSeconds = summary.path("duration").asDouble(-1);

            JsonNode coordsNode = feature.path("geometry").path("coordinates");
            if (!coordsNode.isArray() || coordsNode.isEmpty() || distanceMeters < 0 || durationSeconds < 0) {
                throw new RouteProxyException(
                        HttpStatus.BAD_GATEWAY,
                        "Не удалось разобрать геометрию маршрута от внешнего сервиса"
                );
            }

            List<List<Double>> geometry = new ArrayList<>(coordsNode.size());
            for (JsonNode pointNode : coordsNode) {
                if (pointNode.isArray() && pointNode.size() >= 2) {
                    geometry.add(List.of(pointNode.get(0).asDouble(), pointNode.get(1).asDouble()));
                }
            }

            return new RouteBuildResponse(
                    Math.round(distanceMeters * 10.0) / 10.0,
                    Math.round(durationSeconds * 10.0) / 10.0,
                    geometry
            );
        } catch (RouteProxyException ex) {
            throw ex;
        } catch (RestClientResponseException ex) {
            int code = ex.getStatusCode().value();
            log.warn("OpenRouteService returned HTTP {}", code);
            if (code == 400 || code == 404) {
                throw new RouteProxyException(
                        HttpStatus.BAD_REQUEST,
                        "Не удалось построить пешеходный маршрут по указанным точкам"
                );
            }
            if (code == 429) {
                throw new RouteProxyException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Превышен лимит запросов к сервису маршрутизации, попробуйте чуть позже"
                );
            }
            throw new RouteProxyException(
                    HttpStatus.BAD_GATEWAY,
                    "Ошибка внешнего сервиса маршрутизации"
            );
        } catch (ResourceAccessException ex) {
            log.warn("OpenRouteService timeout or connection error: {}", ex.getMessage());
            throw new RouteProxyException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Сервис маршрутизации временно недоступен (тайм-аут или сбой сети)"
            );
        }
    }

    public static class RouteProxyException extends RuntimeException {
        private final HttpStatus status;

        public RouteProxyException(HttpStatus status, String message) {
            super(message);
            this.status = status;
        }

        public HttpStatus getStatus() {
            return status;
        }
    }
}
