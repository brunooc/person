package com.exemplo.persona.api.mapper;

import com.exemplo.persona.api.dto.PessoaRequestDTO;
import com.exemplo.persona.api.dto.PessoaResponseDTO;
import com.exemplo.persona.domain.model.Pessoa;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PessoaMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    Pessoa toEntity(PessoaRequestDTO dto);

    PessoaResponseDTO toResponseDTO(Pessoa pessoa);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    void updateEntityFromDTO(PessoaRequestDTO dto, @MappingTarget Pessoa pessoa);
}
