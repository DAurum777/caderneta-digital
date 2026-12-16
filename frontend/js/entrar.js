import { Api, ErroApi, SIMULAR } from './api.js';
import { mostrarErro, esconder, marcarInvalidos, criar } from './comum.js';

const formulario = document.getElementById('form-entrar');
const utilizador = document.getElementById('utilizador');
const palavraPasse = document.getElementById('palavra-passe');
const zonaErro = document.getElementById('erro');
const botao = document.getElementById('botao-entrar');
const mostrar = document.getElementById('mostrar');

if (SIMULAR) {
  const aviso = criar('p', 'Modo de teste: contas fictícias. Ver docs/modelo-de-dados.md.', 'aviso-teste');
  aviso.setAttribute('role', 'note');
  document.body.prepend(aviso);
}

// Quem já tem sessão vai direto para as turmas.
Api.eu().then(() => window.location.replace('turmas.html')).catch(() => { /* sem sessão: fica aqui */ });

mostrar.addEventListener('click', () => {
  const visivel = palavraPasse.type === 'text';
  palavraPasse.type = visivel ? 'password' : 'text';
  mostrar.textContent = visivel ? 'Mostrar' : 'Esconder';
  mostrar.setAttribute('aria-pressed', String(!visivel));
});

formulario.addEventListener('submit', async (evento) => {
  evento.preventDefault();
  esconder(zonaErro);
  marcarInvalidos([utilizador, palavraPasse], false);

  const nome = utilizador.value.trim();
  const senha = palavraPasse.value;
  if (!nome || !senha) {
    mostrarErro(zonaErro, 'Escreve o utilizador e a palavra-passe.');
    marcarInvalidos([nome ? palavraPasse : utilizador], true);
    (nome ? palavraPasse : utilizador).focus();
    return;
  }

  botao.disabled = true;
  try {
    await Api.entrar(nome, senha);
    window.location.replace('turmas.html');
  } catch (e) {
    mostrarErro(zonaErro, e instanceof ErroApi ? e.message : 'Algo correu mal. Tenta outra vez.');
    marcarInvalidos([utilizador, palavraPasse], e instanceof ErroApi && e.estado === 401);
    palavraPasse.select();
    botao.disabled = false;
  }
});
