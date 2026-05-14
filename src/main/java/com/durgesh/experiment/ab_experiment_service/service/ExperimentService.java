package com.durgesh.experiment.ab_experiment_service.service;

import com.durgesh.experiment.ab_experiment_service.config.ExperimentConfigLoader;
import com.durgesh.experiment.ab_experiment_service.config.ExperimentDefinition;
import com.durgesh.experiment.ab_experiment_service.model.ExperimentConfig;
import com.durgesh.experiment.ab_experiment_service.resolver.BucketResolver;
import com.durgesh.experiment.ab_experiment_service.resolver.VariantResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Core service that orchestrates deterministic experiment assignment.
 * <p>
 * Flow:
 * 1. Validate the experiment exists in configuration
 * 2. Compute a deterministic bucket from userId + experimentName
 * 3. Resolve the bucket to a specific variant
 * 4. Return the variant's configuration
 * </p>
 */
@Service
public class ExperimentService {

    private static final Logger log = LoggerFactory.getLogger(ExperimentService.class);

    private static final String DEFAULT_EXPERIMENT = "homepage-redesign";

    private final ExperimentConfigLoader configLoader;

    public ExperimentService(ExperimentConfigLoader configLoader) {
        this.configLoader = configLoader;
    }

    /**
     * Assigns a user to an experiment variant deterministically.
     *
     * @param userId         the unique user identifier (required, non-empty)
     * @param experimentName the experiment name (defaults to "homepage-redesign")
     * @return an ExperimentConfig containing the assignment result
     * @throws IllegalArgumentException if the experiment is not found
     */
    public ExperimentConfig assignVariant(String userId, String experimentName) {
        if (experimentName == null || experimentName.isBlank()) {
            experimentName = DEFAULT_EXPERIMENT;
        }

        Map<String, ExperimentDefinition> experiments = configLoader.getExperiments();
        ExperimentDefinition experimentDef = experiments.get(experimentName);

        if (experimentDef == null) {
            throw new IllegalArgumentException(
                    "Experiment '" + experimentName + "' not found. Available: " + experiments.keySet());
        }

        // Step 1: Deterministic bucket assignment
        int bucket = BucketResolver.resolveBucket(userId, experimentName);

        // Step 2: Resolve bucket to variant
        String variant = VariantResolver.resolveVariant(bucket, experimentDef);

        // Step 3: Retrieve variant configuration
        ExperimentDefinition.VariantConfig variantConfig = experimentDef.getVariants().get(variant);

        log.info("Assignment complete: userId={}, experiment={}, bucket={}, variant={}",
                userId, experimentName, bucket, variant);

        return new ExperimentConfig(
                experimentName,
                userId,
                variant,
                variantConfig.getConfig());
    }
}