package com.confeccontrol.security;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import com.confeccontrol.model.TipoUsuario;
import com.confeccontrol.model.Usuario;
/** Identidade exclusiva do servidor: nunca retornada pela API. */
public record UsuarioPrincipal(Long idUsuario, String login, TipoUsuario tipo, String credencialStamp,
        Long versaoSeguranca) implements Serializable {
    public static UsuarioPrincipal from(Usuario u) {
        return new UsuarioPrincipal(u.getIdUsuario(), u.getLogin(), u.getTipo(), stamp(u.getSenha()), u.getVersaoSeguranca());
    }
    public boolean corresponde(Usuario u) {
        return versaoSeguranca != null && versaoSeguranca >= 0 && versaoSeguranca == u.getVersaoSeguranca()
                && Boolean.TRUE.equals(u.getAtivo()) && login.equals(u.getLogin()) && tipo == u.getTipo()
                && credencialStamp.equals(stamp(u.getSenha()));
    }
    private static String stamp(String senha) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest((senha == null ? "" : senha).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
    @Override public String toString() { return "UsuarioPrincipal[idUsuario=" + idUsuario + "]"; }
}
