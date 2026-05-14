package com.durgesh.experiment.ab_experiment_service.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads experiment definitions from application.yml at startup.
 * <p>
 * Retrieves experiments loaded by Spring Boot's ConfigurationProperties
 * and provides immutable access to experiment definitions at runtime.
 * </p>
 */
@Component
public class ExperimentConfigLoader {

    private static final Logger log = LoggerFactory.getLogger(ExperimentConfigLoader.class);

    private final ExperimentsConfigProperties configProperties;
    private Map<String, ExperimentDefinition> experiments;

    public ExperimentConfigLoader(ExperimentsConfigProperties configProperties) {
        this.configProperties = configProperties;
        this.experiments = new HashMap<>(configProperties.asMap());
    }

    /**
     * Returns an unmodifiable map of all loaded experiment definitions.
     */
    public Map<String, ExperimentDefinition> getExperiments() {
        return Collections.unmodifiableMap(experiments);
    }

    @PostConstruct
    public void logLoadedExperiments() {
        if (experiments.isEmpty()) {
            log.warn("No experiments loaded from configuration!");
        } else {
            log.info("Loaded {} experiment(s): {}", experiments.size(), experiments.keySet());
            experiments.forEach((name, def) -> {
                if (def != null && def.getVariants() != null) {
                    log.info("  Experiment '{}' has {} variant(s): {}",
                            name, def.getVariants().size(), def.getVariants().keySet());
                }
            });
        }
    }
}