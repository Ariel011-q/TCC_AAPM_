package com.ianes.ianes.repository;
import com.ianes.ianes.model.Reposicao;
import org.springframework.data.jpa.repository.*;
import java.util.List;
public interface ReposicaoRepository extends JpaRepository<Reposicao,Long> {
 @EntityGraph(attributePaths="produto") List<Reposicao> findAllByOrderByDataDescIdDesc();
 boolean existsByProduto_Id(Long id);
}
