package com.durgesh.experiment.ab_experiment_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Spring Boot configuration properties for experiments.
 * Binds directly to YAML properties under the root level.
 */
@Component
@ConfigurationProperties
public class ExperimentsConfigProperties {

    /**
     * Map of experiment name to experiment definition.
     * Bound directly from the experiments section in application.yml.
     */
    private Map<String, ExperimentDefinition> experiments = new HashMap<>();

    public Map<String, ExperimentDefinition> getExperiments() {
        return experiments;
    }

    public void setExperiments(Map<String, ExperimentDefinition> experiments) {
        if (experiments != null) {
            this.experiments = new HashMap<>(experiments);
        }
    }

    /**
     * Gets the experiments as a flat map.
     */
    public Map<String, ExperimentDefinition> asMap() {
        return new HashMap<>(experiments);
    }
}
