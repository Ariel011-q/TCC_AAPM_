package com.ianes.ianes.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity
public class Reposicao {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(nullable=false) private Produto produto;
 @Column(nullable=false) private LocalDate data;
 @Column(nullable=false) private Integer quantidade;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal custoUnitario;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal total;
 public Long getId(){return id;}
 public Produto getProduto(){return produto;} public void setProduto(Produto v){produto=v;}
 public LocalDate getData(){return data;} public void setData(LocalDate v){data=v;}
 public Integer getQuantidade(){return quantidade;} public void setQuantidade(Integer v){quantidade=v;}
 public BigDecimal getCustoUnitario(){return custoUnitario;} public void setCustoUnitario(BigDecimal v){custoUnitario=v;}
 public BigDecimal getTotal(){return total;} public void setTotal(BigDecimal v){total=v;}
}
