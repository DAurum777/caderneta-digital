// Fala com a API do servidor. Todas as páginas usam este ficheiro.
//
// SIMULAR = true  : usa respostas de teste guardadas no navegador (não precisa de servidor nem de MySQL).
// SIMULAR = false : chama a API real. Mudar quando o #16 (entrar) e o #17 (turmas e alunos) estiverem no main.
export const SIMULAR = true;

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
// Campos assumidos (confirmar com eles): entrar {utilizador, palavra_passe}; eu {nome, perfil};
// turma {id, nome, turno, curso, classe}; aluno {id, numero_processo, nome, turma_id}.
export const Api = {
  entrar: (utilizador, palavraPasse) => pedir('POST', '/api/entrar', { utilizador, palavra_passe: palavraPasse }),
  eu: () => pedir('GET', '/api/eu'),
  sair: () => pedir('POST', '/api/sair'),
  turmas: () => pedir('GET', '/api/turmas'),
  criarTurma: (turma) => pedir('POST', '/api/turmas', turma),
  alunos: (turmaId) => pedir('GET', '/api/alunos?turma=' + encodeURIComponent(turmaId)),
  criarAluno: (aluno) => pedir('POST', '/api/alunos', aluno)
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
      { id: 1, numero_processo: '2026010', nome: 'Carlos Domingos', turma_id: 1 },
      { id: 2, numero_processo: '2026011', nome: 'João Pedro Manuel', turma_id: 1 },
      { id: 3, numero_processo: '2026012', nome: 'Helder Sousa', turma_id: 1 },
      { id: 4, numero_processo: '2026013', nome: 'Maria Fernandes', turma_id: 2 },
      { id: 5, numero_processo: '2026014', nome: 'Teresa Gomes', turma_id: 1 }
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
    const nome = String((corpo && corpo.utilizador) || '').trim();
    const senha = String((corpo && corpo.palavra_passe) || '');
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
    return resp(200, estado.alunos.filter((a) => a.turma_id === id));
  }

  if (pedido === 'POST /api/alunos') {
    if (conta.perfil !== 'Coordenador de turno') return erro(403, 'Só o coordenador de turno pode registar alunos.');
    const a = corpo || {};
    if (!a.nome || !a.numero_processo || !a.turma_id) return erro(400, 'Preenche o nome, o número de processo e a turma.');
    if (estado.alunos.some((x) => x.numero_processo === a.numero_processo)) {
      return erro(400, 'Este número de processo já existe. Confirma o número ou procura o aluno em Alunos.');
    }
    const aluno = { id: estado.proximo++, numero_processo: a.numero_processo, nome: a.nome, turma_id: Number(a.turma_id) };
    estado.alunos.push(aluno);
    guardar(estado);
    return resp(201, aluno);
  }

  return erro(404, MENSAGENS[404]);
}
