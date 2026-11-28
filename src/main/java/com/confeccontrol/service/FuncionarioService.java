package com.confeccontrol.service;

import java.util.List;
import java.util.TreeSet;
import java.util.HashMap;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.confeccontrol.dto.request.*;
import com.confeccontrol.dto.response.FuncionarioResponseDTO;
import com.confeccontrol.exception.*;
import com.confeccontrol.mapper.FuncionarioMapper;
import com.confeccontrol.model.*;
import com.confeccontrol.repository.*;

@Service
@Transactional(readOnly = true)
public class FuncionarioService {
    private final FuncionarioRepository repository;
    private final SetorRepository setores;
    private final FuncionarioMapper mapper;
    private final UsuarioRepository usuarios;

    public FuncionarioService(FuncionarioRepository repository, SetorRepository setores,
            FuncionarioMapper mapper, UsuarioRepository usuarios) {
        this.repository = repository;
        this.setores = setores;
        this.mapper = mapper;
        this.usuarios = usuarios;
    }

    public List<FuncionarioResponseDTO> listar() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    public FuncionarioResponseDTO buscarPorId(Long id) {
        return mapper.toResponse(buscarEntidade(id));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public FuncionarioResponseDTO salvar(FuncionarioCreateRequestDTO dto) {
        Setor setor = buscarSetor(dto.getIdSetor());
        validarEstadoFinal(null, dto.getTipo(), dto.getAtivo(), setor);
        return persistir(mapper.toEntity(dto, setor));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public FuncionarioResponseDTO atualizar(Long id, FuncionarioUpdateRequestDTO dto) {
        Integer origem = repository.findSetorIdById(id).orElseThrow(
                () -> new ResourceNotFoundException("Funcionário não encontrado com o id: " + id));
        validarIdSetor(dto.getIdSetor());
        var ids = new TreeSet<Integer>(List.of(origem, dto.getIdSetor()));
        var bloqueados = new HashMap<Integer, Setor>();
        for (Integer idSetor : ids) bloqueados.put(idSetor, buscarSetor(idSetor));
        Funcionario funcionario = repository.findByIdForUpdate(id).orElseThrow(
                () -> new ResourceNotFoundException("Funcionário não encontrado com o id: " + id));
        // Nunca adquirir um novo setor depois do lock do funcionário.
        if (!origem.equals(funcionario.getSetor().getIdSetor())) {
            throw new DatabaseException("O setor do funcionário mudou durante a operação. Tente novamente.");
        }
        Setor setor = bloqueados.get(dto.getIdSetor());
        // Setores -> funcionário -> usuários em ordem crescente; nenhuma mutação antes dos locks.
        var vinculados = usuarios.lockAll().stream()
                .filter(u -> u.getFuncionario() != null && id.equals(u.getFuncionario().getIdFuncionario()))
                .toList();
        validarEstadoFinal(funcionario, dto.getTipo(), dto.getAtivo(), setor);
        boolean transferiu = !origem.equals(dto.getIdSetor());
        for (Usuario usuario : vinculados) {
            if (usuario.getTipo() == TipoUsuario.ENCARREGADO && Boolean.TRUE.equals(usuario.getAtivo())) {
                boolean desativar = !Boolean.TRUE.equals(dto.getAtivo()) || dto.getTipo() != TipoFuncionario.ENCARREGADO;
                if (desativar || transferiu) usuario.incrementarVersaoSeguranca();
                if (desativar) usuario.setAtivo(false);
            }
        }
        mapper.updateEntity(funcionario, dto, setor);
        return persistir(funcionario);
    }

    private void validarEstadoFinal(Funcionario atual, TipoFuncionario tipo, Boolean ativo, Setor setor) {
        if (tipo == null || ativo == null) {
            throw new BusinessException("Informe o tipo e a situação ativa do funcionário.");
        }
        boolean novoVinculoAtivo = ativo && (atual == null
                || !Boolean.TRUE.equals(atual.getAtivo())
                || !atual.getSetor().getIdSetor().equals(setor.getIdSetor()));
        if (novoVinculoAtivo && !Boolean.TRUE.equals(setor.getAtivo())) {
            throw new BusinessException("Não é possível criar, transferir ou reativar funcionário ativo em setor inativo.");
        }
        // A UNIQUE física foi aplicada manualmente no MySQL na etapa 4.3.3B.
        if (ativo && tipo == TipoFuncionario.ENCARREGADO) {
            if (!Boolean.TRUE.equals(setor.getAtivo())) {
                throw new BusinessException("Um encarregado ativo deve pertencer a um setor ativo.");
            }
            boolean ocupado = atual == null
                    ? repository.existsBySetorIdSetorAndTipoAndAtivoTrue(setor.getIdSetor(), tipo)
                    : repository.existsBySetorIdSetorAndTipoAndAtivoTrueAndIdFuncionarioNot(
                            setor.getIdSetor(), tipo, atual.getIdFuncionario());
            if (ocupado) throw new BusinessException("O setor já possui um encarregado ativo.");
        }
    }

    private Setor buscarSetor(Integer id) {
        validarIdSetor(id);
        return setores.findByIdForUpdate(id).orElseThrow(
                () -> new ResourceNotFoundException("Setor não encontrado com o id: " + id));
    }

    private void validarIdSetor(Integer id) {
        if (id == null || id <= 0) throw new BusinessException("Informe um identificador de setor válido.");
    }

    private Funcionario buscarEntidade(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Funcionário não encontrado com o id: " + id));
    }

    private FuncionarioResponseDTO persistir(Funcionario funcionario) {
        try {
            return mapper.toResponse(repository.saveAndFlush(funcionario));
        } catch (DataIntegrityViolationException exception) {
            for (Throwable causa = exception; causa != null; causa = causa.getCause()) {
                if (causa instanceof org.hibernate.exception.ConstraintViolationException violacao) {
                    String nome = violacao.getConstraintName();
                    // MySQL pode identificar a chave como funcionario.nome_da_constraint.
                    if (nome != null) nome = nome.substring(nome.lastIndexOf('.') + 1);
                    if ("uk_funcionario_encarregado_ativo_setor".equalsIgnoreCase(nome)) {
                        throw new DatabaseException("O setor já possui um encarregado ativo.");
                    }
                }
                if (causa.getCause() == causa) break;
            }
            throw new DatabaseException("Não foi possível salvar o funcionário por uma restrição de integridade.");
        }
    }
}
