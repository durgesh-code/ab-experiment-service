package com.durgesh.experiment.ab_experiment_service.controller;

import com.durgesh.experiment.ab_experiment_service.model.ExperimentConfig;
import com.durgesh.experiment.ab_experiment_service.service.ExperimentService;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for the A/B experiment assignment endpoint.
 * <p>
 * Endpoint: GET /experiment?user_id={userId}&experiment={experimentName}
 * </p>
 */
@RestController
@RequestMapping("/experiment")
@Validated
public class ExperimentController {

    private static final Logger log = LoggerFactory.getLogger(ExperimentController.class);

    private final ExperimentService experimentService;

    public ExperimentController(ExperimentService experimentService) {
        this.experimentService = experimentService;
    }

    /**
     * Assigns a user to an experiment variant deterministically.
     *
     * @param userId         the unique user identifier (required)
     * @param experimentName the experiment name (optional, defaults to
     *                       "homepage-redesign")
     * @return 200 OK with the experiment assignment, or 400 if user_id is missing
     */
    @GetMapping
    public ResponseEntity<ExperimentConfig> getExperiment(
            @RequestParam("user_id") @NotBlank(message = "user_id is required") String userId,

            @RequestParam(value = "experiment", required = false, defaultValue = "homepage-redesign") String experimentName) {

        log.info("Incoming request: user_id={}, experiment={}", userId, experimentName);

        ExperimentConfig result = experimentService.assignVariant(userId, experimentName);

        log.info("Returning: experiment={}, user_id={}, variant={}",
                result.getExperiment(), result.getUserId(), result.getVariant());

        return ResponseEntity.ok(result);
    }
}