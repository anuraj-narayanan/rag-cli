package com.example.ragcli.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class OllamaEmbeddingResponse {
    private String model;
    @JsonProperty("created_at")
    private String createdAt;
    private List<Double> embedding;

    public OllamaEmbeddingResponse() {}

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public List<Double> getEmbedding() {
        return embedding;
    }

    public void setEmbedding(List<Double> embedding) {
        this.embedding = embedding;
    }
}
