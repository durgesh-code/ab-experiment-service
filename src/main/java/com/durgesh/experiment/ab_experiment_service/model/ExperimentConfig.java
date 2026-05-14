package com.durgesh.experiment.ab_experiment_service.model;

import java.util.Map;

/**
 * Represents the configuration for a single experiment variant.
 */
public final class ExperimentConfig {

    private final String experiment;
    private final String userId;
    private final String variant;
    private final Map<String, Object> config;

    public ExperimentConfig(String experiment, String userId, String variant, Map<String, Object> config) {
        this.experiment = experiment;
        this.userId = userId;
        this.variant = variant;
        this.config = Map.copyOf(config); // immutable copy
    }

    public String getExperiment() {
        return experiment;
    }

    public String getUserId() {
        return userId;
    }

    public String getVariant() {
        return variant;
    }

    public Map<String, Object> getConfig() {
        return config;
    }
}