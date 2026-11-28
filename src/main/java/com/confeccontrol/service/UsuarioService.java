package com.confeccontrol.service;

import java.util.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import com.confeccontrol.dto.request.*;
import com.confeccontrol.dto.response.UsuarioResponseDTO;
import com.confeccontrol.exception.*;
import com.confeccontrol.mapper.UsuarioMapper;
import com.confeccontrol.model.*;
import com.confeccontrol.repository.*;

@Service
@Transactional(readOnly = true)
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final UsuarioMapper mapper;
    private final PasswordEncoder encoder;
    private final FuncionarioRepository funcionarios;
    private final SetorRepository setores;

    public UsuarioService(UsuarioRepository usuarios, UsuarioMapper mapper, PasswordEncoder encoder,
            FuncionarioRepository funcionarios, SetorRepository setores) {
        this.usuarios = usuarios; this.mapper = mapper; this.encoder = encoder;
        this.funcionarios = funcionarios; this.setores = setores;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public UsuarioResponseDTO cadastrar(UsuarioCreateRequestDTO dto) {
        com.confeccontrol.security.PasswordPolicy.validar(dto.getSenha());
        validarCampos(dto.getTipo(), dto.getAtivo());
        if (dto.getTipo() == TipoUsuario.ADMINISTRADOR && dto.getIdFuncionario() != null)
            throw new BusinessException("Administrador deve permanecer sem funcionário.");
        Funcionario funcionario = bloquearVinculos(null, dto.getIdFuncionario()).get(dto.getIdFuncionario());
        validarVinculo(null, dto.getTipo(), dto.getAtivo(), funcionario, true);
        Usuario usuario = mapper.toEntity(dto);
        usuario.setFuncionario(funcionario);
        usuario.setSenha(encoder.encode(dto.getSenha()));
        return persistir(usuario);
    }

    public List<UsuarioResponseDTO> listar() {
        return usuarios.findAll().stream().map(mapper::toResponse).toList();
    }

    public UsuarioResponseDTO buscarPorId(Long id) {
        return mapper.toResponse(usuarios.findById(id).orElseThrow(() -> inexistente(id)));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public UsuarioResponseDTO atualizar(Long id, UsuarioUpdateRequestDTO dto) {
        validarCampos(dto.getTipo(), dto.getAtivo());
        var origem = usuarios.findVinculoIds(id).orElseThrow(() -> inexistente(id));
        Long destino = dto.getTipo() == TipoUsuario.ADMINISTRADOR ? null : dto.getIdFuncionario();
        var bloqueados = bloquearVinculos(origem, destino);
        // Todos os recursos operacionais já estão bloqueados. Nenhum novo lock após este ponto.
        var todos = usuarios.lockAll();
        Usuario usuario = todos.stream().filter(u -> u.getIdUsuario().equals(id)).findFirst()
                .orElseThrow(() -> inexistente(id));
        if (!Objects.equals(idFuncionario(usuario), origem.getIdFuncionario())) throw origemMudou();
        protegerUltimoAdministrador(todos, usuario, dto.getTipo(), dto.getAtivo());
        Funcionario funcionario = bloqueados.get(destino);
        boolean mudouVinculo = !Objects.equals(idFuncionario(usuario), destino);
        validarVinculo(id, dto.getTipo(), dto.getAtivo(), funcionario,
                mudouVinculo || usuario.getTipo() != dto.getTipo());
        boolean mudouSenha = dto.getSenha() != null && !dto.getSenha().isBlank();
        if (mudouSenha) {
            com.confeccontrol.security.PasswordPolicy.validar(dto.getSenha());
            mudouSenha = !encoder.matches(dto.getSenha(), usuario.getSenha())
                    && !Objects.equals(dto.getSenha(), usuario.getSenha());
        }
        boolean mudou = mudouSenha || mudouVinculo || !Objects.equals(usuario.getLogin(), dto.getLogin())
                || usuario.getTipo() != dto.getTipo() || !Objects.equals(usuario.getAtivo(), dto.getAtivo());
        if (mudou) usuario.incrementarVersaoSeguranca();
        mapper.updateEntity(usuario, dto);
        usuario.setFuncionario(funcionario);
        if (mudouSenha) usuario.setSenha(encoder.encode(dto.getSenha()));
        return persistir(usuario);
    }

    private Map<Long, Funcionario> bloquearVinculos(UsuarioRepository.VinculoIds origem, Long destino) {
        var descobertos = new TreeMap<Long, Integer>();
        if (origem != null && origem.getIdFuncionario() != null)
            descobertos.put(origem.getIdFuncionario(), origem.getIdSetor());
        if (destino != null && !descobertos.containsKey(destino)) {
            if (destino <= 0) throw new BusinessException("Informe um identificador de funcionário válido.");
            descobertos.put(destino, funcionarios.findSetorIdById(destino).orElseThrow(
                    () -> new ResourceNotFoundException("Funcionário não encontrado com o id: " + destino)));
        }
        var idsSetores = new TreeSet<Integer>();
        for (Integer setor : descobertos.values()) {
            if (setor == null) throw origemMudou();
            idsSetores.add(setor);
        }
        for (Integer setor : idsSetores) setores.findByIdForUpdate(setor).orElseThrow(
                () -> new ResourceNotFoundException("Setor não encontrado com o id: " + setor));
        var resultado = new HashMap<Long, Funcionario>();
        for (var item : descobertos.entrySet()) {
            var f = funcionarios.findByIdForUpdate(item.getKey()).orElseThrow(
                    () -> new ResourceNotFoundException("Funcionário não encontrado com o id: " + item.getKey()));
            if (f.getSetor() == null || !Objects.equals(item.getValue(), f.getSetor().getIdSetor())) throw origemMudou();
            resultado.put(item.getKey(), f);
        }
        return resultado;
    }

    private void validarCampos(TipoUsuario tipo, Boolean ativo) {
        if (tipo == null || ativo == null) throw new BusinessException("Informe tipo e situação ativa do usuário.");
    }

    private void validarVinculo(Long id, TipoUsuario tipo, boolean ativo, Funcionario f, boolean novo) {
        if (tipo == TipoUsuario.ADMINISTRADOR) return;
        if (f == null) throw new BusinessException("Encarregado deve possuir funcionário vinculado.");
        if ((novo || ativo) && f.getTipo() != TipoFuncionario.ENCARREGADO)
            throw new BusinessException("O funcionário deve ser do tipo ENCARREGADO.");
        if (ativo && (!Boolean.TRUE.equals(f.getAtivo()) || f.getSetor() == null
                || !Boolean.TRUE.equals(f.getSetor().getAtivo())))
            throw new BusinessException("Encarregado ativo exige funcionário e setor ativos.");
        if (usuarios.existsByFuncionarioIdFuncionarioAndIdUsuarioNot(f.getIdFuncionario(), id == null ? -1L : id))
            throw new DatabaseException("O funcionário já está vinculado a outro usuário, inclusive inativo.");
    }

    private UsuarioResponseDTO persistir(Usuario usuario) {
        try { return mapper.toResponse(usuarios.saveAndFlush(usuario)); }
        catch (DataIntegrityViolationException e) {
            String mensagem = UsuarioIntegridade.vinculoDuplicado(e)
                    ? "O funcionário já está vinculado a outro usuário, inclusive inativo."
                    : "Não foi possível salvar o usuário por uma restrição de integridade.";
            throw new DatabaseException(mensagem, e);
        }
    }

    private Long idFuncionario(Usuario u) { return u.getFuncionario() == null ? null : u.getFuncionario().getIdFuncionario(); }
    private DatabaseException origemMudou() { return new DatabaseException("O vínculo ou setor mudou durante a operação. Tente novamente."); }
    private ResourceNotFoundException inexistente(Long id) { return new ResourceNotFoundException("Usuário não encontrado com o id: " + id); }

    private void protegerUltimoAdministrador(List<Usuario> todos, Usuario atual, TipoUsuario tipo, Boolean ativo) {
        if (atual.getTipo() == TipoUsuario.ADMINISTRADOR && Boolean.TRUE.equals(atual.getAtivo())
                && (tipo != TipoUsuario.ADMINISTRADOR || !Boolean.TRUE.equals(ativo))
                && todos.stream().filter(u -> u.getTipo() == TipoUsuario.ADMINISTRADOR && Boolean.TRUE.equals(u.getAtivo())).count() <= 1)
            throw new BusinessException("O último administrador ativo deve ser preservado.");
    }
}