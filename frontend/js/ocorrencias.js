import { Api, iniciarPagina, criar, mostrarErro, esconder, marcarInvalidos, mostrarSucesso, mensagemDe, textoDaTurma, PERFIL_COORDENADOR } from './comum.js';

const formulario = document.getElementById('form-ocorrencia');
const blocoForm = document.getElementById('bloco-ocorrencia');
const notaPerfil = document.getElementById('nota-perfil');
const semTurmas = document.getElementById('sem-turmas');
const erroPagina = document.getElementById('erro-pagina');
const turmaForm = document.getElementById('turma-ocorrencia');
const listaAlunos = document.getElementById('lista-alunos');
const semAlunos = document.getElementById('sem-alunos');
const erroAlunos = document.getElementById('erro-alunos');
const resumo = document.getElementById('resumo-alunos');
const data = document.getElementById('data');
const hora = document.getElementById('hora');
const descricao = document.getElementById('descricao');
const erroForm = document.getElementById('erro-ocorrencia');
const sucesso = document.getElementById('sucesso-ocorrencia');

const pessoaNome = document.getElementById('pessoa-nome');
const pessoaFuncao = document.getElementById('pessoa-funcao');
const pessoaTipo = document.getElementById('pessoa-tipo');
const botaoPessoa = document.getElementById('acrescentar-pessoa');
const listaPessoas = document.getElementById('lista-pessoas');
const erroPessoa = document.getElementById('erro-pessoa');

let turmas = [];

// Testemunhas e intervenientes que vão com a ocorrência
let pessoas = [];

// Os alunos escolhidos ficam guardados aqui, mesmo que o coordenador mude de turma.
// A chave é o número do aluno (id). O valor tem o nome, para o resumo.
const escolhidos = new Map();

function doisDigitos(numero) {
  return String(numero).padStart(2, '0');
}

// Data de hoje no formato ano-mês-dia, que é o que o servidor espera
function dataDeHoje() {
  const agora = new Date();
  return agora.getFullYear() + '-' + doisDigitos(agora.getMonth() + 1) + '-' + doisDigitos(agora.getDate());
}

// Hora de agora no formato horas:minutos
function horaDeAgora() {
  const agora = new Date();
  return doisDigitos(agora.getHours()) + ':' + doisDigitos(agora.getMinutes());
}

// A ocorrência costuma ser registada logo depois de acontecer. O coordenador muda se for preciso.
function preencherDataEHora() {
  data.max = dataDeHoje();
  data.value = dataDeHoje();
  hora.value = horaDeAgora();
}

function mostrarResumo() {
  if (escolhidos.size === 0) {
    resumo.textContent = 'Nenhum aluno escolhido.';
    return;
  }
  const nomes = [...escolhidos.values()].map((a) => a.nome).join(', ');
  resumo.textContent = 'Alunos escolhidos (' + escolhidos.size + '): ' + nomes + '.';
}

// Uma linha por pessoa, com um botão para a tirar da lista
function mostrarPessoas() {
  listaPessoas.replaceChildren();
  pessoas.forEach((p, posicao) => {
    const tirar = criar('button', 'Tirar', 'botao botao-secundario');
    tirar.type = 'button';
    tirar.setAttribute('aria-label', 'Tirar ' + p.nome);
    tirar.addEventListener('click', () => {
      pessoas.splice(posicao, 1);
      mostrarPessoas();
      pessoaNome.focus();
    });
    const linha = criar('li', p.tipo + ': ' + p.nome + ' (' + p.funcao + ') ');
    linha.append(tirar);
    listaPessoas.append(linha);
  });
}

function acrescentarPessoa() {
  esconder(erroPessoa);
  const nome = pessoaNome.value.trim();
  if (nome.length < 2) {
    mostrarErro(erroPessoa, 'Escreve o nome da pessoa.');
    pessoaNome.focus();
    return;
  }
  pessoas.push({ nome, funcao: pessoaFuncao.value, tipo: pessoaTipo.value });
  pessoaNome.value = '';
  mostrarPessoas();
  pessoaNome.focus();
}

botaoPessoa.addEventListener('click', acrescentarPessoa);

// Enter no nome acrescenta a pessoa, em vez de registar a ocorrência
pessoaNome.addEventListener('keydown', (evento) => {
  if (evento.key === 'Enter') {
    evento.preventDefault();
    acrescentarPessoa();
  }
});

function preencherTurmas() {
  turmaForm.replaceChildren();
  turmas.forEach((t) => {
    const opcao = criar('option', textoDaTurma(t));
    opcao.value = String(t.id);
    turmaForm.append(opcao);
  });
}

// Mostra os alunos da turma escolhida, cada um com uma caixa para marcar
async function mostrarAlunos() {
  esconder(erroAlunos);
  listaAlunos.replaceChildren();
  semAlunos.hidden = true;
  const turmaPedida = turmaForm.value;
  if (!turmaPedida) return;
  try {
    const alunos = await Api.alunos(turmaPedida);
    // Se o coordenador mudou de turma enquanto esperava, esta resposta já não serve
    if (turmaPedida !== turmaForm.value) return;
    semAlunos.hidden = alunos.length > 0;
    alunos.forEach((a) => {
      const caixa = criar('input');
      caixa.type = 'checkbox';
      caixa.value = String(a.id);
      caixa.dataset.nome = a.nome;
      caixa.checked = escolhidos.has(a.id);
      const texto = criar('span', a.nome);
      texto.append(criar('small', 'Processo ' + a.numeroProcesso));
      const etiqueta = criar('label', undefined, 'escolha');
      etiqueta.append(caixa, texto);
      listaAlunos.append(etiqueta);
    });
  } catch (e) {
    mostrarErro(erroAlunos, mensagemDe(e));
  }
}

turmaForm.addEventListener('change', mostrarAlunos);

// Marcar ou desmarcar um aluno
listaAlunos.addEventListener('change', (evento) => {
  const caixa = evento.target;
  const id = Number(caixa.value);
  if (caixa.checked) {
    escolhidos.set(id, { nome: caixa.dataset.nome });
  } else {
    escolhidos.delete(id);
  }
  mostrarResumo();
});

formulario.addEventListener('submit', async (evento) => {
  evento.preventDefault();
  esconder(erroForm);
  esconder(sucesso);
  marcarInvalidos([data, hora, descricao], false);

  // Confirma os campos antes de falar com o servidor. O servidor confirma outra vez.
  const mensagens = [];
  const invalidos = [];
  if (escolhidos.size === 0) {
    mensagens.push('Escolhe pelo menos um aluno.');
  }
  if (!data.value) {
    invalidos.push(data);
    mensagens.push('Escreve a data.');
  }
  if (!hora.value) {
    invalidos.push(hora);
    mensagens.push('Escreve a hora.');
  }
  if (data.value && hora.value && new Date(data.value + 'T' + hora.value) > new Date()) {
    invalidos.push(data, hora);
    mensagens.push('A data e a hora não podem estar no futuro. Escreve quando a ocorrência aconteceu.');
  }
  const texto = descricao.value.trim();
  if (texto.length < 10 || texto.length > 2000) {
    invalidos.push(descricao);
    mensagens.push('Descreve o que aconteceu, com 10 a 2000 caracteres.');
  }
  if (pessoaNome.value.trim()) {
    mensagens.push('Escreveste um nome mas não o acrescentaste. Carrega em Acrescentar pessoa ou apaga o nome.');
  }
  if (mensagens.length > 0) {
    marcarInvalidos(invalidos, true);
    mostrarErro(erroForm, mensagens.join(' '));
    const primeiraCaixa = listaAlunos.querySelector('input');
    (escolhidos.size === 0 ? (primeiraCaixa || turmaForm) : (invalidos[0] || pessoaNome)).focus();
    return;
  }

  const botao = formulario.querySelector('button[type="submit"]');
  botao.disabled = true;
  try {
    const quantos = escolhidos.size;
    await Api.criarOcorrencia({
      data: data.value,
      hora: hora.value,
      descricao: texto,
      alunoIds: [...escolhidos.keys()],
      pessoas
    });
    escolhidos.clear();
    pessoas = [];
    mostrarPessoas();
    descricao.value = '';
    preencherDataEHora();
    mostrarResumo();
    await mostrarAlunos();
    mostrarSucesso(sucesso, quantos === 1 ? 'Ocorrência registada com 1 aluno.' : 'Ocorrência registada com ' + quantos + ' alunos.');
    turmaForm.focus();
  } catch (e) {
    mostrarErro(erroForm, mensagemDe(e));
  } finally {
    botao.disabled = false;
  }
});

// Cancelar limpa tudo. O navegador volta a pôr a primeira turma, por isso a lista refaz-se depois.
formulario.addEventListener('reset', () => {
  escolhidos.clear();
  pessoas = [];
  mostrarPessoas();
  esconder(erroPessoa);
  mostrarResumo();
  esconder(erroForm);
  esconder(sucesso);
  marcarInvalidos([data, hora, descricao], false);
  setTimeout(() => {
    preencherDataEHora();
    mostrarAlunos();
  }, 0);
});

const eu = await iniciarPagina();
if (eu) {
  const podeRegistar = eu.perfil === PERFIL_COORDENADOR;
  notaPerfil.hidden = podeRegistar;
  if (podeRegistar) {
    try {
      turmas = await Api.turmas();
    } catch (e) {
      mostrarErro(erroPagina, mensagemDe(e));
    }
    if (turmas.length === 0) {
      // Se houve erro, a mensagem de erro já explica. Se não houve, ainda não há turmas.
      if (erroPagina.hidden) semTurmas.hidden = false;
    } else {
      blocoForm.hidden = false;
      preencherTurmas();
      preencherDataEHora();
      mostrarResumo();
      await mostrarAlunos();
    }
  }
}
