/* IANES AAPM - Compras vinculadas ao banco de dados */
document.addEventListener('DOMContentLoaded', () => {
    const pessoa = document.getElementById('pessoaId');
    const produto = document.getElementById('produtoId');
    const quantidade = document.getElementById('quantidade');
    const form = document.getElementById('form-movimentacao');
    const erro = document.getElementById('erroFormulario');
    const botao = document.getElementById('botaoRegistrar');
    if (!form || !pessoa || !produto || !quantidade) return;

    const moeda = valor => new Intl.NumberFormat('pt-BR', {style: 'currency', currency: 'BRL'}).format(valor || 0);
    let preco = 0;
    let estoque = 0;
    let pedidoInfo = 0;

    function opcaoSelecionada(select) { return select.options[select.selectedIndex]; }
    function nomeLimpo(select) {
        const option = opcaoSelecionada(select);
        return option && option.value ? option.textContent.split(' · ')[0].trim() : '';
    }

    function atualizarResumo() {
        const qtd = Number(quantidade.value);
        const valido = Number.isInteger(qtd) && qtd > 0;
        document.getElementById('precoUnitario').textContent = moeda(preco);
        document.getElementById('estoqueDisponivel').textContent = produto.value ? `${estoque} unidade(s)` : 'Selecione um produto';
        document.getElementById('valorTotal').textContent = moeda(valido ? qtd * preco : 0);
        const nome = nomeLimpo(pessoa);
        const item = nomeLimpo(produto);
        document.getElementById('textoResumo').textContent = nome && item && valido
            ? `${nome} comprou ${qtd} unidade(s) de ${item} por ${moeda(qtd * preco)}.`
            : 'Selecione a pessoa e o produto para visualizar o registro.';
        if (erro) {
            if (produto.value && valido && qtd > estoque) {
                erro.textContent = `Estoque insuficiente: ${estoque} unidade(s) disponíveis.`;
                erro.hidden = false;
            } else {
                erro.hidden = true;
                erro.textContent = '';
            }
        }
        return valido && Boolean(nome) && Boolean(item) && qtd <= estoque;
    }

    async function atualizarProduto() {
        const id = produto.value;
        const versao = ++pedidoInfo;
        const option = opcaoSelecionada(produto);
        preco = id ? Number(option.dataset.preco || 0) : 0;
        estoque = id ? Number(option.dataset.estoque || 0) : 0;
        atualizarResumo();
        if (!id) return;
        try {
            const response = await fetch(`/movimentacao/produto/${encodeURIComponent(id)}/info`, {cache: 'no-store'});
            if (!response.ok) throw new Error('Produto indisponível');
            const dados = await response.json();
            if (versao !== pedidoInfo) return;
            preco = Number(dados.preco);
            estoque = Number(dados.quantidade);
            atualizarResumo();
        } catch (e) {
            // O servidor sempre valida preço e estoque na confirmação da compra.
            if (versao === pedidoInfo) atualizarResumo();
        }
    }

    pessoa.addEventListener('change', atualizarResumo);
    produto.addEventListener('change', atualizarProduto);
    quantidade.addEventListener('input', atualizarResumo);
    form.addEventListener('submit', event => {
        if (!atualizarResumo()) {
            event.preventDefault();
            if (erro) {
                erro.textContent = 'Selecione uma pessoa, um produto em estoque e uma quantidade válida.';
                erro.hidden = false;
            }
            return;
        }
        botao.disabled = true;
        botao.textContent = 'Registrando compra…';
    });
    atualizarProduto();

    const pesquisa = document.getElementById('pesquisarVendas');
    const rows = Array.from(document.querySelectorAll('#corpoHistorico .history-row'));
    const semVendas = document.getElementById('semVendas');
    if (pesquisa) pesquisa.addEventListener('input', () => {
        const query = pesquisa.value.trim().toLocaleLowerCase('pt-BR');
        let visiveis = 0;
        rows.forEach(row => {
            const corresponde = row.textContent.toLocaleLowerCase('pt-BR').includes(query);
            row.hidden = !corresponde;
            if (corresponde) visiveis += 1;
        });
        if (semVendas) semVendas.hidden = rows.length === 0 || visiveis > 0;
    });
});
