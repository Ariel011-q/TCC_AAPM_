# IANES AAPM — V8 · Movimentações com banco de dados

## O que foi implementado

- Ativação de `/movimentacao/cadastro` como módulo de compras, sem a antiga tela "Em construção".
- Seleção de pessoas da tabela `pessoa` e produtos da tabela `produto` via repositórios JPA.
- Registro da compra na tabela `movimentacao`: pessoa, produto, data, tipo `SAIDA`, quantidade e `valorTotal`.
- Débito de estoque: o produto perde a quantidade vendida, na mesma transação que salva a compra.
- A aplicação busca preço e estoque reais no banco na hora de confirmar a compra. A conta feita pelo JavaScript é apenas uma prévia.
- Histórico de compras com nome, categoria, produto, data, quantidade, valor e pesquisa.
- Resumo: total de vendas, itens vendidos e valor vendido.
- Bloqueio pessimista no produto ao registrar compra, evitando vendas concorrentes acima do estoque.
- Proteção contra exclusão de pessoas ou produtos com movimentações vinculadas, preservando integridade do histórico.
- Compras não podem ser excluídas diretamente: um eventual estorno deve ter fluxo próprio e auditável.
- Cards da página inicial atualizados: Movimentações agora aparece como disponível.

## Como verificar no IntelliJ

1. Descompacte o ZIP e abra `ianes` como projeto Maven na IDE.
2. Mantenha as configurações de conexão MySQL de `application.properties` compatíveis com sua instalação.
3. Faça backup do banco `aapm` antes de atualizar a aplicação. O projeto conserva `spring.jpa.hibernate.ddl-auto=update`, como na versão anterior.
4. Inicie a aplicação e abra `http://localhost/movimentacao/cadastro`.
5. Em Pessoas, cadastre Rafael com tipo ALUNO (ou utilize um cadastro já existente).
6. Em Produtos, cadastre Camisa com valor R$ 50,00 e quantidade 10 (ou utilize um produto já existente).
7. Em Movimentações, selecione Rafael, Camisa e quantidade 2. A prévia deve mostrar R$ 100,00.
8. Confirme: o histórico deve mostrar a compra e o estoque da Camisa deve passar de 10 para 8.
9. Tente uma compra maior que o estoque: o sistema deve recusar sem reduzir quantidade nem gravar venda.

## Observações

- O histórico carrega vendas (`tipo=SAIDA`) já existentes na tabela de movimentação.
- A data é registrada automaticamente pela aplicação no horário de São Paulo, sem necessidade de digitação.
- A tabela `movimentacao` e seus relacionamentos já existiam no projeto; a V8 reutiliza essa estrutura, sem substituir cadastros existentes.
- Alterar futuramente o nome de uma pessoa ou descrição de produto modifica a identificação exibida do histórico, pois este consulta as entidades atuais; o valor total da venda permanece fixado no momento do registro.
- Esta entrega foi validada em estrutura HTML, JavaScript e prévia visual. A execução do Spring Boot com o MySQL real não foi possível neste ambiente.
