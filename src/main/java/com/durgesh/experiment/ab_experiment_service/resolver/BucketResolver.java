package com.durgesh.experiment.ab_experiment_service.resolver;

import com.durgesh.experiment.ab_experiment_service.hashing.HashingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Resolves a user ID and experiment name to a deterministic bucket (0-99).
 * <p>
 * The bucket is computed by:
 * 1. Concatenating userId + experimentName
 * 2. Hashing the combined string using MurmurHash3
 * 3. Taking abs(hash % 100) to get a value in [0, 99]
 * </p>
 * <p>
 * This guarantees the same user always lands in the same bucket
 * for the same experiment, across restarts and across requests.
 * </p>
 */
public final class BucketResolver {

    private static final Logger log = LoggerFactory.getLogger(BucketResolver.class);
    private static final int TOTAL_BUCKETS = 100;

    private BucketResolver() {
        // utility class
    }

    /**
     * Resolves the bucket for a given user and experiment.
     *
     * @param userId         the user identifier
     * @param experimentName the experiment name
     * @return an integer bucket in the range [0, 99]
     */
    public static int resolveBucket(String userId, String experimentName) {
        String combined = userId + experimentName;
        int hash = HashingService.hash(combined);
        // Math.abs of Integer.MIN_VALUE returns Integer.MIN_VALUE (overflow),
        // so we handle that edge case explicitly.
        int bucket = Math.abs(hash % TOTAL_BUCKETS);
        if (bucket < 0) {
            bucket = 0; // fallback for the extremely rare overflow case
        }

        log.info("userId={}, experiment={}, combined={}, hash={}, bucket={}",
                userId, experimentName, combined, hash, bucket);

        return bucket;
    }
}