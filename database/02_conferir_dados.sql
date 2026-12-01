-- Execute APOS a aplicacao iniciar e criar/atualizar as tabelas.
USE aapm;
SHOW TABLES;
SELECT * FROM pessoa ORDER BY id DESC LIMIT 20;
SELECT * FROM produto ORDER BY id DESC LIMIT 20;
SELECT * FROM movimentacao ORDER BY id DESC LIMIT 20;
-- Consulta unificada para conferir vendas sem adivinhar os nomes de tela:
SELECT m.id, m.data, p.nome AS comprador, pr.descricao AS produto,
       m.quantidade, m.valor_total, m.tipo
FROM movimentacao m
JOIN pessoa p ON p.id = m.pessoa_id
JOIN produto pr ON pr.id = m.produto_id
ORDER BY m.data DESC, m.id DESC;
