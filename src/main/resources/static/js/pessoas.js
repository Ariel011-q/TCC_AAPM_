'use strict';

// Lista de produtos e pessoas: mantém a busca independente do formulário e do banco.
const pesquisa = document.getElementById('pesquisaPessoas');
const registros = Array.from(document.querySelectorAll('#tabelaPessoas .person-row'));
const semResultados = document.getElementById('semResultados');
const botoesFiltro = Array.from(document.querySelectorAll('.category-filters .filter-button'));
const contadorPessoas = document.getElementById('totalPessoas');
let categoriaAtiva = 'TODOS';

function normalizarBusca(texto) {
    return String(texto || '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLocaleLowerCase('pt-BR');
}

function atualizarLista() {
    if (!pesquisa || !semResultados) return;
    const termo = normalizarBusca(pesquisa.value.trim());
    let quantidadeVisivel = 0;

    for (const registro of registros) {
        const categoria = registro.dataset.categoria || '';
        const correspondeCategoria = categoriaAtiva === 'TODOS' || categoria === categoriaAtiva;
        const correspondeBusca = normalizarBusca(registro.textContent).includes(termo);
        const mostrar = correspondeCategoria && correspondeBusca;
        registro.hidden = !mostrar;
        if (mostrar) quantidadeVisivel++;
    }

    semResultados.hidden = quantidadeVisivel > 0 || registros.length === 0;
    if (contadorPessoas) {
        contadorPessoas.textContent = quantidadeVisivel === registros.length
            ? `${registros.length} membro(s)`
            : `${quantidadeVisivel} de ${registros.length} membro(s)`;
    }
}

if (pesquisa && semResultados) {
    pesquisa.addEventListener('input', atualizarLista);
    for (const botao of botoesFiltro) {
        botao.addEventListener('click', () => {
            categoriaAtiva = botao.dataset.filter || 'TODOS';
            for (const item of botoesFiltro) {
                item.setAttribute('aria-pressed', String(item === botao));
            }
            atualizarLista();
        });
    }
    atualizarLista();
}

// CPF: máscara progressiva, inclusive em dados colados e cadastros já existentes.
const campoCpf = document.getElementById('cpf');
function formatarCpf(valor) {
    const digitos = String(valor || '').replace(/\D/g, '').slice(0, 11);
    let formatado = digitos.slice(0, 3);
    if (digitos.length > 3) formatado += '.' + digitos.slice(3, 6);
    if (digitos.length > 6) formatado += '.' + digitos.slice(6, 9);
    if (digitos.length > 9) formatado += '-' + digitos.slice(9, 11);
    return formatado;
}

if (campoCpf) {
    campoCpf.value = formatarCpf(campoCpf.value);
    campoCpf.addEventListener('input', () => {
        const posicaoOriginal = campoCpf.selectionStart ?? campoCpf.value.length;
        const numerosAntesDoCursor = campoCpf.value.slice(0, posicaoOriginal).replace(/\D/g, '').length;
        const valorFormatado = formatarCpf(campoCpf.value);
        campoCpf.value = valorFormatado;
        let novaPosicao = valorFormatado.length;
        if (numerosAntesDoCursor === 0) {
            novaPosicao = 0;
        } else {
            let quantidade = 0;
            for (let indice = 0; indice < valorFormatado.length; indice++) {
                if (/\d/.test(valorFormatado[indice])) quantidade++;
                if (quantidade === numerosAntesDoCursor) {
                    novaPosicao = indice + 1;
                    break;
                }
            }
        }
        campoCpf.setSelectionRange(novaPosicao, novaPosicao);
    });
    campoCpf.addEventListener('blur', () => {
        campoCpf.value = formatarCpf(campoCpf.value);
    });
}
