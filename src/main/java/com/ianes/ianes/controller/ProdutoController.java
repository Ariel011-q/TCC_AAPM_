package com.ianes.ianes.controller;

import com.ianes.ianes.model.Produto;
import com.ianes.ianes.repository.ProdutoRepository;
import com.ianes.ianes.repository.MovimentacaoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/produto")
public class ProdutoController {
    @org.springframework.beans.factory.annotation.Autowired private com.ianes.ianes.service.FinanceiroService financeiro;

    @org.springframework.beans.factory.annotation.Autowired private com.ianes.ianes.repository.ReposicaoRepository reposicaoRepository;
    private final ProdutoRepository produtoRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public ProdutoController(ProdutoRepository produtoRepository, MovimentacaoRepository movimentacaoRepository) {
        this.produtoRepository = produtoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @GetMapping
    public String listagem() {
        return "redirect:/produto/cadastro";
    }

    @GetMapping("/cadastro")
    public String cadastro(Model model) {
        model.addAttribute("produto", new Produto());
        carregarLista(model);
        return "produto/card_produto";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));
        model.addAttribute("produto", produto);
        carregarLista(model);
        return "produto/card_produto";
    }

    @PostMapping({"", "/salvar"})
    public String salvar(@Valid @ModelAttribute("produto") Produto produto,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        final boolean editando = produto.getId() != null;
        Produto existente = null;
        if (editando) {
            existente = produtoRepository.findById(produto.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));
        }

        if (result.hasErrors()) {
            carregarLista(model);
            return "produto/card_produto";
        }

        if (editando) {
            existente.setDescricao(produto.getDescricao());
            existente.setLocalizacao(produto.getLocalizacao());
            existente.setValor(produto.getValor());
            // Quantidade de produto existente é alterada pelas operações de estoque.
            produtoRepository.save(existente);
        } else {
            produtoRepository.save(produto);
        }
        redirectAttributes.addFlashAttribute("mensagem",
                editando ? "Produto atualizado com sucesso!" : "Produto cadastrado com sucesso!");
        return "redirect:/produto/cadastro";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));
        if (reposicaoRepository.existsByProduto_Id(id)) {
            redirectAttributes.addFlashAttribute("erro", "Produto possui reposições registradas; exclusão bloqueada para preservar o histórico financeiro.");
            return "redirect:/produto/cadastro";
        }
        if (movimentacaoRepository.existsByProduto_Id(id)) {
            redirectAttributes.addFlashAttribute("erro", "Este produto possui movimentações vinculadas. Se forem compras registradas por engano, cancele-as na página Movimentações antes de excluir.");
            return "redirect:/produto/cadastro";
        }
        try {
            produtoRepository.delete(produto);
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("erro", "Não foi possível excluir: existem registros vinculados.");
            return "redirect:/produto/cadastro";
        }
        redirectAttributes.addFlashAttribute("mensagem", "Produto excluído com sucesso!");
        return "redirect:/produto/cadastro";
    }

    @PostMapping("/repor/{id}")
    public String repor(@PathVariable Long id, @org.springframework.web.bind.annotation.RequestParam Integer quantidade, @org.springframework.web.bind.annotation.RequestParam java.math.BigDecimal custo, RedirectAttributes attrs) {
        try { financeiro.repor(id, quantidade, custo); attrs.addFlashAttribute("mensagem", "Estoque reposto e despesa registrada!"); }
        catch (IllegalArgumentException ex) { attrs.addFlashAttribute("erro", ex.getMessage()); }
        return "redirect:/produto/cadastro";
    }
    private void carregarLista(Model model) {
        model.addAttribute("produtos", produtoRepository.findAll());
    }
}
