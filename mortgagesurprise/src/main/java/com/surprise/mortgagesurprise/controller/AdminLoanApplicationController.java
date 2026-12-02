package com.surprise.mortgagesurprise.controller;

import com.surprise.mortgagesurprise.dto.admin.AdminLoanApplicationDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/loan-applications")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class AdminLoanApplicationController {

    /**
     * Возвращает список заявок на микрозаймы для скоринга и одобрения администратором.
     * Заглушка, возвращающая пустой список, пока коллега завершает скоринг-сервис.
     */
    @GetMapping
    public ResponseEntity<List<AdminLoanApplicationDto>> getLoanApplications() {
        log.debug("GET /api/v1/admin/loan-applications - stub returning empty list");
        return ResponseEntity.ok(Collections.emptyList());
    }

    /**
     * Одобрение заявки на микрозайм администратором (при скоринге > 0.5).
     */
    @PostMapping("/{id}/approve")
    public ResponseEntity<Map<String, Object>> approveApplication(@PathVariable String id) {
        log.warn("Admin approve loan application {} called on unimplemented endpoint", id);
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body(Map.of(
                "success", false,
                "applicationId", id,
                "message", "Loan application approval persistence is not implemented yet"
        ));
    }

    /**
     * Отклонение заявки на микрозайм администратором.
     */
    @PostMapping("/{id}/reject")
    public ResponseEntity<Map<String, Object>> rejectApplication(
            @PathVariable String id,
            @RequestBody(required = false) Map<String, String> body
    ) {
        log.warn("Admin reject loan application {} called on unimplemented endpoint", id);
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body(Map.of(
                "success", false,
                "applicationId", id,
                "message", "Loan application rejection persistence is not implemented yet"
        ));
    }
}
