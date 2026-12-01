package com.ianes.ianes.controller;

import com.ianes.ianes.enums.EnumTipoMovimentacao;
import com.ianes.ianes.model.Movimentacao;
import com.ianes.ianes.repository.MovimentacaoRepository;
import com.ianes.ianes.repository.PessoaRepository;
import com.ianes.ianes.repository.ProdutoRepository;
import com.ianes.ianes.service.VendaService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Compra de produtos por membros cadastrados. Os dados são obtidos do MySQL via JPA. */
@Controller
@RequestMapping("/movimentacao")
public class MovimentacaoController {
    @org.springframework.beans.factory.annotation.Autowired private com.ianes.ianes.service.FinanceiroService financeiro;

    private final MovimentacaoRepository movimentacaoRepository;
    private final PessoaRepository pessoaRepository;
    private final ProdutoRepository produtoRepository;
    private final VendaService vendaService;

    public MovimentacaoController(MovimentacaoRepository movimentacaoRepository,
                                  PessoaRepository pessoaRepository,
                                  ProdutoRepository produtoRepository,
                                  VendaService vendaService) {
        this.movimentacaoRepository = movimentacaoRepository;
        this.pessoaRepository = pessoaRepository;
        this.produtoRepository = produtoRepository;
        this.vendaService = vendaService;
    }

    @GetMapping({"", "/", "/cadastro", "/movimentacao/card_movimentacao"})
    public String cadastro(Model model) {
        financeiro.preencher(model);
        model.addAttribute("pessoas", pessoaRepository.findAllByOrderByNomeAsc());
        model.addAttribute("produtos", produtoRepository.findAllByOrderByDescricaoAsc());
        List<Movimentacao> vendas = movimentacaoRepository
                .findByTipoOrderByDataDescIdDesc(EnumTipoMovimentacao.SAIDA);
        model.addAttribute("movimentacoes", vendas);
        model.addAttribute("totalVendas", vendas.size());
        model.addAttribute("itensVendidos", vendas.stream().mapToInt(Movimentacao::getQuantidade).sum());
        model.addAttribute("valorVendido", vendas.stream()
                .map(Movimentacao::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        return "movimentacao/card_movimentacao";
    }

    @PostMapping("/salvar")
    public String salvar(@RequestParam(required = false) Long pessoaId,
                         @RequestParam(required = false) Long produtoId,
                         @RequestParam(required = false) Integer quantidade,
                         RedirectAttributes redirectAttributes) {
        try {
            vendaService.registrarCompra(pessoaId, produtoId, quantidade);
            redirectAttributes.addFlashAttribute("mensagem", "Compra registrada! O estoque foi atualizado automaticamente.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
        }
        return "redirect:/movimentacao/cadastro";
    }

    /** Consulta opcional para atualizar o preço e o estoque exibidos no formulário. */
    @GetMapping("/produto/{id}/info")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> infoProduto(@PathVariable Long id) {
        return produtoRepository.findById(id)
                .map(produto -> ResponseEntity.ok(Map.<String, Object>of(
                        "preco", produto.getValor(),
                        "quantidade", produto.getQuantidade(),
                        "descricao", produto.getDescricao()
                )))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            vendaService.cancelarCompra(id);
            redirectAttributes.addFlashAttribute("mensagem", "Compra excluída e quantidade devolvida ao estoque!");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("erro", "Não foi possível cancelar a compra. Nenhuma alteração foi confirmada.");
        }
        return "redirect:/movimentacao/cadastro";
    }
}
