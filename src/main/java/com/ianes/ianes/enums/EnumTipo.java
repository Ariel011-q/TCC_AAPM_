package com.ianes.ianes.enums;

public enum EnumTipo {
    ALUNO,
    PROFESSOR,
    FUNCIONARIO;

    @Override
    public String toString() {
        switch (this) {
            case ALUNO: return "ALUNO";
            case PROFESSOR: return "PROFESSOR";
            case FUNCIONARIO: return "FUNCIONARIO";
            default: return name();
        }
    }
}

