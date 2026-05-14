package com.durgesh.experiment.ab_experiment_service.hashing;

import com.google.common.hash.Hashing;
import java.nio.charset.StandardCharsets;

/**
 * Deterministic hashing service using MurmurHash3.
 * <p>
 * MurmurHash3 provides stable, uniform distribution across buckets
 * and produces identical results across JVM restarts, platform changes,
 * and Docker container restarts.
 * </p>
 */
public final class HashingService {

    private HashingService() {
        // utility class
    }

    /**
     * Hashes the input string using MurmurHash3 (32-bit fixed hash).
     *
     * @param input the string to hash
     * @return a deterministic 32-bit integer hash value
     */
    public static int hash(String input) {
        return Hashing.murmur3_32_fixed()
                .hashString(input, StandardCharsets.UTF_8)
                .asInt();
    }
}