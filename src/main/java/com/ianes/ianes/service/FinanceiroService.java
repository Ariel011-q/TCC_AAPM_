package com.ianes.ianes.service;
import com.ianes.ianes.model.*;
import com.ianes.ianes.repository.*;
import com.ianes.ianes.enums.EnumTipoMovimentacao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import java.math.*;
import java.time.*;
@Service
public class FinanceiroService {
 private final ProdutoRepository produtos; private final ReposicaoRepository reposicoes; private final MovimentacaoRepository vendas;
 public FinanceiroService(ProdutoRepository p, ReposicaoRepository r, MovimentacaoRepository v){produtos=p;reposicoes=r;vendas=v;}
 @Transactional public void repor(Long id,Integer qtd,BigDecimal custo){
 if(qtd==null || qtd<1 || custo==null || custo.signum()<=0 || custo.stripTrailingZeros().scale()>2) throw new IllegalArgumentException("Informe quantidade positiva e custo válido com até duas casas decimais.");
 BigDecimal total=custo.multiply(BigDecimal.valueOf(qtd));
 if(total.compareTo(new BigDecimal("9999999999.99"))>0) throw new IllegalArgumentException("Valor acima do limite permitido.");
 Produto p=produtos.buscarPorIdComBloqueio(id).orElseThrow(()->new IllegalArgumentException("Produto não encontrado."));
 if(p.getQuantidade()==null || p.getQuantidade()>Integer.MAX_VALUE-qtd) throw new IllegalArgumentException("Quantidade inválida.");
 Reposicao r=new Reposicao(); r.setProduto(p);r.setQuantidade(qtd);r.setCustoUnitario(custo);r.setTotal(total);r.setData(LocalDate.now(ZoneId.of("America/Sao_Paulo")));
 p.setQuantidade(p.getQuantidade()+qtd); produtos.save(p);reposicoes.save(r);
 }
 @Transactional(readOnly=true) public void preencher(Model model){
 var lista=reposicoes.findAllByOrderByDataDescIdDesc();
 BigDecimal e=vendas.findByTipoOrderByDataDescIdDesc(EnumTipoMovimentacao.SAIDA).stream().map(Movimentacao::getValorTotal).reduce(BigDecimal.ZERO,BigDecimal::add);
 BigDecimal s=lista.stream().map(Reposicao::getTotal).reduce(BigDecimal.ZERO,BigDecimal::add);
 BigDecimal max=e.max(s).max(BigDecimal.ONE);
 model.addAttribute("entradasFinanceiras",e);model.addAttribute("saidasFinanceiras",s);model.addAttribute("saldoFinanceiro",e.subtract(s));model.addAttribute("reposicoes",lista);
 model.addAttribute("barraEntrada",e.multiply(BigDecimal.valueOf(100)).divide(max,2,RoundingMode.HALF_UP));model.addAttribute("barraSaida",s.multiply(BigDecimal.valueOf(100)).divide(max,2,RoundingMode.HALF_UP));
 }
}
