package com.confeccontrol.security;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import com.confeccontrol.repository.UsuarioRepository;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
@Component
public class UsuarioAuthenticationProvider implements AuthenticationProvider {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final String dummyHash;
    public UsuarioAuthenticationProvider(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios; this.encoder = encoder;
        this.dummyHash = encoder.encode(java.util.UUID.randomUUID().toString());
    }
    @Override @Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public Authentication authenticate(Authentication authentication) {
        String senha = String.valueOf(authentication.getCredentials());
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) throw invalido();
        var usuario = usuarios.lockByLogin(authentication.getName()).orElse(null);
        if (usuario == null || !Boolean.TRUE.equals(usuario.getAtivo()) || usuario.getTipo() == null) {
            encoder.matches(senha, dummyHash); throw invalido();
        }
        // Consulta escalar sem locks operacionais: login adquire apenas o lock do usuário.
        // Writes coordenados precisam deste mesmo usuário antes de invalidar o vínculo.
        if (usuario.getTipo() == com.confeccontrol.model.TipoUsuario.ENCARREGADO
                && usuarios.countVinculoOperacionalValido(usuario.getIdUsuario()) != 1) {
            encoder.matches(senha, dummyHash); throw invalido();
        }
        String armazenada = usuario.getSenha();
        // Hash BCrypt malformado nunca vira uma credencial plaintext.
        boolean bcrypt = armazenada != null && armazenada.startsWith("$2");
        boolean valida = bcrypt ? encoder.matches(senha, armazenada)
                : armazenada != null && !armazenada.isBlank() && MessageDigest.isEqual(
                    armazenada.getBytes(StandardCharsets.UTF_8), senha.getBytes(StandardCharsets.UTF_8));
        if (!valida) { if (!bcrypt) encoder.matches(senha, dummyHash); throw invalido(); }
        if (!bcrypt) { usuario.setSenha(encoder.encode(senha)); usuarios.saveAndFlush(usuario); }
        return UsernamePasswordAuthenticationToken.authenticated(UsuarioPrincipal.from(usuario), null,
                List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getTipo().name())));
    }
    private BadCredentialsException invalido() { return new BadCredentialsException("Login ou senha inválidos."); }
    @Override public boolean supports(Class<?> type) { return UsernamePasswordAuthenticationToken.class.isAssignableFrom(type); }
}
