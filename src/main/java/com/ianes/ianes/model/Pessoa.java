package com.ianes.ianes.model;

import com.ianes.ianes.enums.EnumTipo;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "pessoa")
public class Pessoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)


    // -----------------------------------------------//
    // SUA TAREFA                                     //
    // Inserir abaixo os atributos do Banco de Dados  //
    // -----------------------------------------------//

    private Long id;
    @NotNull
    @Enumerated(EnumType.STRING)
    private EnumTipo tipo;
    @NotBlank
    private String nome;
    private String turma;
    @Email
    private String email;
    private String cpf;
    private LocalDate data_nasc; // corresponde ao th:field="*{data_nasc}"




    // -----------------------------------------------//
    // FIM DA SUA TAREFA                              //
    // -----------------------------------------------//



    // Getters e Setters


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EnumTipo getTipo() {
        return tipo;
    }

    public void setTipo(EnumTipo tipo) {
        this.tipo = tipo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTurma() {
        return turma;
    }

    public void setTurma(String turma) {
        this.turma = turma;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public LocalDate getData_nasc() {
        return data_nasc;
    }

    public void setData_nasc(LocalDate data_nasc) {
        this.data_nasc = data_nasc;
    }
}

