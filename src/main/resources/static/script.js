/*document.addEventListener("DOMContentLoaded", function() {
    // 1. Carregar Fragmentos (Menu e Footer)
    const menuContainer = document.getElementById('menu-container');
    if (menuContainer) {
        fetch('menu.html').then(r => r.text()).then(d => menuContainer.innerHTML = d);
    }
    const footerContainer = document.getElementById('footer-container');
    if (footerContainer) {
        fetch('footer.html').then(r => r.text()).then(d => footerContainer.innerHTML = d);
    }

    // 2. Verificar se estamos na página de Listagem para carregar os dados
    if (window.location.pathname.includes('listagem.html')) {
        carregarLista();
    }
});

// Simulação de Login
function realizarLogin(event) {
    event.preventDefault();
    // Poderia salvar um token aqui
    window.location.href = "home.html";
}

// Função para Salvar Pessoa no LocalStorage
function salvarPessoa(event) {
    event.preventDefault();

    // Capturar valores dos inputs pelos IDs
    const novaPessoa = {
        id: Date.now(), // Gera um ID único
        nome: document.getElementById('nome').value,
        cpf: document.getElementById('cpf').value,
        rg: document.getElementById('rg').value,
        email: document.getElementById('email').value,
        data_nascimento: document.getElementById('data_nascimento').value,
        salario: document.getElementById('salario').value,
        ra: document.getElementById('ra').value,
        tipo: document.getElementById('tipo').value
    };

    // Recuperar lista existente ou criar nova
    let listaPessoas = JSON.parse(localStorage.getItem('bd_escola')) || [];
    
    // Adicionar nova pessoa
    listaPessoas.push(novaPessoa);

    // Salvar de volta no LocalStorage (Stringify converte objeto p/ texto)
    localStorage.setItem('bd_escola', JSON.stringify(listaPessoas));

    alert("Pessoa cadastrada com sucesso!");

    // Limpar o formulário
    document.getElementById('form-cadastro').reset();
}

// Função para Carregar a Lista na Tabela
function carregarLista() {
    const tbody = document.getElementById('tabela-corpo');
    if(!tbody) return;

    // Recuperar dados
    let listaPessoas = JSON.parse(localStorage.getItem('bd_escola')) || [];

    // Limpar tabela atual
    tbody.innerHTML = '';

    // Preencher tabela
    listaPessoas.forEach(pessoa => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>${pessoa.nome}</td>
            <td>${pessoa.email}</td>
            <td>${pessoa.cpf}</td>
            <td>${pessoa.tipo}</td>
            <td>
                <button class="btn" style="background: #e74c3c; padding: 5px 10px; font-size: 0.8rem;" onclick="excluirPessoa(${pessoa.id})">Excluir</button>
            </td>
        `;
        tbody.appendChild(tr);
    });
}

// Função Extra: Excluir Pessoa
function excluirPessoa(id) {
    if(confirm("Deseja realmente excluir?")) {
        let listaPessoas = JSON.parse(localStorage.getItem('bd_escola')) || [];
        // Filtra mantendo apenas os que NÃO tem o ID passado
        listaPessoas = listaPessoas.filter(p => p.id !== id);
        localStorage.setItem('bd_escola', JSON.stringify(listaPessoas));
        carregarLista(); // Recarrega a tela
    }
}