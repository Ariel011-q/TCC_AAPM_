# IANES AAPM — Atualização de interface

## Novembro de 2026

- **Login:** a validação de demonstração exibe uma sobreposição de tela cheia com círculos girando, um sinal de confirmação e o texto **Login autorizado.** Antes da abertura de `/Home/home`, com tempo reduzido quando o sistema solicita menos animações. Não há mais animação de carregamento no botão.
- **Pessoas:** novo contraste visual, cabeçalho escuro, cartões com tons suaves, categorias identificadas por cores: Aluno (verde/água), Professor (roxo), Funcionário (âmbar). A rota `GET /pessoa/editar/{id}` abre o formulário preenchido, e `POST /pessoa/salvar` atualiza o registro existente. Excluir registros agora exige `POST /pessoa/excluir/{id}`.
- **Produtos:** a página `GET /produto/cadastro` foi refeita no mesmo estilo e utiliza os atributos reais do modelo (`descricao`, `localizacao`, `valor`, `quantidade`). Inclui listagem, busca e indicadores de quantidade, com suporte opcional a edição em `GET /produto/editar/{id}` e `POST /produto/salvar`. Excluir usa `POST /produto/excluir/{id}`.
- **Validação:** mensagens de campos inválidos e conferência no servidor para valores e quantidades de produtos.
- **Outros módulos:** Home e Movimentações permanecem com o layout da atualização anterior.

## Execução

Abra a pasta `ianes` no IntelliJ IDEA, selecione o JDK 21, atualize o Maven e execute `IanesApplication.java`. O projeto está configurado para MySQL local (`aapm`) e porta 80; adapte `application.properties` para o seu ambiente, se necessário.

## Atenção

O login é **apenas demonstrativo**: as credenciais são verificadas pelo JavaScript no navegador, sem sessões ou proteção de rotas. Antes de disponibilizar o sistema para uso real, implemente autenticação no backend (como Spring Security), credenciais protegidas e controle de acesso. A integração completa com o banco não foi executada no ambiente de edição.


## Atualização V4 — identidade SENAI e login sem animação

- Removida a tela de autenticação animada e as rotinas de espera; login válido agora abre `/Home/home` imediatamente.
- `img/logo.png` (já presente no projeto) utilizada no cabeçalho da Home, Pessoas, Produtos e Movimentações e no login mobile.
- A marca também substitui o monograma do cartão de destaque na Home; identidade do menu legado de Estoque atualizada.
- Novo ícone `favicon-senai.png` derivado do arquivo original, para as abas do navegador.
- Permanecem cadastro e edição de Pessoas/Produtos, cores das categorias e página de Movimentações em construção.
- Observação: o login de demonstração via JS não controla acesso ao servidor.

## Atualização V5 — página inicial de acordo com o novo layout

- Removido o bloco inferior **“Um painel feito para sua rotina”** e seu subtítulo.
- Na seção principal, eliminado o cartão inclinado/translúcido (círculos, faixas e informações decorativas); ficou somente a logo **SENAI**, reta, sem moldura e com proporção original.
- Mantidos o título, a descrição, o botão **Gerenciar pessoas**, as rotas e os módulos existentes.
- Rodapé alterado para fundo vermelho-vinho e textos claros (IANES / AAPM • SENAI), padronizado nas páginas Home, Pessoas, Produtos e Movimentações.
- Layout adaptativo da logomarca para telas menores, sem ocultá-la no mobile.


## Correção V6 — cache de estilos e logo cortada

- A tela inicial carregava o HTML atualizado, mas o navegador podia reaproveitar `home.css` antigo, fazendo a imagem de logo aparecer em tamanho nativo (1200 px) e o rodapé ficar branco. As telas do painel agora carregam **`home-layout-v6.css`**, evitando esse cache.
- A logo da capa recebeu dimensões explícitas também no HTML e tamanho máximo de 285 px, para ficar reta, centralizada e contida.
- O rodapé vermelho-vinho aparece na Home, Pessoas, Produtos e Movimentações. Foi removida a regra conflitante do `gestao.css`, que deixava o rodapé claro nas páginas de gestão.
- Mantidos os arquivos `home.css` e `gestao.css` para compatibilidade com rotas legadas; ambos também foram atualizados.
- Para aplicar: abra **a pasta `ianes` contida neste ZIP**, atualize o Maven e reinicie a aplicação. Se estiver com outra cópia do projeto aberta no IntelliJ, substitua os arquivos corretos. Recarregue a página usando Ctrl+Shift+R após reiniciar.
