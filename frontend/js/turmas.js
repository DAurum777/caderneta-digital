import { Api, iniciarPagina, criar, mostrarErro, esconder, marcarInvalidos, mostrarSucesso, mensagemDe, PERFIL_ADMIN } from './comum.js';

const corpoTabela = document.getElementById('corpo-turmas');
const vazio = document.getElementById('sem-turmas');
const caixaTabela = document.getElementById('caixa-turmas');
const erroLista = document.getElementById('erro-lista');
const formulario = document.getElementById('form-turma');
const blocoForm = document.getElementById('bloco-turma');
const notaPerfil = document.getElementById('nota-perfil');
const erroForm = document.getElementById('erro-turma');
const sucesso = document.getElementById('sucesso-turma');
const campos = ['nome', 'turno', 'curso', 'classe'].map((id) => document.getElementById(id));

async function mostrarTurmas() {
  esconder(erroLista);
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
      corpoTabela.append(linha);
    });
  } catch (e) {
    mostrarErro(erroLista, mensagemDe(e));
  }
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

  const botao = formulario.querySelector('button[type="submit"]');
  botao.disabled = true;
  try {
    await Api.criarTurma({
      nome: campos[0].value.trim(),
      turno: campos[1].value,
      curso: campos[2].value.trim(),
      classe: campos[3].value.trim()
    });
    formulario.reset();
    mostrarSucesso(sucesso, 'Turma criada.');
    await mostrarTurmas();
    campos[0].focus();
  } catch (e) {
    mostrarErro(erroForm, mensagemDe(e));
  } finally {
    botao.disabled = false;
  }
});

formulario.addEventListener('reset', () => {
  esconder(erroForm);
  marcarInvalidos(campos, false);
});

const eu = await iniciarPagina();
if (eu) {
  const podeCriar = eu.perfil === PERFIL_ADMIN;
  blocoForm.hidden = !podeCriar;
  notaPerfil.hidden = podeCriar;
  await mostrarTurmas();
}
