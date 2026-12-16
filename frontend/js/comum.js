// Funções partilhadas pelas páginas. Todo o texto vem para a página com textContent,
// nunca com innerHTML, para que um texto do servidor nunca seja lido como código HTML.
import { Api, ErroApi, SIMULAR } from './api.js';

export const PERFIL_ADMIN = 'Administrador';
export const PERFIL_COORDENADOR = 'Coordenador de turno';

export function criar(etiqueta, texto, classe) {
  const e = document.createElement(etiqueta);
  if (texto !== undefined && texto !== null) e.textContent = texto;
  if (classe) e.className = classe;
  return e;
}

export function mostrarErro(zona, texto) {
  zona.querySelector('.erro-texto').textContent = texto;
  zona.hidden = false;
}

export function esconder(zona) {
  zona.hidden = true;
}

export function marcarInvalidos(campos, invalido) {
  campos.forEach((c) => {
    if (invalido) c.setAttribute('aria-invalid', 'true');
    else c.removeAttribute('aria-invalid');
  });
}

export function mostrarSucesso(zona, texto) {
  zona.textContent = texto;
  zona.hidden = false;
}

export function textoDaTurma(t) {
  return t.nome + ' · ' + t.curso + ' · ' + t.turno;
}

export function mensagemDe(e) {
  return e instanceof ErroApi || (e && e.message) ? e.message : 'Algo correu mal. Tenta outra vez.';
}

// Aviso visível quando a página usa respostas de teste.
function avisoDeTeste() {
  if (!SIMULAR) return;
  const aviso = criar('p', 'Modo de teste: os dados desta página são fictícios e ficam só neste navegador.', 'aviso-teste');
  aviso.setAttribute('role', 'note');
  document.body.prepend(aviso);
}

// Prepara uma página que precisa de sessão: confirma quem entrou, preenche o menu e liga o botão Sair.
// Sem sessão (401), volta ao ecrã de entrar.
export async function iniciarPagina() {
  avisoDeTeste();
  let eu;
  try {
    eu = await Api.eu();
  } catch (e) {
    if (e instanceof ErroApi && e.estado === 401) {
      window.location.replace('index.html');
      return null;
    }
    throw e;
  }
  const iniciais = eu.nome.split(/\s+/).filter(Boolean).slice(0, 2).map((p) => p[0].toUpperCase()).join('');
  document.getElementById('iniciais').textContent = iniciais;
  document.getElementById('nome-utilizador').textContent = eu.nome;
  document.getElementById('perfil-texto').textContent = eu.perfil;
  document.getElementById('sair').addEventListener('click', async () => {
    try { await Api.sair(); } catch (e) { /* mesmo com erro, voltamos ao início */ }
    window.location.replace('index.html');
  });
  return eu;
}

export { Api, ErroApi };
