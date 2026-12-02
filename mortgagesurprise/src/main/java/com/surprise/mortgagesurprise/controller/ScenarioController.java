package com.surprise.mortgagesurprise.controller;

import com.surprise.mortgagesurprise.dto.scenario.CompareScenariosRequest;
import com.surprise.mortgagesurprise.dto.scenario.SaveScenarioRequest;
import com.surprise.mortgagesurprise.dto.scenario.ScenarioComparisonResponse;
import com.surprise.mortgagesurprise.dto.scenario.ScenarioResponse;
import com.surprise.mortgagesurprise.security.CustomUserDetails;
import com.surprise.mortgagesurprise.service.ScenarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/scenarios")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
public class ScenarioController {

    private final ScenarioService scenarioService;

    @PostMapping
    public ResponseEntity<ScenarioResponse> saveScenario(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody SaveScenarioRequest request
    ) {
        ScenarioResponse response = scenarioService.saveScenario(requireUser(userDetails).getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ScenarioResponse>> getUserScenarios(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ResponseEntity.ok(scenarioService.getUserScenarios(requireUser(userDetails).getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScenarioResponse> getScenarioById(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(scenarioService.getScenarioById(requireUser(userDetails).getId(), id));
    }

    @PostMapping("/compare")
    public ResponseEntity<ScenarioComparisonResponse> compareScenarios(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CompareScenariosRequest request
    ) {
        return ResponseEntity.ok(scenarioService.compareScenarios(requireUser(userDetails).getId(), request.scenarioIds()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteScenario(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID id
    ) {
        scenarioService.deleteScenario(requireUser(userDetails).getId(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/export-pdf")
    public ResponseEntity<Map<String, String>> exportScenarioPdf(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID id
    ) {
        var user = requireUser(userDetails);
        scenarioService.requestPdfExport(user.getId(), user.getUsername(), id);
        return ResponseEntity.accepted().body(Map.of(
                "status", "PROCESSING",
                "message", "Payment schedule PDF export initiated. An email notification will be sent to your mailbox."
        ));
    }

    private CustomUserDetails requireUser(CustomUserDetails userDetails) {
        if (userDetails == null) {
            throw new AccessDeniedException("Authentication is required");
        }
        return userDetails;
    }
}
