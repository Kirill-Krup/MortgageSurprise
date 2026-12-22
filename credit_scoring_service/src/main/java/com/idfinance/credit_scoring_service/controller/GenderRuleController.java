package com.idfinance.credit_scoring_service.controller;

import com.idfinance.credit_scoring_service.facade.GenderRuleFacade;
import com.idfinance.credit_scoring_service.domain.rule_set.GenderRuleSet;
import com.idfinance.credit_scoring_service.dto.GenderRuleRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/rules/gender-rules")
public class GenderRuleController {

    private final GenderRuleFacade genderRuleFacade;

    @GetMapping
    public ResponseEntity<Set<GenderRuleSet>> findAll() {
        return ResponseEntity.ok(genderRuleFacade.findAll());
    }

    @PostMapping
    public ResponseEntity<GenderRuleSet> save(@Valid @RequestBody GenderRuleRequest genderRuleRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(genderRuleFacade.save(genderRuleRequest));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GenderRuleSet> update(@Valid @RequestBody GenderRuleRequest genderRuleRequest,
                                                @PathVariable Integer id) {
        return ResponseEntity.ok(genderRuleFacade.update(genderRuleRequest, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        genderRuleFacade.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}