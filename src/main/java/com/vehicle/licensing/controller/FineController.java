package com.vehicle.licensing.controller;

import com.vehicle.licensing.dto.fineDto.FineRequest;
import com.vehicle.licensing.dto.fineDto.FineResponse;
import com.vehicle.licensing.model.Fine;
import com.vehicle.licensing.model.User;
import com.vehicle.licensing.service.FineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/fines")
@RequiredArgsConstructor
public class FineController {

    private final FineService fineService;

    // Admin: issue a manual fine
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FineResponse> createFine(@Valid @RequestBody FineRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fineService.createFine(request));
    }

    // Owner or admin: all fines of an owner. GET /fines/3  or  GET /fines/3?status=PENDING
    @GetMapping("/{ownerId}")
    public ResponseEntity<List<FineResponse>> getFinesByOwner(@PathVariable Long ownerId,
                                                              @RequestParam(required = false) Fine.FineStatus status,
                                                              @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(fineService.getFinesByOwner(ownerId, status, currentUser));
    }

    // Admin: mark a fine as paid
    @PostMapping("/pay/{fineId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FineResponse> payFine(@PathVariable Long fineId,
                                                @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(fineService.payFine(fineId, currentUser));
    }
}
