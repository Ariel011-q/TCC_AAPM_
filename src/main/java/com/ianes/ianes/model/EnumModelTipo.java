package com.ianes.ianes.model;

import com.ianes.ianes.enums.EnumTipoMovimentacao;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public class EnumModelTipo {
    private Long id;
    private LocalDate data;


    @NotNull(message = "Pessoa é obrigatória")
    @ManyToOne
    @JoinColumn(name = "pessoa_id", nullable = false)
    private Pessoa pessoa;


    @NotNull(message = "Produto é obrigatório")
    @ManyToOne
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @NotNull(message = "Tipo é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EnumTipoMovimentacao tipo;


    private Integer quantidade;
    private BigDecimal valorTotal;

}
