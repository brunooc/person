package com.exemplo.persona.api.controller;

import com.exemplo.persona.api.dto.PessoaRequestDTO;
import com.exemplo.persona.api.dto.PessoaResponseDTO;
import com.exemplo.persona.domain.service.PessoaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/pessoas")
@RequiredArgsConstructor
@Tag(name = "Pessoas", description = "API de gerenciamento de Pessoas")
public class PessoaController {

    private final PessoaService pessoaService;

    @PostMapping
    @Operation(summary = "Inserir nova pessoa")
    public ResponseEntity<PessoaResponseDTO> criar(@Valid @RequestBody PessoaRequestDTO requestDTO) {
        PessoaResponseDTO response = pessoaService.criar(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar pessoa existente")
    public ResponseEntity<PessoaResponseDTO> atualizar(@PathVariable Long id,
                                                       @Valid @RequestBody PessoaRequestDTO requestDTO) {
        PessoaResponseDTO response = pessoaService.atualizar(id, requestDTO);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar pessoa por ID")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        pessoaService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pessoa por ID")
    public ResponseEntity<PessoaResponseDTO> buscarPorId(@PathVariable Long id) {
        PessoaResponseDTO response = pessoaService.buscarPorId(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Buscar pessoas por parte do nome (Ignore Case)")
    public ResponseEntity<List<PessoaResponseDTO>> buscarPorNome(@RequestParam String nome) {
        List<PessoaResponseDTO> response = pessoaService.buscarPorNome(nome);
        return ResponseEntity.ok(response);
    }
}
