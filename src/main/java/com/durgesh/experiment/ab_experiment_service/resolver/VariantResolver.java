package com.durgesh.experiment.ab_experiment_service.resolver;

import com.durgesh.experiment.ab_experiment_service.config.ExperimentDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Optional;

/**
 * Resolves a bucket (0-99) to a specific experiment variant.
 * <p>
 * Each variant defines a start and end bucket range.
 * The resolver finds which variant's range contains the given bucket.
 * </p>
 */
public final class VariantResolver {

    private static final Logger log = LoggerFactory.getLogger(VariantResolver.class);

    private VariantResolver() {
        // utility class
    }

    /**
     * Resolves the variant name for a given bucket within an experiment definition.
     *
     * @param bucket               the bucket value (0-99)
     * @param experimentDefinition the experiment definition containing variant
     *                             ranges
     * @return the name of the matching variant
     * @throws IllegalStateException if no variant matches the bucket
     */
    public static String resolveVariant(int bucket, ExperimentDefinition experimentDefinition) {
        Map<String, ExperimentDefinition.VariantConfig> variants = experimentDefinition.getVariants();

        for (Map.Entry<String, ExperimentDefinition.VariantConfig> entry : variants.entrySet()) {
            String variantName = entry.getKey();
            ExperimentDefinition.VariantConfig variantConfig = entry.getValue();

            if (bucket >= variantConfig.getStart() && bucket <= variantConfig.getEnd()) {
                log.info("bucket={} matched variant={}", bucket, variantName);
                return variantName;
            }
        }

        throw new IllegalStateException(
                String.format("No variant found for bucket=%d in experiment=%s",
                        bucket, experimentDefinition.getName()));
    }
}