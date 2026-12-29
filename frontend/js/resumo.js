import { Api, iniciarPagina, criar, mostrarErro, esconder, mensagemDe } from './comum.js';

const formulario = document.getElementById('form-resumo');
const campoDe = document.getElementById('de');
const campoAte = document.getElementById('ate');
const erro = document.getElementById('erro-resumo');
const caixa = document.getElementById('caixa-resumo');
const corpo = document.getElementById('corpo-resumo');
const legenda = document.getElementById('legenda-resumo');
const semTurmas = document.getElementById('sem-turmas');

// Uma data como texto ano-mês-dia, na hora deste computador
function comoTexto(data) {
  const mes = String(data.getMonth() + 1).padStart(2, '0');
  const dia = String(data.getDate()).padStart(2, '0');
  return data.getFullYear() + '-' + mes + '-' + dia;
}

function dataLegivel(texto) {
  return texto.split('-').reverse().join('/');
}

async function mostrarResumo() {
  esconder(erro);
  caixa.hidden = true;
  semTurmas.hidden = true;
  const de = campoDe.value;
  const ate = campoAte.value;
  try {
    const linhas = await Api.resumo(de, ate);
    corpo.replaceChildren();
    linhas.forEach((l) => {
      const linha = criar('tr');
      const nome = criar('th', l.turma);
      nome.scope = 'row';
      linha.append(nome, criar('td', String(l.ocorrencias)), criar('td', String(l.alunos)),
        criar('td', l.curso), criar('td', l.turno));
      corpo.append(linha);
    });
    legenda.textContent = 'Ocorrências por turma, de ' + dataLegivel(de) + ' a ' + dataLegivel(ate);
    caixa.hidden = linhas.length === 0;
    semTurmas.hidden = linhas.length > 0;
  } catch (e) {
    mostrarErro(erro, mensagemDe(e));
  }
}

formulario.addEventListener('submit', (evento) => {
  evento.preventDefault();
  mostrarResumo();
});

const eu = await iniciarPagina();
if (eu) {
  // Começa com o mês actual, do dia 1 até hoje
  const hoje = new Date();
  campoDe.value = comoTexto(new Date(hoje.getFullYear(), hoje.getMonth(), 1));
  campoAte.value = comoTexto(hoje);
  await mostrarResumo();
}
