import { Api, iniciarPagina, criar, mostrarErro, esconder, marcarInvalidos, mostrarSucesso, mensagemDe, textoDaTurma, PERFIL_COORDENADOR } from './comum.js';

const filtro = document.getElementById('filtro-turma');
const corpoTabela = document.getElementById('corpo-alunos');
const caixaTabela = document.getElementById('caixa-alunos');
const vazio = document.getElementById('sem-alunos');
const semResultados = document.getElementById('sem-resultados');
const blocoProcura = document.getElementById('bloco-procura');
const procurar = document.getElementById('procurar-aluno');
const semTurmas = document.getElementById('sem-turmas');
const erroLista = document.getElementById('erro-lista');
const legenda = document.getElementById('legenda');
const formulario = document.getElementById('form-aluno');
const blocoForm = document.getElementById('bloco-aluno');
const notaPerfil = document.getElementById('nota-perfil');
const erroForm = document.getElementById('erro-aluno');
const sucesso = document.getElementById('sucesso-aluno');
const nome = document.getElementById('nome');
const processo = document.getElementById('numero-processo');
const turmaForm = document.getElementById('turma-aluno');

const blocoEncarregado = document.getElementById('bloco-encarregado');
const formEncarregado = document.getElementById('form-encarregado');
const encarregadoEscolha = document.getElementById('encarregado');
const camposNovo = document.getElementById('campos-novo');
const encarregadoNome = document.getElementById('encarregado-nome');
const encarregadoContacto = document.getElementById('encarregado-contacto');
const listaEducandos = document.getElementById('lista-educandos');
const erroEncarregado = document.getElementById('erro-encarregado');
const sucessoEncarregado = document.getElementById('sucesso-encarregado');

let turmas = [];
let podeRegistar = false;
// Os alunos e os encarregados da turma escolhida. A procura por nome filtra estas listas sem falar com o servidor.
let alunosDaTurma = [];
let encarregadosDaTurma = [];

// Tira os acentos e as maiúsculas, para a procura não os distinguir
function simplificar(texto) {
  return texto.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
}

function preencherTurmas(select) {
  select.replaceChildren();
  turmas.forEach((t) => {
    const opcao = criar('option', textoDaTurma(t));
    opcao.value = String(t.id);
    select.append(opcao);
  });
}

async function mostrarAlunos() {
  esconder(erroLista);
  if (!filtro.value) return;
  const turma = turmas.find((t) => String(t.id) === filtro.value);
  legenda.textContent = 'Alunos da turma ' + turma.nome;
  const pedida = filtro.value;
  try {
    const alunos = await Api.alunos(pedida);
    const encarregados = await Api.encarregados();
    // Se a turma mudou enquanto esperava, esta resposta já não serve
    if (pedida !== filtro.value) return;
    mostrarEncarregados(alunos, encarregados);
    alunosDaTurma = alunos;
    encarregadosDaTurma = encarregados;
    desenharTabela();
  } catch (e) {
    mostrarErro(erroLista, mensagemDe(e));
  }
}

// Desenha a tabela só com os alunos cujo nome tem o texto escrito na procura
function desenharTabela() {
  const texto = simplificar(procurar.value.trim());
  const visiveis = alunosDaTurma.filter((a) => simplificar(a.nome).includes(texto));
  corpoTabela.replaceChildren();
  blocoProcura.hidden = alunosDaTurma.length === 0;
  caixaTabela.hidden = visiveis.length === 0;
  vazio.hidden = alunosDaTurma.length > 0;
  semResultados.hidden = alunosDaTurma.length === 0 || visiveis.length > 0;
  visiveis.forEach((a) => {
    const linha = criar('tr');
    const processoCelula = criar('th', a.numeroProcesso);
    processoCelula.scope = 'row';
    linha.append(processoCelula, criar('td', a.nome), celulaDosEncarregados(a, encarregadosDaTurma));
    corpoTabela.append(linha);
  });
}

// Os encarregados de um aluno. O coordenador tem um botão para retirar cada um
function celulaDosEncarregados(aluno, encarregados) {
  const celula = criar('td');
  const seus = encarregados.filter((e) => e.alunoIds.includes(aluno.id));
  if (seus.length === 0) {
    celula.textContent = 'Por registar';
    return celula;
  }
  seus.forEach((e) => {
    const linha = criar('div', e.nome + ' (' + e.contacto + ') ');
    if (podeRegistar) {
      const botao = criar('button', 'Retirar', 'botao botao-secundario');
      botao.type = 'button';
      botao.setAttribute('aria-label', 'Retirar ' + e.nome + ' de ' + aluno.nome);
      botao.addEventListener('click', async () => {
        esconder(erroLista);
        botao.disabled = true;
        try {
          await Api.retirarEncarregado(e.id, aluno.id);
          await mostrarAlunos();
        } catch (erro) {
          mostrarErro(erroLista, mensagemDe(erro));
          botao.disabled = false;
        }
      });
      linha.append(botao);
    }
    celula.append(linha);
  });
  return celula;
}

// Preenche a lista de encarregados e as caixas dos alunos da turma
function mostrarEncarregados(alunos, encarregados) {
  blocoEncarregado.hidden = !podeRegistar || alunos.length === 0;
  const escolhido = encarregadoEscolha.value;
  const novo = criar('option', 'Novo encarregado');
  novo.value = '';
  encarregadoEscolha.replaceChildren(novo);
  encarregados.forEach((e) => {
    const opcao = criar('option', e.nome + ' (' + e.contacto + ')');
    opcao.value = String(e.id);
    encarregadoEscolha.append(opcao);
  });
  encarregadoEscolha.value = escolhido;
  camposNovo.hidden = encarregadoEscolha.value !== '';

  listaEducandos.replaceChildren();
  alunos.forEach((a) => {
    const caixa = criar('input');
    caixa.type = 'checkbox';
    caixa.value = String(a.id);
    const texto = criar('span', a.nome);
    texto.append(criar('small', 'Processo ' + a.numeroProcesso));
    const etiqueta = criar('label', undefined, 'escolha');
    etiqueta.append(caixa, texto);
    listaEducandos.append(etiqueta);
  });
}

// Os campos do nome e do contacto só aparecem para um encarregado novo
encarregadoEscolha.addEventListener('change', () => {
  camposNovo.hidden = encarregadoEscolha.value !== '';
});

formEncarregado.addEventListener('submit', async (evento) => {
  evento.preventDefault();
  esconder(erroEncarregado);
  esconder(sucessoEncarregado);
  marcarInvalidos([encarregadoNome, encarregadoContacto], false);
  const id = encarregadoEscolha.value ? Number(encarregadoEscolha.value) : null;
  const alunoIds = [...listaEducandos.querySelectorAll('input:checked')].map((c) => Number(c.value));

  const vazios = id ? [] : [encarregadoNome, encarregadoContacto].filter((c) => !c.value.trim());
  if (vazios.length > 0 || alunoIds.length === 0) {
    marcarInvalidos(vazios, true);
    mostrarErro(erroEncarregado, vazios.length > 0 ? 'Escreve o nome e o contacto.' : 'Marca pelo menos um aluno.');
    return;
  }

  const botao = formEncarregado.querySelector('button[type="submit"]');
  botao.disabled = true;
  try {
    await Api.guardarEncarregado({
      id,
      nome: encarregadoNome.value.trim(),
      contacto: encarregadoContacto.value.trim(),
      alunoIds
    });
    formEncarregado.reset();
    encarregadoEscolha.value = '';
    await mostrarAlunos();
    mostrarSucesso(sucessoEncarregado, 'Encarregado guardado.');
  } catch (e) {
    mostrarErro(erroEncarregado, mensagemDe(e));
  } finally {
    botao.disabled = false;
  }
});

procurar.addEventListener('input', desenharTabela);

filtro.addEventListener('change', () => {
  procurar.value = '';
  const endereco = new URL(window.location.href);
  endereco.searchParams.set('turma', filtro.value);
  window.history.replaceState(null, '', endereco);
  mostrarAlunos();
});

formulario.addEventListener('submit', async (evento) => {
  evento.preventDefault();
  esconder(erroForm);
  esconder(sucesso);
  const campos = [nome, processo, turmaForm];
  marcarInvalidos(campos, false);

  const vazios = campos.filter((c) => !c.value.trim());
  if (vazios.length > 0) {
    marcarInvalidos(vazios, true);
    mostrarErro(erroForm, 'Todos os campos são obrigatórios. Preenche os que estão marcados.');
    vazios[0].focus();
    return;
  }

  const botao = formulario.querySelector('button[type="submit"]');
  botao.disabled = true;
  try {
    await Api.criarAluno({
      numeroProcesso: processo.value.trim(),
      nome: nome.value.trim(),
      turmaId: Number(turmaForm.value)
    });
    const turmaGravada = turmaForm.value;
    formulario.reset();
    turmaForm.value = turmaGravada;
    mostrarSucesso(sucesso, 'Aluno registado.');
    filtro.value = turmaGravada;
    procurar.value = '';
    await mostrarAlunos();
    nome.focus();
  } catch (e) {
    mostrarErro(erroForm, mensagemDe(e));
    if (e.estado === 400) marcarInvalidos([processo], true);
  } finally {
    botao.disabled = false;
  }
});

formulario.addEventListener('reset', () => {
  esconder(erroForm);
  marcarInvalidos([nome, processo, turmaForm], false);
});

const eu = await iniciarPagina();
if (eu) {
  try {
    turmas = await Api.turmas();
  } catch (e) {
    mostrarErro(erroLista, mensagemDe(e));
  }
  podeRegistar = eu.perfil === PERFIL_COORDENADOR;
  blocoForm.hidden = !podeRegistar;
  notaPerfil.hidden = podeRegistar;

  if (turmas.length === 0) {
    semTurmas.hidden = false;
    document.getElementById('area-lista').hidden = true;
    blocoForm.hidden = true;
  } else {
    preencherTurmas(filtro);
    preencherTurmas(turmaForm);
    const pedida = new URLSearchParams(window.location.search).get('turma');
    if (pedida && turmas.some((t) => String(t.id) === pedida)) {
      filtro.value = pedida;
      turmaForm.value = pedida;
    }
    await mostrarAlunos();
  }
}
