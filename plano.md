# Plano de correções

Validação dos itens de `correcoes.md` contra o código (branch `fix/verificacao-interface`).

| # | Item | Veredito |
|---|------|----------|
| 1 | Checkbox "Aberto" não salva no CSV | **Procedente** |
| 2 | "Esse produto não está disponível para esse restaurante" ao adicionar item em Novo Pedido | **Procedente (bug crítico)** |

Ordem sugerida: 2 → 1. O item 2 impede criar qualquer pedido, então deve vir primeiro.

---

## 2. Item "indisponível" em Novo Pedido (prioridade alta)

**Causa raiz**
- `PainelCliente.java:65` passa como carregador `cardapioRepositorio.carregarSecoesDoRestaurante(id)`.
- Esse método (`CardapioRepositorio.java:75`) cria `Produto`s novos, mas **não os vincula** ao `Restaurante` (o vínculo `produto.vincularRestaurante(this)` só ocorre em `Restaurante.substituirCardapio`/`adicionarProduto`).
- `PainelNovoPedidoCliente.obterSecoes` (l. 204) usa essas seções só para popular o combo, sem chamar `substituirCardapio`; o cardápio em memória do restaurante continua vazio.
- Em `Pedido.addItem` (l. 104) → `Restaurante.estaDisponivel(produto)` retorna `false` (`produto.getRestaurante() != this` e cardápio vazio) → `ItemInvalidoException`.

**Correção**
1. Preferencialmente em um único ponto: fazer o `carregadorCardapio` de `PainelCliente` (l. 65) chamar `restaurante.substituirCardapio(secoes)` e devolver `restaurante.getCardapio()`. Cobre `PainelNovoPedidoCliente` e `PainelBuscaRestaurantes` (l. ~154).
   - Alternativa: aplicar `substituirCardapio` dentro de `obterSecoes` nos dois painéis.
2. (Opcional) filtrar ou sinalizar no combo os produtos com `isDisponivel() == false`.

**Teste**
- Unidade/integração: carregar restaurante do CSV, carregar cardápio via carregador, `Pedido.addItem` com produto do cardápio não lança exceção.
- Manual: login cliente → Novo Pedido → restaurante → adicionar item → Enviar pedido → conferir em "Meus Pedidos".

---

## 1. Checkbox "Aberto" não persiste

**Causa raiz**
- `PainelFuncionamentoRestaurante.aplicarConfiguracao` (l. 50) só chama `restaurante.configurarFuncionamento(...)` (muda o objeto em memória). Nenhum repositório é acionado, então `usuarios.csv` (coluna `aberto`, serializada em `UsuarioRepositorio.serializar`) nunca é atualizado. O painel nem recebe um repositório (`PainelRestaurante.java:46`).

**Correção**
1. Injetar `Repositorio<Usuario>` (ou `ContaService`) em `PainelFuncionamentoRestaurante`; `PainelRestaurante` já recebe `usuarioRepositorio` no construtor da l. 27.
2. Em `aplicarConfiguracao`, após `configurarFuncionamento`, chamar `usuarioRepositorio.salvar(restaurante)` (padrão de `PainelMotoboy.salvarPreferencias`) e tratar `PersistenciaException` exibindo a mensagem.
3. Se a persistência falhar, reverter o estado em memória (guardar valores anteriores) para não divergir do CSV.
4. Manter compatível o construtor sem repositório de `PainelRestaurante` (l. 23): repositório `null` = não persiste, como no motoboy.

**Teste**
- Marcar/desmarcar "Aberto" → Aplicar → conferir a coluna `aberto` (12ª) em `usuarios.csv` e reabrir o app.

---

## Observações
- Sem commits automáticos; ao terminar, sugiro uma mensagem de commit por item.
