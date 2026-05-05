package com.exemplo.persona.domain.service;

import com.exemplo.persona.api.dto.PessoaRequestDTO;
import com.exemplo.persona.api.dto.PessoaResponseDTO;
import com.exemplo.persona.api.mapper.PessoaMapper;
import com.exemplo.persona.domain.model.Pessoa;
import com.exemplo.persona.domain.repository.PessoaRepository;
import com.exemplo.persona.infrastructure.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PessoaServiceTest {

    @Mock
    private PessoaRepository pessoaRepository;

    @Mock
    private PessoaMapper pessoaMapper;

    @InjectMocks
    private PessoaService pessoaService;

    private Pessoa pessoa;
    private PessoaRequestDTO requestDTO;
    private PessoaResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        pessoa = Pessoa.builder()
                .id(1L)
                .nome("João Silva")
                .dataNascimento(LocalDate.of(1990, 5, 15))
                .endereco("Rua das Flores, 123")
                .email("joao@email.com")
                .ativo(true)
                .dataCriacao(LocalDateTime.now())
                .build();

        requestDTO = PessoaRequestDTO.builder()
                .nome("João Silva")
                .dataNascimento(LocalDate.of(1990, 5, 15))
                .endereco("Rua das Flores, 123")
                .email("joao@email.com")
                .ativo(true)
                .build();

        responseDTO = PessoaResponseDTO.builder()
                .id(1L)
                .nome("João Silva")
                .dataNascimento(LocalDate.of(1990, 5, 15))
                .endereco("Rua das Flores, 123")
                .email("joao@email.com")
                .ativo(true)
                .dataCriacao(pessoa.getDataCriacao())
                .build();
    }

    @Test
    @DisplayName("Deve criar uma pessoa com sucesso")
    void deveCriarPessoaComSucesso() {
        when(pessoaMapper.toEntity(requestDTO)).thenReturn(pessoa);
        when(pessoaRepository.save(pessoa)).thenReturn(pessoa);
        when(pessoaMapper.toResponseDTO(pessoa)).thenReturn(responseDTO);

        PessoaResponseDTO resultado = pessoaService.criar(requestDTO);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getNome()).isEqualTo("João Silva");
        assertThat(resultado.getEmail()).isEqualTo("joao@email.com");
        verify(pessoaRepository).save(pessoa);
    }

    @Test
    @DisplayName("Deve atualizar uma pessoa existente com sucesso")
    void deveAtualizarPessoaComSucesso() {
        when(pessoaRepository.findById(1L)).thenReturn(Optional.of(pessoa));
        when(pessoaRepository.save(pessoa)).thenReturn(pessoa);
        when(pessoaMapper.toResponseDTO(pessoa)).thenReturn(responseDTO);

        PessoaResponseDTO resultado = pessoaService.atualizar(1L, requestDTO);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1L);
        verify(pessoaMapper).updateEntityFromDTO(eq(requestDTO), eq(pessoa));
        verify(pessoaRepository).save(pessoa);
    }

    @Test
    @DisplayName("Deve lançar exceção ao atualizar pessoa inexistente")
    void deveLancarExcecaoAoAtualizarPessoaInexistente() {
        when(pessoaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pessoaService.atualizar(99L, requestDTO))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Pessoa não encontrada com o ID: 99");

        verify(pessoaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve deletar uma pessoa existente com sucesso")
    void deveDeletarPessoaComSucesso() {
        when(pessoaRepository.findById(1L)).thenReturn(Optional.of(pessoa));

        pessoaService.deletar(1L);

        verify(pessoaRepository).delete(pessoa);
    }

    @Test
    @DisplayName("Deve lançar exceção ao deletar pessoa inexistente")
    void deveLancarExcecaoAoDeletarPessoaInexistente() {
        when(pessoaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pessoaService.deletar(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Pessoa não encontrada com o ID: 99");

        verify(pessoaRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Deve buscar pessoa por ID com sucesso")
    void deveBuscarPessoaPorIdComSucesso() {
        when(pessoaRepository.findById(1L)).thenReturn(Optional.of(pessoa));
        when(pessoaMapper.toResponseDTO(pessoa)).thenReturn(responseDTO);

        PessoaResponseDTO resultado = pessoaService.buscarPorId(1L);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getNome()).isEqualTo("João Silva");
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar pessoa com ID inexistente")
    void deveLancarExcecaoAoBuscarPessoaPorIdInexistente() {
        when(pessoaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pessoaService.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Pessoa não encontrada com o ID: 99");
    }

    @Test
    @DisplayName("Deve buscar pessoas por nome ignorando case")
    void deveBuscarPessoasPorNomeIgnoreCase() {
        when(pessoaRepository.findByNomeContainingIgnoreCase("joão")).thenReturn(List.of(pessoa));
        when(pessoaMapper.toResponseDTO(pessoa)).thenReturn(responseDTO);

        List<PessoaResponseDTO> resultado = pessoaService.buscarPorNome("joão");

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getNome()).isEqualTo("João Silva");
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando nenhum nome corresponder")
    void deveRetornarListaVaziaQuandoNenhumNomeCorresponder() {
        when(pessoaRepository.findByNomeContainingIgnoreCase("xyz")).thenReturn(Collections.emptyList());

        List<PessoaResponseDTO> resultado = pessoaService.buscarPorNome("xyz");

        assertThat(resultado).isEmpty();
    }
}
