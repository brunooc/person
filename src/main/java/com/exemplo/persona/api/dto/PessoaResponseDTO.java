package com.exemplo.persona.api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PessoaResponseDTO {

    private Long id;
    private String nome;
    private LocalDate dataNascimento;
    private String endereco;
    private String email;
    private Boolean ativo;
    private LocalDateTime dataCriacao;
}
