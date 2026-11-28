package com.confeccontrol.service;

import com.confeccontrol.model.*;
import com.confeccontrol.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
public class AdminBootstrapService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    public AdminBootstrapService(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios; this.encoder = encoder;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void criar(String nome, String login, String senha) {
        var existentes = usuarios.lockAll();
        if (existentes.stream().anyMatch(u -> u.getTipo() == TipoUsuario.ADMINISTRADOR))
            throw new IllegalStateException("Bootstrap recusado: já existe administrador, ativo ou inativo.");
        if (nome == null || nome.isBlank() || nome.length() > 100 || login == null || login.isBlank() || login.length() > 50)
            throw new IllegalArgumentException("Informe nome e login válidos externamente.");
        if (usuarios.findByLogin(login).isPresent())
            throw new IllegalStateException("Bootstrap recusado: login já existente.");
        com.confeccontrol.security.PasswordPolicy.validar(senha);
        var usuario = new Usuario();
        usuario.setNome(nome); usuario.setLogin(login); usuario.setSenha(encoder.encode(senha));
        usuario.setTipo(TipoUsuario.ADMINISTRADOR); usuario.setAtivo(true);
        usuarios.saveAndFlush(usuario);
    }
}
