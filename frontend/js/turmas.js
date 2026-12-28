import { Api, iniciarPagina, criar, mostrarErro, esconder, marcarInvalidos, mostrarSucesso, mensagemDe, PERFIL_ADMIN } from './comum.js';

const corpoTabela = document.getElementById('corpo-turmas');
const cabecalhoEditar = document.getElementById('cab-editar');
const vazio = document.getElementById('sem-turmas');
const caixaTabela = document.getElementById('caixa-turmas');
const erroLista = document.getElementById('erro-lista');
const formulario = document.getElementById('form-turma');
const blocoForm = document.getElementById('bloco-turma');
const tituloForm = document.getElementById('titulo-turma');
const notaPerfil = document.getElementById('nota-perfil');
const erroForm = document.getElementById('erro-turma');
const sucesso = document.getElementById('sucesso-turma');
const botaoGravar = formulario.querySelector('button[type="submit"]');
const botaoCancelar = formulario.querySelector('button[type="reset"]');
const campos = ['nome', 'turno', 'curso', 'classe'].map((id) => document.getElementById(id));

// Só o administrador vê o botão Editar. O servidor confirma o perfil outra vez em cada pedido.
let podeEditar = false;
// Número da turma que está no formulário. Com null, o formulário cria uma turma nova.
let editandoId = null;
// Fica verdadeiro quando se carrega em Cancelar, para o foco voltar ao botão Editar dessa turma.
let cancelou = false;

async function mostrarTurmas() {
  esconder(erroLista);
  cabecalhoEditar.hidden = !podeEditar;
  try {
    const turmas = await Api.turmas();
    corpoTabela.replaceChildren();
    caixaTabela.hidden = turmas.length === 0;
    vazio.hidden = turmas.length > 0;
    turmas.forEach((t) => {
      const linha = criar('tr');
      linha.append(criar('th', t.nome), criar('td', t.turno), criar('td', t.curso), criar('td', t.classe));
      linha.firstChild.scope = 'row';
      const celula = criar('td');
      const ligacao = criar('a', 'Ver alunos');
      ligacao.href = 'alunos.html?turma=' + encodeURIComponent(t.id);
      ligacao.setAttribute('aria-label', 'Ver alunos da turma ' + t.nome);
      celula.append(ligacao);
      linha.append(celula);
      if (podeEditar) {
        const botao = criar('button', 'Editar', 'botao botao-secundario');
        botao.type = 'button';
        botao.dataset.turma = t.id;
        botao.setAttribute('aria-label', 'Editar a turma ' + t.nome);
        botao.addEventListener('click', () => comecarEdicao(t));
        const celulaEditar = criar('td');
        celulaEditar.append(botao);
        linha.append(celulaEditar);
      }
      corpoTabela.append(linha);
    });
  } catch (e) {
    mostrarErro(erroLista, mensagemDe(e));
  }
}

// O formulário volta a criar turmas novas
function modoCriar() {
  editandoId = null;
  tituloForm.textContent = 'Criar turma';
  botaoGravar.textContent = 'Criar turma';
}

// O formulário passa a editar a turma escolhida, com os campos já preenchidos
function comecarEdicao(t) {
  editandoId = t.id;
  tituloForm.textContent = 'Editar a turma ' + t.nome;
  botaoGravar.textContent = 'Guardar alterações';
  campos[0].value = t.nome;
  campos[1].value = t.turno;
  campos[2].value = t.curso;
  campos[3].value = t.classe;
  esconder(erroForm);
  esconder(sucesso);
  marcarInvalidos(campos, false);
  campos[0].focus();
}

function focarEditar(id) {
  const botao = corpoTabela.querySelector('button[data-turma="' + String(id) + '"]');
  if (botao) botao.focus();
}

formulario.addEventListener('submit', async (evento) => {
  evento.preventDefault();
  esconder(erroForm);
  esconder(sucesso);
  marcarInvalidos(campos, false);

  const vazios = campos.filter((c) => !c.value.trim());
  if (vazios.length > 0) {
    marcarInvalidos(vazios, true);
    mostrarErro(erroForm, 'Todos os campos são obrigatórios. Preenche os que estão marcados.');
    vazios[0].focus();
    return;
  }

  const dados = {
    nome: campos[0].value.trim(),
    turno: campos[1].value,
    curso: campos[2].value.trim(),
    classe: campos[3].value.trim()
  };
  const id = editandoId;
  botaoGravar.disabled = true;
  try {
    if (id === null) {
      await Api.criarTurma(dados);
    } else {
      await Api.editarTurma(id, dados);
    }
    formulario.reset();
    mostrarSucesso(sucesso, id === null ? 'Turma criada.' : 'Turma guardada.');
    await mostrarTurmas();
    if (id === null) {
      campos[0].focus();
    } else {
      focarEditar(id);
    }
  } catch (e) {
    mostrarErro(erroForm, mensagemDe(e));
  } finally {
    botaoGravar.disabled = false;
  }
});

botaoCancelar.addEventListener('click', () => {
  cancelou = true;
});

formulario.addEventListener('reset', () => {
  const voltarA = cancelou ? editandoId : null;
  cancelou = false;
  modoCriar();
  esconder(erroForm);
  marcarInvalidos(campos, false);
  if (voltarA !== null) focarEditar(voltarA);
});

const eu = await iniciarPagina();
if (eu) {
  podeEditar = eu.perfil === PERFIL_ADMIN;
  blocoForm.hidden = !podeEditar;
  notaPerfil.hidden = podeEditar;
  await mostrarTurmas();
}
