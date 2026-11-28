package com.confeccontrol.repository;

import com.confeccontrol.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    interface SessionContext {
        Long getIdUsuario();
        String getNome();
        String getLogin();
        com.confeccontrol.model.TipoUsuario getTipo();
        Boolean getAtivo();
        Long getVersaoSeguranca();
        Long getIdFuncionario();
        String getNomeFuncionario();
        com.confeccontrol.model.TipoFuncionario getTipoFuncionario();
        Boolean getFuncionarioAtivo();
        Integer getIdSetor();
        String getNomeSetor();
        Boolean getSetorAtivo();
    }

    @org.springframework.data.jpa.repository.Query("""
            select u.idUsuario as idUsuario, u.nome as nome, u.login as login,
                   u.tipo as tipo, u.ativo as ativo, u.versaoSeguranca as versaoSeguranca,
                   f.idFuncionario as idFuncionario, f.nome as nomeFuncionario,
                   f.tipo as tipoFuncionario, f.ativo as funcionarioAtivo,
                   s.idSetor as idSetor, s.nome as nomeSetor, s.ativo as setorAtivo
            from Usuario u left join u.funcionario f left join f.setor s
            where u.idUsuario = :idUsuario
            """)
    Optional<SessionContext> findSessionContext(@org.springframework.data.repository.query.Param("idUsuario") Long idUsuario);

    interface VinculoIds {
        Long getIdFuncionario();
        Integer getIdSetor();
    }

    @org.springframework.data.jpa.repository.Query("select f.idFuncionario as idFuncionario, s.idSetor as idSetor from Usuario u left join u.funcionario f left join f.setor s where u.idUsuario = :id")
    Optional<VinculoIds> findVinculoIds(@org.springframework.data.repository.query.Param("id") Long id);

    boolean existsByFuncionarioIdFuncionarioAndIdUsuarioNot(Long idFuncionario, Long idUsuario);

    @org.springframework.data.jpa.repository.Query("select count(u) from Usuario u join u.funcionario f join f.setor s where u.idUsuario = :id and f.tipo = com.confeccontrol.model.TipoFuncionario.ENCARREGADO and f.ativo = true and s.ativo = true")
    long countVinculoOperacionalValido(@org.springframework.data.repository.query.Param("id") Long id);

    Optional<Usuario> findByLogin(String login);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from Usuario u where u.idUsuario = :id")
    Optional<Usuario> lockById(@org.springframework.data.repository.query.Param("id") Long id);

    boolean existsByTipo(com.confeccontrol.model.TipoUsuario tipo);

    // Mesma ordem e mesmo lock em todas as operações que podem remover um administrador.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from Usuario u order by u.idUsuario")
    java.util.List<Usuario> lockAll();

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from Usuario u where u.login = :login")
    Optional<Usuario> lockByLogin(@org.springframework.data.repository.query.Param("login") String login);
}
