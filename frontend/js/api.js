// Fala com a API do servidor. Todas as páginas usam este ficheiro.
//
// SIMULAR = true  : usa respostas de teste guardadas no navegador (não precisa de servidor nem de MySQL).
// SIMULAR = false : chama a API real. Está em false desde o #56, porque o #16 (entrar) e o #17 (turmas e alunos) já estão no main.
export const SIMULAR = false;

// Formato combinado na Sprint 4: respostas em JSON, erros como {"erro": "texto"} com 400, 401 ou 403.
export class ErroApi extends Error {
  constructor(estado, mensagem) {
    super(mensagem);
    this.estado = estado;
  }
}

const MENSAGENS = {
  0: 'Não foi possível ligar ao servidor. Confirma que ele está a correr e tenta outra vez.',
  400: 'Os dados enviados não estão certos. Confirma os campos e tenta outra vez.',
  401: 'A tua sessão terminou. Entra outra vez.',
  403: 'O teu perfil não tem permissão para fazer isto.',
  404: 'Não encontrámos o que pediste.',
  500: 'O servidor teve um problema. Tenta outra vez daqui a pouco.'
};

async function pedir(metodo, endereco, corpo) {
  const resposta = SIMULAR ? await simular(metodo, endereco, corpo) : await chamar(metodo, endereco, corpo);
  if (resposta.estado >= 200 && resposta.estado < 300) {
    return resposta.dados;
  }
  const mensagem = (resposta.dados && resposta.dados.erro) || MENSAGENS[resposta.estado] || MENSAGENS[500];
  throw new ErroApi(resposta.estado, mensagem);
}

async function chamar(metodo, endereco, corpo) {
  let r;
  try {
    r = await fetch(endereco, {
      method: metodo,
      headers: corpo ? { 'Content-Type': 'application/json' } : {},
      body: corpo ? JSON.stringify(corpo) : undefined
    });
  } catch (e) {
    return { estado: 0, dados: null };
  }
  let dados = null;
  try { dados = await r.json(); } catch (e) { /* resposta sem JSON */ }
  return { estado: r.status, dados };
}

// Endereços combinados com o Dário e o Noélio.
// Campos que o servidor usa: entrar {nomeUtilizador, palavraPasse}; eu {nome, perfil};
// turma {id, nome, turno, curso, classe}; aluno {id, numeroProcesso, nome, turmaId};
// ocorrência {data, hora, descricao, alunoIds}, com data 2026-12-15 e hora 10:30.
export const Api = {
  entrar: (utilizador, palavraPasse) => pedir('POST', '/api/entrar', { nomeUtilizador: utilizador, palavraPasse }),
  eu: () => pedir('GET', '/api/eu'),
  sair: () => pedir('POST', '/api/sair'),
  resumo: (de, ate) => pedir('GET', '/api/resumo?de=' + encodeURIComponent(de) + '&ate=' + encodeURIComponent(ate)),
  turmas: () => pedir('GET', '/api/turmas'),
  criarTurma: (turma) => pedir('POST', '/api/turmas', turma),
  editarTurma: (id, turma) => pedir('PUT', '/api/turmas/' + encodeURIComponent(id), turma),
  alunos: (turmaId) => pedir('GET', '/api/alunos?turma=' + encodeURIComponent(turmaId)),
  criarAluno: (aluno) => pedir('POST', '/api/alunos', aluno),
  encarregados: () => pedir('GET', '/api/encarregados'),
  guardarEncarregado: (encarregado) => pedir('POST', '/api/encarregados', encarregado),
  retirarEncarregado: (encarregadoId, alunoId) => pedir('DELETE', '/api/encarregados?encarregado=' + encarregadoId + '&aluno=' + alunoId),
  criarOcorrencia: (ocorrencia) => pedir('POST', '/api/ocorrencias', ocorrencia),
  criarContacto: (contacto) => pedir('POST', '/api/contactos', contacto),
  historico: (alunoId) => pedir('GET', '/api/historico?aluno=' + encodeURIComponent(alunoId)),
  criarMedida: (medida) => pedir('POST', '/api/medidas', medida),
  mudarMedida: (id, estado) => pedir('PUT', '/api/medidas/' + encodeURIComponent(id), { estado })
};

/* ------------------------------------------------------------------
   Respostas de teste (só com SIMULAR = true). Dados fictícios.
   Contas iguais às do seed.sql: ver docs/modelo-de-dados.md.
------------------------------------------------------------------ */

const CONTAS = {
  administrador: { palavra: 'PALAVRA1', nome: 'Administrador de teste', perfil: 'Administrador' },
  coordenador: { palavra: 'PALAVRA2', nome: 'Coordenador de teste', perfil: 'Coordenador de turno' },
  direccao: { palavra: 'PALAVRA3', nome: 'Direcção de teste', perfil: 'Direcção' }
};

function estadoInicial() {
  return {
    utilizador: null,
    proximo: 100,
    turmas: [
      { id: 1, nome: '10A', turno: 'Manhã', curso: 'Informática', classe: '10.ª' },
      { id: 2, nome: '10B', turno: 'Tarde', curso: 'Informática', classe: '10.ª' },
      { id: 3, nome: '11A', turno: 'Manhã', curso: 'Electricidade', classe: '11.ª' }
    ],
    alunos: [
      { id: 1, numeroProcesso: '2026010', nome: 'Carlos Domingos', turmaId: 1 },
      { id: 2, numeroProcesso: '2026011', nome: 'João Pedro Manuel', turmaId: 1 },
      { id: 3, numeroProcesso: '2026012', nome: 'Helder Sousa', turmaId: 1 },
      { id: 4, numeroProcesso: '2026013', nome: 'Maria Fernandes', turmaId: 2 },
      { id: 5, numeroProcesso: '2026014', nome: 'Teresa Gomes', turmaId: 1 }
    ]
  };
}

function ler() {
  try {
    const guardado = sessionStorage.getItem('caderneta-simulacao');
    if (guardado) return JSON.parse(guardado);
  } catch (e) { /* sem armazenamento: começa de novo */ }
  return estadoInicial();
}

function guardar(estado) {
  try { sessionStorage.setItem('caderneta-simulacao', JSON.stringify(estado)); } catch (e) { /* ignora */ }
}

const pausa = () => new Promise((fim) => setTimeout(fim, 150));
const resp = (estado, dados) => ({ estado, dados });
const erro = (estado, texto) => resp(estado, { erro: texto });

async function simular(metodo, endereco, corpo) {
  await pausa();
  const estado = ler();
  const [caminho, consulta] = endereco.split('?');
  const pedido = metodo + ' ' + caminho;

  if (pedido === 'POST /api/entrar') {
    const nome = String((corpo && corpo.nomeUtilizador) || '').trim();
    const senha = String((corpo && corpo.palavraPasse) || '');
    if (!nome || !senha) return erro(400, 'Escreve o utilizador e a palavra-passe.');
    const conta = CONTAS[nome];
    if (!conta || conta.palavra !== senha) {
      return erro(401, 'Utilizador ou palavra-passe incorrectos. Confirma os dados e tenta outra vez.');
    }
    estado.utilizador = nome;
    guardar(estado);
    return resp(200, { nome: conta.nome, perfil: conta.perfil });
  }

  if (pedido === 'POST /api/sair') {
    estado.utilizador = null;
    guardar(estado);
    return resp(200, { ok: true });
  }

  if (!estado.utilizador) return erro(401, 'Entra primeiro para ver esta página.');
  const conta = CONTAS[estado.utilizador];

  if (pedido === 'GET /api/eu') return resp(200, { nome: conta.nome, perfil: conta.perfil });
  if (pedido === 'GET /api/turmas') return resp(200, estado.turmas);

  if (pedido === 'POST /api/turmas') {
    if (conta.perfil !== 'Administrador') return erro(403, 'Só o administrador pode criar turmas.');
    const t = corpo || {};
    if (!t.nome || !t.turno || !t.curso || !t.classe) return erro(400, 'Preenche o nome, o turno, o curso e a classe da turma.');
    const turma = { id: estado.proximo++, nome: t.nome, turno: t.turno, curso: t.curso, classe: t.classe };
    estado.turmas.push(turma);
    guardar(estado);
    return resp(201, turma);
  }

  if (pedido === 'GET /api/alunos') {
    const id = Number(new URLSearchParams(consulta || '').get('turma'));
    return resp(200, estado.alunos.filter((a) => a.turmaId === id));
  }

  if (pedido === 'POST /api/alunos') {
    if (conta.perfil !== 'Coordenador de turno') return erro(403, 'Só o coordenador de turno pode registar alunos.');
    const a = corpo || {};
    if (!a.nome || !a.numeroProcesso || !a.turmaId) return erro(400, 'Preenche o nome, o número de processo e a turma.');
    if (estado.alunos.some((x) => x.numeroProcesso === a.numeroProcesso)) {
      return erro(400, 'Este número de processo já existe. Confirma o número ou procura o aluno em Alunos.');
    }
    const aluno = { id: estado.proximo++, numeroProcesso: a.numeroProcesso, nome: a.nome, turmaId: Number(a.turmaId) };
    estado.alunos.push(aluno);
    guardar(estado);
    return resp(201, aluno);
  }

  if (pedido === 'POST /api/ocorrencias') {
    if (conta.perfil !== 'Coordenador de turno') return erro(403, 'Só o coordenador de turno pode registar ocorrências.');
    const o = corpo || {};
    if (!o.data || !o.hora) return erro(400, 'A data e a hora são obrigatórias.');
    const texto = String(o.descricao || '').trim();
    if (texto.length < 10 || texto.length > 2000) return erro(400, 'A descrição é obrigatória. Escreve pelo menos uma frase, com 10 a 2000 caracteres.');
    if (!Array.isArray(o.alunoIds) || o.alunoIds.length === 0) return erro(400, 'Escolhe pelo menos um aluno.');
    const ocorrencia = { id: estado.proximo++, data: o.data, hora: o.hora, descricao: texto, alunoIds: [...new Set(o.alunoIds)] };
    estado.ocorrencias = (estado.ocorrencias || []).concat(ocorrencia);
    guardar(estado);
    return resp(201, ocorrencia);
  }

  return erro(404, MENSAGENS[404]);
}
