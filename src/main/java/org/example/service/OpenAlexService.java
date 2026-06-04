package org.example.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Service
public class OpenAlexService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String BASE_URL = "https://api.openalex.org/works";

    // Solo trabajos de Ingeniería (fields/22) y Ciencia de Materiales (fields/25)
    private final String FIELD_FILTER = "primary_topic.field.id:fields/25|fields/22";

    public Map<String, Object> buscarPapers(String query) {

        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL)
                .queryParam("search", query)
                .queryParam("filter", FIELD_FILTER)
                .queryParam("per_page", 10)
                .toUriString();

        return restTemplate.getForObject(url, Map.class);
    }
}

