import { Api, iniciarPagina, criar, mostrarErro, esconder, mostrarSucesso, mensagemDe, textoDaTurma, PERFIL_COORDENADOR } from './comum.js';

const erroPagina = document.getElementById('erro-pagina');
const sucesso = document.getElementById('sucesso-medida');
const notaPerfil = document.getElementById('nota-perfil');
const semTurmas = document.getElementById('sem-turmas');
const bloco = document.getElementById('bloco-escolha');
const turmaEscolha = document.getElementById('turma-medidas');
const alunoEscolha = document.getElementById('aluno-medidas');
const semAlunos = document.getElementById('sem-alunos');
const zona = document.getElementById('zona-medidas');

// Só o coordenador vê os campos e os botões. O servidor confirma outra vez
let podeMudar = false;

// A data chega como 2026-12-29 e mostra-se como 29/12/2026
function dataLegivel(data) {
  return data.split('-').reverse().join('/');
}

function opcao(texto, valor) {
  const o = criar('option', texto);
  o.value = valor;
  return o;
}

// Faz um pedido ao servidor, mostra o resultado e volta a pedir a lista
async function guardarEMostrar(botao, pedido, mensagem) {
  esconder(erroPagina);
  esconder(sucesso);
  botao.disabled = true;
  try {
    await pedido();
    await mostrarOcorrencias();
    mostrarSucesso(sucesso, mensagem);
  } catch (e) {
    // Se só uma parte ficou gravada, a lista mostra o que ficou
    await mostrarOcorrencias().catch(() => { botao.disabled = false; });
    mostrarErro(erroPagina, mensagemDe(e));
    erroPagina.scrollIntoView({ block: 'center' });
  }
}

// Uma medida da lista, com o botão que muda o estado
function linhaDaMedida(m) {
  const linha = criar('li', m.descricao + ' (' + m.estado + ', ' + dataLegivel(m.data) + ') ');
  if (!podeMudar) return linha;
  const novo = m.estado === 'Pendente' ? 'Cumprida' : 'Pendente';
  const botao = criar('button', 'Marcar como ' + novo.toLowerCase(), 'botao botao-secundario');
  botao.type = 'button';
  botao.addEventListener('click', () => {
    guardarEMostrar(botao, () => Api.mudarMedida(m.id, novo), 'A medida ficou como ' + novo.toLowerCase() + '.');
  });
  linha.append(botao);
  return linha;
}

// O formulário que regista uma medida nesta ocorrência
function formularioDaMedida(ocorrencia, alunoId) {
  const ocorrenciaId = ocorrencia.id;
  const formulario = criar('form');
  formulario.noValidate = true;
  const campo = criar('div', undefined, 'campo');
  const etiqueta = criar('label', 'Nova medida');
  etiqueta.htmlFor = 'medida-' + ocorrenciaId;
  const texto = criar('input');
  texto.id = 'medida-' + ocorrenciaId;
  texto.maxLength = 2000;
  campo.append(etiqueta, texto);
  const botao = criar('button', 'Registar medida', 'botao botao-principal');
  botao.type = 'submit';
  formulario.append(campo);

  // Uma caixa por cada colega que esteve na mesma ocorrência
  const colegas = ocorrencia.alunos.filter((a) => a.id !== alunoId);
  const caixas = [];
  if (colegas.length > 0) {
    const grupo = criar('fieldset');
    grupo.append(criar('legend', 'Incluir também: '));
    const lista = criar('div', undefined, 'escolha-alunos');
    colegas.forEach((a) => {
      const caixa = criar('input');
      caixa.type = 'checkbox';
      caixa.value = String(a.id);
      const rotulo = criar('label', undefined, 'escolha');
      rotulo.append(caixa, criar('span', a.nome));
      lista.append(rotulo);
      caixas.push(caixa);
    });
    grupo.append(lista);
    formulario.append(grupo);
  }
  formulario.append(botao);

  formulario.addEventListener('submit', (evento) => {
    evento.preventDefault();
    const descricao = texto.value.trim();
    if (descricao.length < 5) {
      esconder(sucesso);
      mostrarErro(erroPagina, 'Descreve a medida com pelo menos 5 caracteres.');
      erroPagina.scrollIntoView({ block: 'center' });
      texto.focus();
      return;
    }
    const escolhidos = [alunoId, ...caixas.filter((c) => c.checked).map((c) => Number(c.value))];
    // Cada aluno fica com a sua medida, para cada um a cumprir em separado
    const registar = async () => {
      for (const id of escolhidos) {
        await Api.criarMedida({ ocorrenciaId, alunoId: id, descricao });
      }
    };
    const mensagem = escolhidos.length === 1 ? 'Medida registada.' : 'Medida registada para ' + escolhidos.length + ' alunos.';
    guardarEMostrar(botao, registar, mensagem);
  });
  return formulario;
}

// Uma caixa por ocorrência: o que aconteceu, as medidas e o formulário
function cartaoDaOcorrencia(o, alunoId) {
  const cartao = criar('article', undefined, 'cartao');
  cartao.append(criar('h2', dataLegivel(o.data) + ' às ' + o.hora));
  cartao.append(criar('p', o.descricao));
  if (o.medidas.length === 0) {
    cartao.append(criar('p', 'Sem medidas aplicadas.', 'ajuda'));
  } else {
    const lista = criar('ul');
    lista.append(...o.medidas.map(linhaDaMedida));
    cartao.append(lista);
  }
  if (podeMudar) cartao.append(formularioDaMedida(o, alunoId));
  return cartao;
}

async function mostrarOcorrencias() {
  const pedido = alunoEscolha.value;
  if (!pedido) {
    zona.replaceChildren();
    return;
  }
  const historico = await Api.historico(pedido);
  // Se o utilizador mudou de aluno enquanto esperava, esta resposta já não serve
  if (pedido !== alunoEscolha.value) return;
  if (historico.ocorrencias.length === 0) {
    zona.replaceChildren(criar('p', 'Este aluno não tem ocorrências. Regista primeiro uma na página Ocorrências.', 'vazio'));
    return;
  }
  zona.replaceChildren(...historico.ocorrencias.map((o) => cartaoDaOcorrencia(o, Number(pedido))));
}

async function mostrarAlunos() {
  esconder(erroPagina);
  esconder(sucesso);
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
alunoEscolha.addEventListener('change', async () => {
  esconder(erroPagina);
  esconder(sucesso);
  zona.replaceChildren();
  try {
    await mostrarOcorrencias();
  } catch (e) {
    mostrarErro(erroPagina, mensagemDe(e));
  }
});

const eu = await iniciarPagina();
if (eu) {
  podeMudar = eu.perfil === PERFIL_COORDENADOR;
  notaPerfil.hidden = podeMudar;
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
