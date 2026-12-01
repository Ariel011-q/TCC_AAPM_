package com.ianes.ianes.repository;

import com.ianes.ianes.enums.EnumTipoMovimentacao;
import com.ianes.ianes.model.Movimentacao;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long> {
    @EntityGraph(attributePaths = {"pessoa", "produto"})
    List<Movimentacao> findByTipoOrderByDataDescIdDesc(EnumTipoMovimentacao tipo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Movimentacao m where m.id = :id")
    Optional<Movimentacao> buscarPorIdComBloqueio(@Param("id") Long id);

    boolean existsByPessoa_Id(Long pessoaId);
    boolean existsByProduto_Id(Long produtoId);
}
