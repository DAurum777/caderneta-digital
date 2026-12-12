// Confirma que o frontend consegue falar com o backend.
// Usa textContent (e não innerHTML) para nunca interpretar texto como código HTML.
async function verificarServidor() {
  const zona = document.getElementById('estado');
  try {
    const resposta = await fetch('/api/saude');
    if (!resposta.ok) {
      throw new Error('Resposta ' + resposta.status);
    }
    const dados = await resposta.json();
    zona.textContent = 'A aplicação está a funcionar (servidor: ' + dados.estado + ').';
  } catch (erro) {
    zona.textContent = 'Não foi possível ligar ao servidor. Verifique se ele está a correr.';
  }
}

verificarServidor();
