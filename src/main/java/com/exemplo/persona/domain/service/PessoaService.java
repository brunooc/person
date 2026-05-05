package com.exemplo.persona.domain.service;

import com.exemplo.persona.api.dto.PessoaRequestDTO;
import com.exemplo.persona.api.dto.PessoaResponseDTO;
import com.exemplo.persona.api.mapper.PessoaMapper;
import com.exemplo.persona.domain.model.Pessoa;
import com.exemplo.persona.domain.repository.PessoaRepository;
import com.exemplo.persona.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PessoaService {

    private final PessoaRepository pessoaRepository;
    private final PessoaMapper pessoaMapper;

    @Transactional
    public PessoaResponseDTO criar(PessoaRequestDTO requestDTO) {
        Pessoa pessoa = pessoaMapper.toEntity(requestDTO);
        Pessoa salva = pessoaRepository.save(pessoa);
        return pessoaMapper.toResponseDTO(salva);
    }

    @Transactional
    public PessoaResponseDTO atualizar(Long id, PessoaRequestDTO requestDTO) {
        Pessoa pessoa = pessoaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa não encontrada com o ID: " + id));

        pessoaMapper.updateEntityFromDTO(requestDTO, pessoa);
        Pessoa atualizada = pessoaRepository.save(pessoa);
        return pessoaMapper.toResponseDTO(atualizada);
    }

    @Transactional
    public void deletar(Long id) {
        Pessoa pessoa = pessoaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa não encontrada com o ID: " + id));
        pessoaRepository.delete(pessoa);
    }

    @Transactional(readOnly = true)
    public PessoaResponseDTO buscarPorId(Long id) {
        Pessoa pessoa = pessoaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa não encontrada com o ID: " + id));
        return pessoaMapper.toResponseDTO(pessoa);
    }

    @Transactional(readOnly = true)
    public List<PessoaResponseDTO> buscarPorNome(String nome) {
        return pessoaRepository.findByNomeContainingIgnoreCase(nome).stream()
                .map(pessoaMapper::toResponseDTO)
                .toList();
    }
}
