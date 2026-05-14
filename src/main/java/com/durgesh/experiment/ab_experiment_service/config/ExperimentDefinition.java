package com.durgesh.experiment.ab_experiment_service.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

/**
 * Represents the configuration definition for a single experiment.
 * <p>
 * Loaded from application.yml at startup. Each experiment defines
 * a set of variants, where each variant has a bucket range [start, end]
 * and a map of configuration properties.
 * </p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExperimentDefinition {

    private String name;
    private String description;
    private Map<String, VariantConfig> variants;

    public ExperimentDefinition() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Map<String, VariantConfig> getVariants() {
        return variants;
    }

    public void setVariants(Map<String, VariantConfig> variants) {
        this.variants = variants;
    }

    /**
     * Represents a single variant within an experiment.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class VariantConfig {

        private int start;
        private int end;
        private Map<String, Object> config;

        public VariantConfig() {
        }

        public int getStart() {
            return start;
        }

        public void setStart(int start) {
            this.start = start;
        }

        public int getEnd() {
            return end;
        }

        public void setEnd(int end) {
            this.end = end;
        }

        public Map<String, Object> getConfig() {
            return config;
        }

        public void setConfig(Map<String, Object> config) {
            this.config = config;
        }
    }
}