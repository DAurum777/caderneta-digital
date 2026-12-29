import { Api, iniciarPagina, criar, mostrarErro, esconder, mensagemDe, textoDaTurma, PERFIL_COORDENADOR } from './comum.js';

const erroPagina = document.getElementById('erro-pagina');
const semTurmas = document.getElementById('sem-turmas');
const bloco = document.getElementById('bloco-escolha');
const turmaEscolha = document.getElementById('turma-historico');
const alunoEscolha = document.getElementById('aluno-historico');
const semAlunos = document.getElementById('sem-alunos');
const zona = document.getElementById('zona-historico');

let podeRegistar = false;
// Os encarregados do aluno escolhido (nenhum, um ou dois)
let seus = [];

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

// Hoje no formato ano-mês-dia
function dataDeHoje() {
  const agora = new Date();
  const dois = (n) => String(n).padStart(2, '0');
  return agora.getFullYear() + '-' + dois(agora.getMonth() + 1) + '-' + dois(agora.getDate());
}

// Um campo com o seu título. O id junta o número da ocorrência, para não se repetir
function campo(titulo, entrada, id) {
  entrada.id = id;
  const etiqueta = criar('label', titulo);
  etiqueta.htmlFor = id;
  const caixa = criar('div', undefined, 'campo');
  caixa.append(etiqueta, entrada);
  return caixa;
}

// O formulário de um contacto, dentro do cartão da ocorrência
function formularioDeContacto(o) {
  const formulario = criar('form');
  formulario.noValidate = true;

  const data = criar('input');
  data.type = 'date';
  data.min = o.data;
  data.max = dataDeHoje();
  data.value = dataDeHoje();

  const quem = criar('select');
  seus.forEach((e) => {
    const escolha = criar('option', e.nome + ' (' + e.contacto + ')');
    escolha.value = String(e.id);
    quem.append(escolha);
  });

  const modo = criar('select');
  ['Telefone', 'Mensagem', 'Reunião'].forEach((m) => modo.append(criar('option', m)));

  const resumo = criar('textarea');
  resumo.rows = 3;
  resumo.maxLength = 2000;

  const erro = criar('div', undefined, 'erro');
  erro.setAttribute('role', 'alert');
  erro.hidden = true;
  erro.append(criar('span', '', 'erro-texto'));

  const botao = criar('button', 'Registar contacto', 'botao botao-principal');
  botao.type = 'submit';

  formulario.append(
    campo('Quem foi contactado', quem, 'quem-' + o.id),
    campo('Data do contacto', data, 'data-' + o.id),
    campo('Modo', modo, 'modo-' + o.id),
    campo('Resumo da conversa', resumo, 'resumo-' + o.id),
    erro,
    botao
  );

  formulario.addEventListener('submit', async (evento) => {
    evento.preventDefault();
    esconder(erro);
    if (!data.value || resumo.value.trim().length < 5) {
      mostrarErro(erro, 'Escolhe a data e escreve um resumo com pelo menos 5 caracteres.');
      return;
    }
    botao.disabled = true;
    try {
      await Api.criarContacto({
        ocorrenciaId: o.id,
        alunoId: Number(alunoEscolha.value),
        encarregadoId: Number(quem.value),
        data: data.value,
        modo: modo.value,
        resumo: resumo.value.trim()
      });
      await mostrarHistorico();
    } catch (e) {
      mostrarErro(erro, mensagemDe(e));
      botao.disabled = false;
    }
  });
  return formulario;
}

// Diz se o encarregado já foi contactado, mostra os contactos e deixa registar outro
function juntarContactos(cartao, o) {
  cartao.append(criar('h3', 'Contacto com o encarregado'));
  cartao.append(criar('p', o.contactos.length > 0 ? 'Encarregado já contactado.' : 'Encarregado ainda não contactado.'));
  if (o.contactos.length > 0) {
    const lista = criar('ul');
    o.contactos.forEach((c) => {
      lista.append(criar('li', dataLegivel(c.data) + ', ' + c.modo + ' com ' + c.encarregado + ': ' + c.resumo));
    });
    cartao.append(lista);
  }
  if (!podeRegistar) return;
  if (seus.length === 0) {
    cartao.append(criar('p', 'Para registar um contacto, regista primeiro o encarregado na página Alunos.', 'ajuda'));
    return;
  }
  cartao.append(formularioDeContacto(o));
}

// Uma caixa por ocorrência, com as pessoas, os contactos e as medidas dentro
function cartaoDaOcorrencia(o) {
  const cartao = criar('article', undefined, 'cartao');
  cartao.append(criar('h2', dataLegivel(o.data) + ' às ' + o.hora));
  cartao.append(criar('p', o.descricao));
  juntarPessoas(cartao, 'Testemunhas', o.pessoas.filter((p) => p.tipo === 'Testemunha'));
  juntarPessoas(cartao, 'Intervenientes', o.pessoas.filter((p) => p.tipo === 'Interveniente'));
  juntarContactos(cartao, o);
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
    const encarregados = await Api.encarregados();
    // Se o utilizador mudou de aluno enquanto esperava, esta resposta já não serve
    if (pedido !== alunoEscolha.value) return;
    seus = encarregados.filter((e) => e.alunoIds.includes(Number(pedido)));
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
  podeRegistar = eu.perfil === PERFIL_COORDENADOR;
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
