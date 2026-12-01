'use strict';
// Login demonstrativo no navegador: sem animação ou bloqueio real de acesso às rotas.
const form = document.getElementById('loginForm');
const usuario = document.getElementById('usuario');
const senha = document.getElementById('senha');
const erro = document.getElementById('mensagemErroLogin');
const toggle = document.getElementById('togglePassword');

if (form && usuario && senha && erro && toggle) {
    toggle.addEventListener('click', () => {
        const visivel = senha.type === 'password';
        senha.type = visivel ? 'text' : 'password';
        toggle.setAttribute('aria-pressed', String(visivel));
        toggle.setAttribute('aria-label', visivel ? 'Ocultar senha' : 'Mostrar senha');
    });

    form.addEventListener('submit', (event) => {
        event.preventDefault();
        erro.hidden = true;

        if (usuario.value.trim().toLowerCase() === 'admin' && senha.value === '1234') {
            // Sucesso: abre o painel imediatamente, sem tela ou botão animado.
            window.location.assign('/Home/home');
        } else {
            erro.hidden = false;
            senha.focus();
        }
    });
}
