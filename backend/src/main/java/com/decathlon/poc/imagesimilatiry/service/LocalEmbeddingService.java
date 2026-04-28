package com.decathlon.poc.imagesimilatiry.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class LocalEmbeddingService {

    private static final String EMBEDDING_API_URL = "http://localhost:8000";
    private final RestTemplate restTemplate = new RestTemplate();

    public record RerankRequest(String input_image, List<String> candidate_images, int limit) {}
    public record RerankScore(int index, float score) {}

    public float[] getEmbedding(String base64Image) {
        String url = EMBEDDING_API_URL + "/embed";
        Map<String, String> request = Map.of("image_base64", base64Image);
        Map<String, List<Double>> response = restTemplate.postForObject(url, request, Map.class);

        List<Double> list = response.get("embedding");
        float[] vector = new float[list.size()];
        for (int i = 0; i < list.size(); i++) {
            vector[i] = list.get(i).floatValue();
        }

        return vector;
    }

    public List<float[]> getBatchEmbeddings(List<String> base64List) {
        String url = EMBEDDING_API_URL + "/embed-batch";
        Map<String, List<String>> request = Map.of("images_base64", base64List);
        Map<String, List<List<Double>>> response = restTemplate.postForObject(url, request, Map.class);

        List<List<Double>> listOfLists = response.get("embeddings");
        List<float[]> vectorBatch = new ArrayList<>();
        listOfLists.forEach(list -> {
            float[] vector = new float[list.size()];
            for (int i = 0; i < list.size(); i++) {
                vector[i] = list.get(i).floatValue();
            }
            vectorBatch.add(vector);
        });

        return vectorBatch;
    }

    public List<RerankScore> rerank(RerankRequest request) {
        String url = EMBEDDING_API_URL + "/rerank";
        RerankScore[] responseArray = restTemplate.postForObject(url, request, RerankScore[].class);
        return responseArray != null ? List.of(responseArray) : List.of();
    }
}
