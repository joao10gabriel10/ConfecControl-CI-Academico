package com.confeccontrol.exception;

/** Reconhece apenas a chave física do vínculo, inclusive nomes qualificados pelo MySQL. */
public final class UsuarioIntegridade {
    private UsuarioIntegridade() {}
    public static boolean vinculoDuplicado(Throwable erro) {
        var vistos = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<Throwable, Boolean>());
        for (Throwable causa = erro; causa != null && vistos.add(causa); causa = causa.getCause()) {
            if (causa instanceof org.hibernate.exception.ConstraintViolationException violacao) {
                String nome = violacao.getConstraintName();
                if (nome != null) {
                    nome = nome.replace("`", "").replace("'", "").replace("\"", "");
                    nome = nome.substring(nome.lastIndexOf('.') + 1);
                    if ("uk_usuario_funcionario".equalsIgnoreCase(nome)) return true;
                }
            }
            if (causa instanceof java.sql.SQLException sql && sql.getErrorCode() == 1062
                    && sql.getMessage() != null && java.util.regex.Pattern.compile(
                            "(?i)for key ['`](?:[^'`]+\\.)?uk_usuario_funcionario['`]").matcher(sql.getMessage()).find()) return true;
        }
        return false;
    }
}
