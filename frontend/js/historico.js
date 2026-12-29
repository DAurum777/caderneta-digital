import { Api, iniciarPagina, criar, mostrarErro, esconder, mensagemDe, textoDaTurma } from './comum.js';

const erroPagina = document.getElementById('erro-pagina');
const semTurmas = document.getElementById('sem-turmas');
const bloco = document.getElementById('bloco-escolha');
const turmaEscolha = document.getElementById('turma-historico');
const alunoEscolha = document.getElementById('aluno-historico');
const semAlunos = document.getElementById('sem-alunos');
const zona = document.getElementById('zona-historico');

// A data chega como 2026-12-28 e mostra-se como 28/12/2026
function dataLegivel(data) {
  return data.split('-').reverse().join('/');
}

function opcao(texto, valor) {
  const o = criar('option', texto);
  o.value = valor;
  return o;
}

// Um título e a lista de nomes. Sem ninguém, diz que não há
function juntarPessoas(cartao, titulo, pessoas) {
  cartao.append(criar('h3', titulo));
  if (pessoas.length === 0) {
    cartao.append(criar('p', 'Nenhum registo.', 'ajuda'));
    return;
  }
  const lista = criar('ul');
  pessoas.forEach((p) => lista.append(criar('li', p.nome + ' (' + p.funcao + ')')));
  cartao.append(lista);
}

// Uma caixa por ocorrência, com as pessoas e as medidas dentro
function cartaoDaOcorrencia(o) {
  const cartao = criar('article', undefined, 'cartao');
  cartao.append(criar('h2', dataLegivel(o.data) + ' às ' + o.hora));
  cartao.append(criar('p', o.descricao));
  juntarPessoas(cartao, 'Testemunhas', o.pessoas.filter((p) => p.tipo === 'Testemunha'));
  juntarPessoas(cartao, 'Intervenientes', o.pessoas.filter((p) => p.tipo === 'Interveniente'));
  cartao.append(criar('h3', 'Medidas'));
  if (o.medidas.length === 0) {
    cartao.append(criar('p', 'Sem medidas aplicadas.', 'ajuda'));
    return cartao;
  }
  const lista = criar('ul');
  o.medidas.forEach((m) => {
    lista.append(criar('li', m.descricao + ' (' + m.estado + ', ' + dataLegivel(m.data) + ')'));
  });
  cartao.append(lista);
  return cartao;
}

async function mostrarHistorico() {
  esconder(erroPagina);
  zona.replaceChildren();
  const pedido = alunoEscolha.value;
  if (!pedido) return;
  try {
    const historico = await Api.historico(pedido);
    // Se o utilizador mudou de aluno enquanto esperava, esta resposta já não serve
    if (pedido !== alunoEscolha.value) return;
    if (historico.ocorrencias.length === 0) {
      zona.replaceChildren(criar('p', 'Este aluno não tem ocorrências registadas.', 'vazio'));
      return;
    }
    zona.replaceChildren(...historico.ocorrencias.map(cartaoDaOcorrencia));
  } catch (e) {
    mostrarErro(erroPagina, mensagemDe(e));
  }
}

async function mostrarAlunos() {
  esconder(erroPagina);
  zona.replaceChildren();
  semAlunos.hidden = true;
  alunoEscolha.replaceChildren(opcao('Escolhe um aluno', ''));
  const pedida = turmaEscolha.value;
  try {
    const alunos = await Api.alunos(pedida);
    if (pedida !== turmaEscolha.value) return;
    semAlunos.hidden = alunos.length > 0;
    alunos.forEach((a) => {
      alunoEscolha.append(opcao(a.nome + ' (processo ' + a.numeroProcesso + ')', a.id));
    });
  } catch (e) {
    mostrarErro(erroPagina, mensagemDe(e));
  }
}

turmaEscolha.addEventListener('change', mostrarAlunos);
alunoEscolha.addEventListener('change', mostrarHistorico);

const eu = await iniciarPagina();
if (eu) {
  let turmas = [];
  try {
    turmas = await Api.turmas();
  } catch (e) {
    mostrarErro(erroPagina, mensagemDe(e));
  }
  if (turmas.length === 0) {
    if (erroPagina.hidden) semTurmas.hidden = false;
  } else {
    bloco.hidden = false;
    turmas.forEach((t) => turmaEscolha.append(opcao(textoDaTurma(t), t.id)));
    await mostrarAlunos();
  }
}
