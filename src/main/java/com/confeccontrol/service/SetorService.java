package com.confeccontrol.service;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import com.confeccontrol.dto.request.SetorRequestDTO;
import com.confeccontrol.dto.response.SetorResponseDTO;
import com.confeccontrol.exception.DatabaseException;
import com.confeccontrol.exception.ResourceNotFoundException;
import com.confeccontrol.mapper.SetorMapper;
import com.confeccontrol.model.Setor;
import com.confeccontrol.repository.SetorRepository;
import com.confeccontrol.repository.FuncionarioRepository;
import com.confeccontrol.model.TipoFuncionario;
import com.confeccontrol.exception.BusinessException;

@Service
public class SetorService {

    private final SetorRepository repository;
    private final SetorMapper mapper;
    private final FuncionarioRepository funcionarios;

    public SetorService(SetorRepository repository, SetorMapper mapper,
            FuncionarioRepository funcionarios) {
        this.repository = repository;
        this.mapper = mapper;
        this.funcionarios = funcionarios;
    }

    public List<SetorResponseDTO> listar() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    public SetorResponseDTO buscarPorId(Integer id) {
        return mapper.toResponse(buscarEntidadePorId(id));
    }

    @Transactional
    public SetorResponseDTO salvar(SetorRequestDTO dto) {
        normalizar(dto);
        if (repository.existsByNome(dto.getNome())) {
            throw new DatabaseException("Já existe um setor com o nome informado.");
        }
        return persistir(mapper.toEntity(dto));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public SetorResponseDTO atualizar(Integer id, SetorRequestDTO dto) {
        Setor setor = buscarEntidadeComLock(id);
        if (Boolean.FALSE.equals(dto.getAtivo())
                && funcionarios.existsBySetorIdSetorAndTipoAndAtivoTrue(
                        id, TipoFuncionario.ENCARREGADO)) {
            throw new BusinessException(
                    "Não é possível desativar um setor com encarregado ativo.");
        }
        normalizar(dto);
        if (repository.existsByNomeAndIdSetorNot(dto.getNome(), id)) {
            throw new DatabaseException("Já existe um setor com o nome informado.");
        }
        mapper.updateEntity(setor, dto);
        return persistir(setor);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void excluir(Integer id) {
        Setor setor = buscarEntidadeComLock(id);
        try {
            repository.delete(setor);
            repository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new DatabaseException("Não é possível excluir o setor, pois existem registros vinculados.");
        }
    }

    private SetorResponseDTO persistir(Setor setor) {
        try {
            // O flush permite traduzir também duplicidades concorrentes detectadas pela UNIQUE.
            return mapper.toResponse(repository.saveAndFlush(setor));
        } catch (DataIntegrityViolationException exception) {
            throw new DatabaseException(
                    "Não foi possível salvar o setor. O nome informado pode já estar em uso ou os dados violam uma restrição de integridade.");
        }
    }

    private Setor buscarEntidadePorId(Integer id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(
                "Setor não encontrado com o id: " + id));
    }

    private Setor buscarEntidadeComLock(Integer id) {
        return repository.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFoundException(
                "Setor não encontrado com o id: " + id));
    }

    private void normalizar(SetorRequestDTO dto) {
        if (dto.getNome() != null) dto.setNome(dto.getNome().trim());
        if (dto.getDescricao() != null) dto.setDescricao(dto.getDescricao().trim());
    }
}
