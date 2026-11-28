package com.confeccontrol.model;

public enum TipoUsuario {
    ADMINISTRADOR, ENCARREGADO;

    @com.fasterxml.jackson.annotation.JsonCreator
    public static TipoUsuario fromJson(String valor) {
        return valor == null ? null : TipoUsuario.valueOf(valor);
    }
}
