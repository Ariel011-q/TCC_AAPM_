package com.ianes.ianes.controller;

import com.ianes.ianes.model.Pessoa;
import com.ianes.ianes.repository.PessoaRepository;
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
@RequestMapping("/pessoa")
public class PessoaController {

    private final PessoaRepository pessoaRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public PessoaController(PessoaRepository pessoaRepository, MovimentacaoRepository movimentacaoRepository) {
        this.pessoaRepository = pessoaRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @GetMapping
    public String listagem() {
        return "redirect:/pessoa/cadastro";
    }

    @GetMapping("/cadastro")
    public String cadastro(Model model) {
        model.addAttribute("pessoa", new Pessoa());
        carregarLista(model);
        return "pessoa/card_pessoa";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Pessoa pessoa = pessoaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa não encontrada"));
        model.addAttribute("pessoa", pessoa);
        carregarLista(model);
        return "pessoa/card_pessoa";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("pessoa") Pessoa pessoa,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        final boolean editando = pessoa.getId() != null;
        Pessoa existente = null;
        if (editando) {
            existente = pessoaRepository.findById(pessoa.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa não encontrada"));
        }

        if (result.hasErrors()) {
            carregarLista(model);
            return "pessoa/card_pessoa";
        }

        if (editando) {
            // Atualiza apenas os campos editáveis, sem inserir um novo registro.
            existente.setTipo(pessoa.getTipo());
            existente.setNome(pessoa.getNome());
            existente.setTurma(pessoa.getTurma());
            existente.setEmail(pessoa.getEmail());
            existente.setCpf(pessoa.getCpf());
            existente.setData_nasc(pessoa.getData_nasc());
            pessoaRepository.save(existente);
        } else {
            pessoaRepository.save(pessoa);
        }
        redirectAttributes.addFlashAttribute("mensagem",
                editando ? "Informações atualizadas com sucesso!" : "Membro cadastrado com sucesso!");
        return "redirect:/pessoa/cadastro";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Pessoa pessoa = pessoaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa não encontrada"));
        if (movimentacaoRepository.existsByPessoa_Id(id)) {
            redirectAttributes.addFlashAttribute("erro", "Esta pessoa possui movimentações vinculadas. Se forem compras registradas por engano, cancele-as na página Movimentações antes de excluir.");
            return "redirect:/pessoa/cadastro";
        }
        try {
            pessoaRepository.delete(pessoa);
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("erro", "Não foi possível excluir: existem registros vinculados.");
            return "redirect:/pessoa/cadastro";
        }
        redirectAttributes.addFlashAttribute("mensagem", "Membro excluído com sucesso!");
        return "redirect:/pessoa/cadastro";
    }

    private void carregarLista(Model model) {
        model.addAttribute("pessoas", pessoaRepository.findAll());
    }
}
