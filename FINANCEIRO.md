# Controle financeiro
- Produtos > Repor estoque: informe quantidade e custo unitário de aquisição. A operação aumenta o estoque e registra a despesa em uma única transação.
- O preço de venda não muda. A quantidade de produtos existentes não é editável pelo formulário comum.
- Visão geral e Movimentações mostram entradas (vendas), saídas (reposições) e saldo acumulado. Saldo negativo é permitido. Não há saldo inicial informado.
- Movimentações mantém histórico de vendas e apresenta uma tabela separada de reposições. Reposições não podem ser excluídas pela interface; produtos vinculados são protegidos.
- O Hibernate cria a tabela reposicao com ddl-auto=update. Faça backup antes de iniciar. Estoque inicial de produtos e compras anteriores não são contabilizados retroativamente como despesas.
- Teste sugerido: produto com 4 unidades, vendas acumuladas de R$235, reposição de 10 unidades a R$15: estoque 14, despesa R$150, saldo R$85 (sem outras despesas). Verifique persistência após reiniciar.
- Validação de execução pendente: Maven e MySQL não disponíveis neste ambiente.
