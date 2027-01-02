package com.honeycloud.controlplane.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class DigitalOceanService {

    private final RestClient restClient;

    public DigitalOceanService(
            @Value("${digitalocean.api.token:}") String apiToken) {
        this.restClient = RestClient.builder()
                .baseUrl("https://digitalocean.com")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiToken)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @SuppressWarnings("unchecked")
    public Long createDroplet(String name, String planCode) {
        String doSlug = mapToDoSlug(planCode);
        Map<String, Object> body = Map.of(
                "name", name.replaceAll("[^a-zA-Z0-9-]", "-"),
                "region", "blr1", // Bengaluru datacenter
                "size", doSlug,
                "image", "ubuntu-24-04-x64",
                "tags", List.of("honey-cloud")
        );

        Map<String, Object> response = restClient.post()
                .uri("/droplets")
                .body(body)
                .retrieve()
                .body(Map.class);

        Map<String, Object> droplet = (Map<String, Object>) response.get("droplet");
        return ((Number) droplet.get("id")).longValue();
    }

    @SuppressWarnings("unchecked")
    public String fetchPublicIpv4(Long dropletId) {
        if (dropletId == null) return null;
        Map<String, Object> response = restClient.get()
                .uri("/droplets/{id}", dropletId)
                .retrieve()
                .body(Map.class);

        Map<String, Object> droplet = (Map<String, Object>) response.get("droplet");
        Map<String, Object> networks = (Map<String, Object>) droplet.get("networks");
        List<Map<String, Object>> v4List = (List<Map<String, Object>>) networks.get("v4");

        if (v4List != null) {
            for (Map<String, Object> net : v4List) {
                if ("public".equals(net.get("type"))) {
                    return (String) net.get("ip_address");
                }
            }
        }
        return null;
    }

    public void destroyDroplet(Long dropletId) {
        if (dropletId == null) return;
        restClient.delete()
                .uri("/droplets/{id}", dropletId)
                .retrieve()
                .toBodilessEntity();
    }

    private String mapToDoSlug(String planCode) {
        if (planCode == null) return "s-1vcpu-512mb-10gb";
        return switch (planCode.toLowerCase()) {
            case "hc.micro", "t3.micro" -> "s-1vcpu-1gb";
            case "hc.small", "t3.small" -> "s-1vcpu-2gb";
            default -> "s-1vcpu-512mb-10gb";
        };
    }
}
