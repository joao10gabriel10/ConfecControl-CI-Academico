package com.confeccontrol.model;

public enum TipoFuncionario {
    FUNCIONARIO, ENCARREGADO;

    @com.fasterxml.jackson.annotation.JsonCreator
    public static TipoFuncionario fromJson(String valor) {
        return valor == null ? null : TipoFuncionario.valueOf(valor);
    }
}
