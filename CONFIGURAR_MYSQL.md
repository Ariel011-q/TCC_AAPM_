# IANES AAPM - MySQL (V9)

## 1. Instale e inicie o MySQL Server 8.x

O MySQL Workbench e apenas uma interface. Confirme que o **MySQL Server** esta instalado e rodando em `localhost:3306` no Windows (Servicos > MySQL80, ou nome equivalente).

## 2. Crie o banco

No Workbench, conecte ao seu servidor e execute o arquivo `database/01_criar_banco.sql`.
Esse script nao apaga dados existentes. Se ja existir o banco `aapm`, ele sera reutilizado.

## 3. Informe a senha no IntelliJ (sem gravar no codigo)

Abra Run > Edit Configurations > IanesApplication > Environment variables e adicione:

- `DB_USER=root` (ou um usuario MySQL com acesso ao banco `aapm`)
- `DB_PASSWORD=SUA_SENHA_DO_MYSQL`

A senha e a senha que voce definiu ao instalar/configurar o servidor MySQL, nao uma senha padrao do projeto. Se precisar, configure `DB_HOST`, `DB_PORT` e `DB_NAME` (padroes: localhost, 3306, aapm).

Exemplo do campo **Environment variables** na IDE: `DB_USER=root;DB_PASSWORD=senha_que_voce_configurou`.

Nao compartilhe senhas ou inclua credenciais reais em ZIPs e repositorios.

## 4. Inicie o sistema

Abra a pasta `ianes` no IntelliJ com Java 21, recarregue as dependencias Maven e execute `IanesApplication`.
A porta HTTP foi mantida como `80`, por compatibilidade com o link usado anteriormente: `http://localhost/Home/home`.
Se a porta 80 estiver ocupada ou exigir permissao, configure `SERVER_PORT=8080` e abra `http://localhost:8080/Home/home`.

O JPA usa `ddl-auto=update` e criara ou ajustara as tabelas. Em banco com dados importantes, faca backup antes de executar o projeto (especialmente apos alteracoes de entidades).

## 5. Confira a persistencia

1. Cadastre uma Pessoa (Rafael, ALUNO).
2. Cadastre um Produto (Camisa, R$ 50,00, quantidade 10).
3. Em `/movimentacao/cadastro`, registre a compra de 2 camisas para Rafael.
4. Veja o estoque cair para 8 e o historico mostrar a venda de R$ 100,00.
5. Reinicie a aplicacao: os dados devem permanecer.
6. No Workbench execute `database/02_conferir_dados.sql` para inspecionar as tabelas.

## Erros comuns

- `Communications link failure`: MySQL Server nao esta rodando ou host/porta errados.
- `Access denied for user`: usuario ou senha incorretos / falta permissao no banco.
- `Unknown database 'aapm'`: execute o script de criacao do banco.
- `Port 80 was already in use`: ajuste `SERVER_PORT=8080`.
- Erro ao atualizar tabelas existentes: faca backup e revise a migracao antes de modificar dados.

**Importante:** a conexao com o MySQL do seu computador precisa ser realizada ai, ao iniciar a aplicacao. Nao e possivel testar seu `localhost` a partir daqui.
