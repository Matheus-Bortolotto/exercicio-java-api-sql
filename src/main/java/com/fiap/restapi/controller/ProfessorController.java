package com.fiap.restapi.controller;

import com.fiap.restapi.model.Professor;
import com.fiap.restapi.service.ProfessorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/professores")
public class ProfessorController {

    private final ProfessorService service;

    public ProfessorController(ProfessorService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody Professor dto, UriComponentsBuilder uriBuilder) {
        try {
            Professor criado = service.adicionar(dto);

            // Monta Location apenas se tivermos ID (evita 500 em casos sem generated keys)
            if (criado.getId() != null) {
                var location = uriBuilder.path("/api/professores/{id}")
                        .buildAndExpand(criado.getId()).toUri();
                return ResponseEntity.created(location).body(criado);
            } else {
                return ResponseEntity.status(HttpStatus.CREATED).body(criado);
            }

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (RuntimeException e) {
            if (isUniqueEmailViolation(e)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("E-mail já cadastrado.");
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao criar professor: " + (e.getCause() != null ? e.getCause().getMessage() : e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Professor>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscar(@PathVariable Long id) {
        try {
            Optional<Professor> opt = service.buscarPorId(id);
            return opt.<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Professor dto) {
        try {
            Optional<Professor> opt = service.atualizar(id, dto);
            if (opt.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            return ResponseEntity.ok(opt.get());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (RuntimeException e) {
            if (isUniqueEmailViolation(e)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("E-mail já cadastrado.");
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao atualizar professor: " + (e.getCause() != null ? e.getCause().getMessage() : e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletar(@PathVariable Long id) {
        try {
            boolean ok = service.deletar(id);
            return ok ? ResponseEntity.noContent().build() : ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /** Detecta ORA-00001 / UNIQUE */
    private boolean isUniqueEmailViolation(RuntimeException e) {
        Throwable cause = e.getCause();
        if (cause instanceof SQLIntegrityConstraintViolationException) return true;
        if (cause instanceof SQLException sqlEx) {
            if (sqlEx.getErrorCode() == 1) return true; // ORA-00001
            String msg = sqlEx.getMessage();
            return msg != null && (msg.contains("ORA-00001") || msg.toUpperCase().contains("UNIQUE"));
        }
        String msg = e.getMessage();
        return msg != null && msg.toUpperCase().contains("UK_PROFESSOR_EMAIL");
    }
}
