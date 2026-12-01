package com.ianes.ianes.service;

import com.ianes.ianes.enums.EnumTipoMovimentacao;
import com.ianes.ianes.model.Movimentacao;
import com.ianes.ianes.model.Pessoa;
import com.ianes.ianes.model.Produto;
import com.ianes.ianes.repository.MovimentacaoRepository;
import com.ianes.ianes.repository.PessoaRepository;
import com.ianes.ianes.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;

@Service
public class VendaService {

    private final PessoaRepository pessoaRepository;
    private final ProdutoRepository produtoRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public VendaService(PessoaRepository pessoaRepository,
                        ProdutoRepository produtoRepository,
                        MovimentacaoRepository movimentacaoRepository) {
        this.pessoaRepository = pessoaRepository;
        this.produtoRepository = produtoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    /**
     * Salva movimentação e redução de estoque na mesma transação.
     * O bloqueio pessimista impede duas compras concorrentes de venderem o mesmo estoque.
     * O preço é sempre buscado no banco (nunca aceito do navegador).
     */
    @Transactional
    public Movimentacao registrarCompra(Long pessoaId, Long produtoId, Integer quantidade) {
        if (pessoaId == null || produtoId == null) {
            throw new IllegalArgumentException("Selecione uma pessoa e um produto cadastrados.");
        }
        if (quantidade == null || quantidade < 1) {
            throw new IllegalArgumentException("Informe uma quantidade maior que zero.");
        }

        Pessoa pessoa = pessoaRepository.findById(pessoaId)
                .orElseThrow(() -> new IllegalArgumentException("Pessoa não encontrada. Atualize a página e tente novamente."));
        Produto produto = produtoRepository.buscarPorIdComBloqueio(produtoId)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado. Atualize a página e tente novamente."));

        if (produto.getQuantidade() == null || produto.getQuantidade() < quantidade) {
            int disponivel = produto.getQuantidade() == null ? 0 : produto.getQuantidade();
            throw new IllegalArgumentException("Estoque insuficiente: há apenas " + disponivel + " unidade(s) disponíveis.");
        }
        if (produto.getValor() == null || produto.getValor().signum() < 0) {
            throw new IllegalArgumentException("O produto está sem um preço válido.");
        }

        Movimentacao venda = new Movimentacao();
        venda.setPessoa(pessoa);
        venda.setProduto(produto);
        venda.setTipo(EnumTipoMovimentacao.SAIDA);
        venda.setData(LocalDate.now(ZoneId.of("America/Sao_Paulo")));
        venda.setQuantidade(quantidade);
        BigDecimal total = produto.getValor().multiply(BigDecimal.valueOf(quantidade))
                .setScale(2, RoundingMode.HALF_UP);
        venda.setValorTotal(total);

        produto.setQuantidade(produto.getQuantidade() - quantidade);
        produtoRepository.save(produto);
        return movimentacaoRepository.save(venda);
    }
    @Transactional
    public void cancelarCompra(Long id) {
        Movimentacao venda = movimentacaoRepository.buscarPorIdComBloqueio(id)
                .orElseThrow(() -> new IllegalArgumentException("Compra não encontrada ou já excluída."));
        if (venda.getTipo() != EnumTipoMovimentacao.SAIDA) {
            throw new IllegalArgumentException("Somente compras podem ser canceladas nesta tela.");
        }
        Produto produto = produtoRepository.buscarPorIdComBloqueio(venda.getProduto().getId())
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
        if (produto.getQuantidade() == null || venda.getQuantidade() == null || venda.getQuantidade() < 1
                || produto.getQuantidade() > Integer.MAX_VALUE - venda.getQuantidade()) {
            throw new IllegalArgumentException("Quantidade inválida para devolução ao estoque.");
        }
        produto.setQuantidade(produto.getQuantidade() + venda.getQuantidade());
        produtoRepository.save(produto);
        movimentacaoRepository.delete(venda);
    }
}
