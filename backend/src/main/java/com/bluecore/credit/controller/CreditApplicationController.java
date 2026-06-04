package com.bluecore.credit.controller;

import com.bluecore.credit.dto.ApiResponse;
import com.bluecore.credit.dto.ChangeStatusRequest;
import com.bluecore.credit.dto.CreateCreditRequest;
import com.bluecore.credit.dto.CreditResponse;
import com.bluecore.credit.model.CreditStatus;
import com.bluecore.credit.service.CreditApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/solicitudes")
public class CreditApplicationController {

    private final CreditApplicationService service;

    public CreditApplicationController(CreditApplicationService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('USUARIO')")
    public ResponseEntity<ApiResponse<CreditResponse>> create(@Valid @RequestBody CreateCreditRequest request,
                                                              Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.exito(service.create(request, principal.getName())));
    }

    @GetMapping("/mis-solicitudes")
    @PreAuthorize("hasRole('USUARIO')")
    public ResponseEntity<ApiResponse<List<CreditResponse>>> misSolicitudes(Principal principal) {
        return ResponseEntity.ok(ApiResponse.exito(service.listarPorUsuario(principal.getName())));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponse<List<CreditResponse>>> list(
            @RequestParam(value = "estado", required = false) CreditStatus estado) {
        return ResponseEntity.ok(ApiResponse.exito(service.list(estado)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponse<CreditResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.exito(service.getById(id)));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponse<CreditResponse>> cambiarEstado(@PathVariable Long id,
                                                                     @Valid @RequestBody ChangeStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.exito(service.cambiarEstado(id, request)));
    }
}
