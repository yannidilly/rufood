# Análise geral do código — RUFood

Branch analisada: `fix/verificacao-geral-de-codigo` (a partir de `53676a9`).
Estado do build: `mvn clean test` compila e passa (322 testes, 0 falhas, 1 ignorado).

**Resultado principal:** não restam `TODO` nem `PLACEHOLDER` no código. Os problemas que sobraram são
estruturais: o fluxo **cliente → restaurante → motoboy** não funciona de ponta a ponta pela interface, porque
os pedidos não são persistidos nem passam do restaurante para o motoboy. Esses itens (seção 1) impedem de
considerar o critério de aceite do GUI-05 ("todos os fluxos do motoboy executáveis pela interface") como
cumprido de verdade.

Cada item abaixo tem: **onde**, **problema**, **o que alterar** e **uma sugestão de commit**.
Todos os commits sugeridos terminam com a linha `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`
(já incluída nos blocos). Os itens foram escritos para virar um commit cada, na ordem indicada.

## Resumo

| ID   | Prioridade | Assunto                                                                 |
| ---- | ---------- | ----------------------------------------------------------------------- |
| C-01 | Crítico    | Pedidos nunca são gravados em `pedidos.csv`                             |
| C-02 | Crítico    | Saldo do cliente (débito e estorno) não é persistido                    |
| C-03 | Crítico    | Listas de pedidos do cliente e do restaurante só existem em memória     |
| C-04 | Crítico    | Não existe ação para o restaurante marcar o pedido como pronto          |
| A-01 | Alto       | `Usuario` compara por identidade (sem `equals`/`hashCode` por id)       |
| A-02 | Alto       | Avaliações salvas em disco não são vinculadas aos usuários ao iniciar   |
| A-03 | Alto       | UI contorna `ConfirmarPedidoService` e `MontarPedidoService`            |
| M-01 | Médio      | Preferências do motoboy aceitam valores inválidos                       |
| M-02 | Médio      | Extrato não mostra ganhos por dia; valores sem formatação               |
| M-03 | Médio      | Fallback de `PainelMotoboy` em falha de leitura é enganoso              |
| M-04 | Médio      | Gorjeta aparece no extrato mas não entra no saldo do motoboy (decisão)  |
| M-05 | Médio      | Código morto: `JanelaGerenciamentoConta` e `TransicaoInvalidaException` |
| M-10 | Médio      | Dados de exemplo incompletos (QUA-05)                                   |
| B-01 | Baixo      | Avisos do compilador (`serialVersionUID`, `this-escape`)                |

---

## 1. Críticos — o fluxo de ponta a ponta não funciona

### C-01 — Pedidos nunca são gravados em `pedidos.csv`

- **Onde:** `ui/PainelNovoPedidoCliente.java:236-237` (`finalizarPedido`), `service/PedidosRestauranteService.java:38-47`
  (`aceitar`/`recusar`). `PedidoRepositorio` só é usado por `PainelMotoboy` e `VerificadorIntegridadeConta`.
- **Problema:** nenhuma tela de cliente ou restaurante chama `PedidoRepositorio.salvar`. O arquivo `pedidos.csv`
  (e `pedido_itens.csv`) nunca é criado pela aplicação. Por isso o painel do motoboy, que lê desse arquivo, nunca
  encontra pedido nenhum, e os pedidos somem ao fechar o programa.
- **Alterar:** criar um ponto único de persistência (por exemplo `PedidoService`, ou injetar `Repositorio<Pedido>`
  em `ConfirmarPedidoService` e `PedidosRestauranteService`) e gravar o pedido após cada transição:
  confirmar, aceitar, recusar, marcar pronto. `MotoboyService` já recebe o repositório e grava ao assumir e ao
  encerrar.
- **Pronto quando:** confirmar um pedido como cliente cria a linha em `data/pedidos.csv`, e ela é atualizada a
  cada mudança de status.

```
feat(per-03): persiste pedidos a cada mudança de status nos fluxos de cliente e restaurante
```

### C-02 — Saldo do cliente (débito e estorno) não é persistido

- **Onde:** `model/Pedido.java` (`confirmar` debita o saldo; `recusarPedido` devolve `valorCobrado`).
  Nenhum dos dois grava `usuarios.csv`. Só `ClienteService.adicionarCredito` e `AvaliacaoService` (gorjeta) gravam.
- **Problema:** ao reabrir o programa, o cliente recupera o saldo antigo: o pedido pago "volta" ao saldo, e o
  estorno de um pedido recusado some.
- **Alterar:** após confirmar e após recusar, chamar `UsuarioRepositorio.salvar(cliente)` no mesmo ponto único do C-01.
- **Pronto quando:** confirmar um pedido, reiniciar o programa e conferir que o saldo continua debitado.

```
fix(per-03): persiste o saldo do cliente ao confirmar e ao recusar pedido
```

### C-03 — Listas de pedidos do cliente e do restaurante só existem em memória

- **Onde:** `ui/PainelCliente.java:46` (`new ArrayList<>()` como lista de pedidos), `model/Restaurante.java:286-293`
  (`getPedidos` / `registrarPedido`), `ui/PainelPedidosRestaurante.java:57`.
- **Problema:** mesmo com o C-01 feito, ao entrar no programa a lista "Meus Pedidos" do cliente começa vazia e
  `Restaurante.getPedidos()` também. Nada recarrega o que está no arquivo.
- **Alterar:** carregar os pedidos do `PedidoRepositorio` ao abrir cada painel (cliente: pedidos do cliente;
  restaurante: pedidos do restaurante) e usar essa lista nas telas. Isso também elimina a dependência de manter os
  mesmos objetos em memória entre perfis.
- **Pronto quando:** cliente cria pedido, fecha o programa, abre de novo e o pedido aparece em "Meus Pedidos" e na
  aba "Pedidos" do restaurante.

```
feat(gui-03): carrega pedidos do repositório nos painéis de cliente e restaurante
```

### C-04 — Não existe ação para o restaurante marcar o pedido como pronto

- **Onde:** `service/PedidosRestauranteService.java` (só `listar`, `aceitar`, `recusar`) e `ui/PainelPedidosRestaurante.java`.
- **Problema:** o pedido só chega a `AGUARDANDO_RETIRADA` (status que o motoboy enxerga) depois que o restaurante
  avança `EM_PREPARO → AGUARDANDO_RETIRADA`. Pela máquina de estados (`StatusPedido`) esse passo é do
  `Restaurante`, mas nenhum serviço ou tela chama `avancarPedido(restaurante)` nesse ponto. Sem isso, o motoboy
  nunca tem entrega disponível pela interface.
- **Alterar:** adicionar `marcarPronto(Restaurante, Pedido)` em `PedidosRestauranteService` (chamando
  `pedido.avancarPedido(restaurante)` e gravando) e um botão "Marcar como pronto" em `PainelPedidosRestaurante`,
  habilitado só para pedidos `EM_PREPARO`. Cobrir com teste em `PedidosRestauranteServiceTest`.
- **Pronto quando:** o fluxo completo é feito só pela interface: cliente pede → restaurante aceita → restaurante
  marca pronto → motoboy assume → motoboy encerra com o código → cliente avalia.

```
feat(rest-05): permite ao restaurante marcar o pedido como pronto para retirada
```

---

## 2. Altos

### A-01 — `Usuario` compara por identidade

- **Onde:** `model/Usuario.java` (sem `equals`/`hashCode`). Comparações afetadas: `Pedido.java:181, 203, 228, 240, 308`,
  `ConfirmarPedidoService.java:40`, `MontarPedidoService.java:116`, `AvaliacaoService.java:102, 112, 113`.
- **Problema:** o código usa `cliente.equals(pedido.getCliente())` esperando igualdade de usuário. Como `equals` é
  o padrão de `Object`, só funciona se for exatamente a mesma instância. Objetos lidos do arquivo por
  `PedidoRepositorio` são instâncias novas, então um cliente real recebe "Esse pedido pertence a outro cliente",
  um restaurante recebe "não está autorizado", etc. (O mesmo problema já derrubou o filtro "Meus pedidos" do
  motoboy, corrigido pontualmente em `MotoboyService.listarPedidosDoMotoboy`.)
- **Alterar:** implementar `equals`/`hashCode` em `Usuario` por `id` (e mesma classe), e simplificar a correção
  pontual do motoboy se quiser. Adicionar teste de igualdade em `model`.

```
fix(model): compara usuários por id em Usuario.equals e hashCode
```

### A-02 — Avaliações salvas em disco não são vinculadas aos usuários ao iniciar

- **Onde:** `repository/AvaliacaoRepositorio.java:61` (`vincular`) e `:73` (`coletar`) só são chamados em testes;
  `Main.java:39-47` carrega apenas `usuarios.csv`.
- **Problema:** depois de reiniciar, `Restaurante` e `Motoboy` ficam com `getAvaliacoes()` vazio. A média exibida em
  `descreverPerfil()` volta a zero, e a verificação de avaliação duplicada em memória
  (`AvaliacaoService.jaAvaliadoNestePedido`) depende dessa lista (hoje só a consulta ao arquivo segura a regra).
- **Alterar:** em `Main`, após carregar os usuários, carregar `avaliacoes.csv` e chamar
  `AvaliacaoRepositorio.vincular(avaliacoes, usuarios)`.

```
fix(per-03): vincula as avaliações salvas aos usuários ao iniciar a aplicação
```

### A-03 — UI contorna os serviços de pedido

- **Onde:** `ui/PainelNovoPedidoCliente.java:236` chama `pedidoAtual.confirmar(...)` direto. `ConfirmarPedidoService`
  e `MontarPedidoService` não são usados por nenhuma tela (só por testes).
- **Problema:** as regras que ficaram nos serviços (dono do pedido, validações) não valem na interface, e o ponto
  de persistência do C-01 ficaria duplicado. `arquitetura.html` descreve a UI chamando o modelo, mas o restante do
  código já usa serviços.
- **Alterar:** fazer `PainelNovoPedidoCliente` chamar `ConfirmarPedidoService.confirmar` (e `MontarPedidoService`
  para montar o pedido), e colocar a persistência do C-01/C-02 dentro desses serviços. Fazer junto com o C-01.

```
refactor(gui-03): usa ConfirmarPedidoService e MontarPedidoService na tela de novo pedido
```

---

## 3. Médios

### M-01 — Preferências do motoboy aceitam valores inválidos

- **Onde:** `ui/PainelMotoboy.java:231-240`, `model/Motoboy.java:79-85` (setters sem validação).
- **Problema:** frete mínimo negativo e volume máximo zero ou negativo são aceitos e gravados.
- **Alterar:** validar nos setters de `Motoboy` (frete ≥ 0, volume ≥ 1, lançando `ValidacaoException`, reaproveitando
  `Validador`) e deixar o painel exibir a mensagem. Adicionar testes em `MotoboyServiceTest` ou novo `MotoboyTest`.

```
fix(mot-01): valida frete mínimo e volume máximo nas preferências do motoboy
```

### M-02 — Extrato não mostra ganhos por dia; valores sem formatação

- **Onde:** `ui/PainelMotoboy.java` (`carregarExtrato`). `ExtratoEntregas.getGanhosDiarios()` existe e é calculado,
  mas não aparece. Valores monetários são exibidos como `BigDecimal` cru e a coluna Data fica em branco para
  pedidos entregues antes do campo `dataEntrega` existir.
- **Alterar:** mostrar o resumo diário (por exemplo, uma tabela ou rótulo) e formatar valores em reais;
  exibir "—" quando a data for nula.

```
feat(mot-05): exibe ganhos por dia e formata valores no extrato do motoboy
```

### M-03 — Fallback de `PainelMotoboy` em falha de leitura é enganoso

- **Onde:** `ui/PainelMotoboy.java:368-380` (`criarRepositorioPedidos`).
- **Problema:** se a leitura falha, o método imprime no `System.err` e devolve um `PedidoRepositorio` com listas
  vazias que continua apontando para o mesmo arquivo. O usuário só vê telas vazias, sem saber o motivo (e a
  leitura de usuários vazia pode gerar erro de "motoboy não encontrado" mais adiante).
- **Alterar:** não esconder a falha: construir o repositório de forma lazy ou mostrar o erro ao usuário no
  carregamento das abas (o `exibirErro` já cobre isso quando a leitura é feita em `listar()`).

```
fix(gui-05): informa o erro de leitura em vez de abrir o painel do motoboy vazio
```

### M-04 — Gorjeta aparece no extrato, mas não entra no saldo do motoboy (decisão do grupo)

- **Onde:** `service/AvaliacaoService.java:77-79` só debita a gorjeta do cliente. `Motoboy` não tem saldo.
- **Problema:** o motoboy vê a gorjeta no extrato, mas ela não existe como crédito em lugar nenhum.
- **Alterar:** decidir com o grupo. Se o extrato for suficiente como registro, documentar isso; se não, criar o
  saldo (`Motoboy.creditar`) e persisti-lo em `UsuarioRepositorio`. Só implementar depois da decisão.

```
docs(cli-08): documenta que a gorjeta é registrada no extrato e não creditada em saldo do motoboy
```

### M-05 — Código morto

- **Onde:** `ui/JanelaGerenciamentoConta.java` (234 linhas) e `exception/TransicaoInvalidaException.java`.
- **Problema:** nenhuma outra classe, nem teste, referencia nenhuma das duas. `JanelaPrincipal` usa
  `PainelGerenciamentoConta`, então `JanelaGerenciamentoConta` é uma versão antiga duplicada.
- **Alterar:** remover as duas classes depois de confirmar com o grupo que não serão usadas.

```
chore: remove JanelaGerenciamentoConta e TransicaoInvalidaException sem uso
```

### M-06 — Documentação desatualizada

- **Onde:** `README.md:36` ("Se aparecer `Hello world!`" — o `Main` não imprime mais isso) e `arquitetura.html`
  (linhas 346-347 ainda marcam "Repositorio e data/usuarios.csv" e "Telas de Cliente e Motoboy" como "a fazer";
  linha 356 cita o commit `3b406b9`).
- **Alterar:** atualizar a instrução de execução no README (citar login com as contas demo) e atualizar o
  `arquitetura.html` (status das tarefas, `PainelMotoboy`, `Avaliacao.gorjeta`, `Pedido.dataEntrega`,
  colunas novas dos CSVs, `MotoboyService.PedidoMotoboy`).

```
docs: atualiza README e arquitetura.html com o estado atual do projeto
```

### M-07 — Cabeçalho de autores inconsistente

- **Onde:** só 23 dos 91 arquivos de `src/main` têm o cabeçalho "Autores"; 32 arquivos de teste também não.
  O histórico mostra "docs: remove cabeçalhos coletivos adicionados pela SET-03".
- **Problema:** o `README.md` (SET) exige cabeçalho com nome e matrícula, mas a aplicação está pela metade.
- **Alterar:** decidir a regra (com o grupo/professor) e aplicar de uma vez: ou o cabeçalho em todos os arquivos,
  ou nenhum. Não misturar com outras mudanças.

```
chore(set-03): padroniza o cabeçalho de autores em todos os arquivos
```

### M-08 — Lacunas de testes

Nenhum teste referencia diretamente: `Validador` (CPF/CNPJ), `VerificadorIntegridadeConta`, `JanelaPrincipal`,
`PainelMotoboy` e demais painéis (`PainelPedidosCliente`, `PainelPedidosRestaurante`, `PainelAvaliacaoCliente`,
`PainelGerenciamentoConta`, `PainelSaldoCliente`, `PainelBuscaRestaurantes`, `TelaLogin`, `TelaCadastro` etc.).
`PedidoRepositorio` tem só um teste de persistência geral, sem a coluna `dataEntrega` nem a leitura de linha antiga
(10 campos).

- **Alterar (um commit por grupo):**
  1. `PainelMotoboyTest`: salvar preferências, assumir entrega e encerrar com código certo e errado
     (seguindo o padrão de `PainelClienteTest`).
  2. `ValidadorTest`: CPF e CNPJ válidos e inválidos.
  3. `PedidoRepositorioTest`: gravar e reler `dataEntrega` e ler linha com 10 campos.
  4. `VerificadorIntegridadeContaTest` e testes de `JanelaPrincipal`/telas de login e cadastro.

```
test(gui-05): cobre preferências, entregas e encerramento com código em PainelMotoboy
```

```
test(dom-09): adiciona ValidadorTest para CPF e CNPJ
```

```
test(per-03): cobre dataEntrega e leitura de linhas antigas em PedidoRepositorio
```

### M-09 — Javadoc incompleto (QUA-03)

- **Onde:** `javac -Xdoclint:missing` aponta 93 elementos públicos sem comentário, concentrados em
  `repository/PedidoItemRepositorio` (13), `util/Validador` (10), `repository/RepositorioArquivo` (9),
  `repository/UsuarioRepositorio` (8), `repository/ArmazenamentoArquivo` (8), `util/LinhaArquivo` (7),
  `repository/AvaliacaoRepositorio` (7), `repository/CardapioRepositorio` (6), `Main` e `controller`.
- **Alterar:** documentar esses métodos e classes públicos (Javadoc em português, igual ao restante do projeto).

```
docs(qua-03): completa o Javadoc das classes de repositório, util, controller e Main
```

### M-10 — Dados de exemplo incompletos (QUA-05)

- **Onde:** `data/` só tem `usuarios.csv`. A branch `origin/QUA-05` tem uma carga inicial, mas usa campos que não
  existem no modelo da `main` (por exemplo `getPlacaVeiculo()` e `getSaldoGorjetas()`).
- **Alterar:** integrar a carga de exemplo adaptando-a ao modelo atual (incluindo `dataEntrega` e gorjeta nas
  avaliações) para que a apresentação tenha cardápio, cupons, pedidos em todos os status e avaliações.

```
feat(qua-05): adiciona dados de exemplo compatíveis com o modelo atual
```

---

## 4. Baixos

### B-01 — Avisos do compilador

- **Onde:** `javac -Xlint:all`: falta `serialVersionUID` em `RufoodException` e subclasses, `ValidacaoException`,
  `PersistenciaException` e nas telas Swing (`TelaCadastro` etc.); `TelaCadastro.java:54` chama `desenha()` no
  construtor (`this-escape`).
- **Alterar:** adicionar `serialVersionUID` e mover a montagem da tela para um método de fábrica ou deixar a classe
  `final`.

```
chore: corrige avisos de serialVersionUID e this-escape do compilador
```

### B-02 — Senhas em texto puro

- **Onde:** `data/usuarios.csv` e `Usuario.getSenha()`.
- **Problema:** as senhas são gravadas e comparadas em texto puro. Aceitável para o trabalho acadêmico, mas deve
  estar dito no relatório.
- **Alterar:** registrar essa limitação no relatório/README (ou aplicar hash, se o grupo quiser).

```
docs: registra no README que as senhas são armazenadas em texto puro
```

---

## Ordem sugerida de execução

1. A-01 (igualdade de usuário) — destrava vários outros itens.
2. C-01, C-02, A-03 e C-03 (persistência e leitura de pedidos), nessa ordem ou em conjunto.
3. C-04 (marcar pronto) — só depois disso o fluxo completo pode ser testado pela interface.
4. A-02 (vincular avaliações), M-01 a M-03 (acabamento do GUI-05).
5. Testes (M-08), documentação (M-06, M-09), dados de exemplo (M-10), limpeza (M-05, M-07, B-01, B-02).

## O que **não** foi verificado

- Execução da interface gráfica (só análise estática, compilação e testes automatizados).
- Build no Windows (QUA-06) e relatório em PDF (QUA-04): não há como confirmar por aqui.
- Decisões que dependem do grupo ou do professor estão marcadas (M-04, M-07).
