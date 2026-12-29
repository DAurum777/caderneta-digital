// Fala com a API do servidor. Todas as páginas usam este ficheiro.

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
  const resposta = await chamar(metodo, endereco, corpo);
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
  turmas: () => pedir('GET', '/api/turmas'),
  criarTurma: (turma) => pedir('POST', '/api/turmas', turma),
  editarTurma: (id, turma) => pedir('PUT', '/api/turmas/' + encodeURIComponent(id), turma),
  alunos: (turmaId) => pedir('GET', '/api/alunos?turma=' + encodeURIComponent(turmaId)),
  criarAluno: (aluno) => pedir('POST', '/api/alunos', aluno),
  criarOcorrencia: (ocorrencia) => pedir('POST', '/api/ocorrencias', ocorrencia),
  historico: (alunoId) => pedir('GET', '/api/historico?aluno=' + encodeURIComponent(alunoId)),
  criarMedida: (medida) => pedir('POST', '/api/medidas', medida),
  mudarMedida: (id, estado) => pedir('PUT', '/api/medidas/' + encodeURIComponent(id), { estado })
};
