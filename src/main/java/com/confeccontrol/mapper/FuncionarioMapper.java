package com.confeccontrol.mapper;

import org.springframework.stereotype.Component;
import com.confeccontrol.dto.request.*;
import com.confeccontrol.dto.response.FuncionarioResponseDTO;
import com.confeccontrol.model.*;

@Component
public class FuncionarioMapper {
    private final SetorMapper setorMapper;

    public FuncionarioMapper(SetorMapper setorMapper) { this.setorMapper = setorMapper; }

    public Funcionario toEntity(FuncionarioCreateRequestDTO dto, Setor setor) {
        Funcionario funcionario = new Funcionario();
        preencher(funcionario, dto.getNome(), dto.getTelefone(), dto.getEmail(),
                dto.getTipo(), dto.getAtivo(), setor);
        return funcionario;
    }

    public void updateEntity(Funcionario funcionario, FuncionarioUpdateRequestDTO dto, Setor setor) {
        preencher(funcionario, dto.getNome(), dto.getTelefone(), dto.getEmail(),
                dto.getTipo(), dto.getAtivo(), setor);
    }

    private void preencher(Funcionario funcionario, String nome, String telefone, String email,
            TipoFuncionario tipo, Boolean ativo, Setor setor) {
        funcionario.setNome(nome == null ? null : nome.trim());
        funcionario.setTelefone(opcional(telefone));
        funcionario.setEmail(opcional(email));
        funcionario.setTipo(tipo);
        funcionario.setAtivo(ativo);
        funcionario.setSetor(setor);
    }

    private String opcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    public FuncionarioResponseDTO toResponse(Funcionario funcionario) {
        return new FuncionarioResponseDTO(funcionario.getIdFuncionario(), funcionario.getNome(),
                funcionario.getTelefone(), funcionario.getEmail(), funcionario.getTipo(),
                funcionario.getAtivo(), setorMapper.toResponse(funcionario.getSetor()));
    }
}
