# RUFood — Documentação do Trabalho Prático

**Disciplina:** Orientação a Objetos — DCC/UFJF — Prof. Gleiph Ghiotto Lima de Menezes
**Repositório:** https://github.com/yannidilly/rufood

## Autores

| Nome | Matrícula |
| --- | --- |
| Bernardo Guimarães Paio Martins | 202535042 |
| Davi Henrique Da Costa Santos | 202565136AC |
| Marcos César Castilhos Zamboni | 202565192AB |
| Diego Gilberto Marques | 202565516B |
| Mariana Silva Piffano | 202565610C |
| Yanni Abritta Brito Dilly | 202565107AC |
| Davi Reis Ciribelli | 202465105A |

---

## 1. Visão geral

O RUFood é um sistema de venda de comidas com interface gráfica (Swing) e três perfis de usuário:

- **Cliente:** busca restaurantes, monta pedidos (com cupom), paga com o saldo da conta, acompanha o pedido, informa o código de entrega ao motoboy e avalia restaurante e motoboy (com gorjeta opcional).
- **Restaurante:** gerencia o cardápio (seções, pratos do dia), define tipo de comida, horário, abertura e limite de pedidos em preparo, cria cupons e aceita ou recusa pedidos.
- **Motoboy:** define disponibilidade, frete mínimo e volume máximo, escolhe entregas, encerra a entrega com o código do cliente e consulta o extrato de ganhos.

Todos os perfis podem criar, editar e remover a própria conta. Os dados ficam em arquivos CSV na pasta `data/`.

## 2. Como compilar e executar

**Requisitos:** JDK 21 e Maven (Linux e Windows). Conferir com `java -version` e `mvn -version`.

```bash
git clone https://github.com/yannidilly/rufood.git
cd rufood
mvn compile
java -cp target/classes com.rufood.Main
```

O comando deve ser executado **na raiz do projeto** (pasta com o `pom.xml`), pois o programa lê e grava os arquivos em `data/` a partir do diretório atual. Os mesmos comandos funcionam no terminal do Linux e no PowerShell ou Prompt de Comando do Windows. A pasta `data/` já acompanha o projeto com a base de demonstração preenchida.

### Contas de demonstração

| Perfil | Login (e-mail) | Senha |
| --- | --- | --- |
| Cliente | `cliente@example.com` | `ClienteDemo123` |
| Cliente (com histórico de pedidos) | `ana@example.com` | `AnaDemo123` |
| Restaurante (lanches) | `restaurante@example.com` | `RestauranteDemo123` |
| Restaurante (pizzaria) | `pizzaria@example.com` | `PizzariaDemo123` |
| Motoboy | `motoboy@example.com` | `MotoboyDemo123` |
| Motoboy | `beto@example.com` | `BetoDemo123` |

A base contém pedidos em todas as situações (aguardando aceite, em preparo, aguardando retirada, em entrega, entregue e cancelado) e os cupons `BEMVINDO10`, `LANCHE5` (Restaurante Demonstração), `PIZZA5` e `PIZZA10` (Pizzaria).

## 3. Organização dos pacotes

O código está em `src/main/java/com/rufood` e é dividido em camadas. Cada camada só usa as de baixo.

![Dependências entre pacotes](diagramas/pacotes.png)

| Pacote | Responsabilidade | Exemplos |
| --- | --- | --- |
| `ui` | Telas Swing: janela principal, login, cadastro e um painel por perfil, com abas | `JanelaPrincipal`, `PainelCliente`, `PainelRestaurante`, `PainelMotoboy` |
| `controller` | `ActionListener`s dos botões de login e cadastro | `EntrarListener`, `CadastrarContaListener` |
| `service` | Regras que envolvem vários objetos e decidem quando gravar | `MontarPedidoService`, `ConfirmarPedidoService`, `MotoboyService`, `ContaService` |
| `model` | Entidades do domínio e suas regras internas | `Usuario`, `Pedido`, `Cupom`, `Restaurante` |
| `repository` | Leitura e escrita dos arquivos CSV | `RepositorioArquivo`, `UsuarioRepositorio` |
| `util` | Validação e formatação de linhas de arquivo | `Validador`, `LinhaArquivo` |
| `exception` | Exceções do sistema | `RufoodException` e filhas |

A classe `Main` abre a janela, carrega os usuários e as avaliações e mostra a tela de login.

## 4. Diagrama de classes

Usuários, avaliação e cardápio:

![Diagrama de classes: usuários e cardápio](diagramas/classes-usuarios.png)

Pedido, situação e cupons:

![Diagrama de classes: pedido e cupons](diagramas/classes-pedido.png)

Os repositórios formam uma hierarquia própria:

![Diagrama de classes dos repositórios](diagramas/repositorios.png)

As fontes dos diagramas estão em `docs/diagramas/*.mmd` (Mermaid).

## 5. Decisões de projeto

### 5.1 Estruturas de dados

| Estrutura | Onde | Por quê |
| --- | --- | --- |
| `List` (`ArrayList`) | Cardápio (`Restaurante`), itens do `Pedido`, avaliações | Mantém a ordem de inserção e permite repetir elementos. Os getters devolvem cópias (`new ArrayList<>(...)`), para que quem chama não altere o estado interno. |
| `LinkedHashMap<String, Cupom>` | `CupomService.java:19` | Busca do cupom pelo código em tempo constante, mantendo a ordem de criação para exibir na tela. |
| `LinkedHashMap<String, Secao>` | `CardapioRepositorio.java:76` | Agrupa os produtos lidos do arquivo por seção, preservando a ordem do cardápio. |
| `LinkedHashMap<LocalDate, BigDecimal>` | `MotoboyService.java:515` | Soma o ganho do motoboy por dia, em ordem, para o extrato. |
| `HashMap<Integer, ...>` | `AvaliacaoRepositorio.java:60`, `PedidoRepositorio.java:39`, `PedidoItemRepositorio.java:74` | Liga registros pelo id (usuário, pedido) sem percorrer listas a cada linha lida. |
| `HashSet` | `UsuarioRepositorio.java:74-75`, `CardapioRepositorio.java:50`, `PedidoRepositorio.java:81` | Detecta id e e-mail repetidos ao carregar o arquivo. |
| `enum` | `StatusPedido` | Conjunto fixo e ordenado das situações do pedido. |

Valores monetários de cupom usam `BigDecimal`, com arredondamento explícito (`CupomFixo.java:20`, `CupomPercentual.java:27`).

### 5.2 Arquitetura em camadas

A interface não contém regra de negócio: as telas chamam serviços, os serviços chamam o modelo e os repositórios, e o modelo não conhece a interface. As regras de domínio (saldo, estados do pedido, limite de pedidos) ficam no modelo, para valerem de qualquer lugar. Os serviços coordenam o que envolve mais de um objeto e decidem quando gravar.

### 5.3 Situação do pedido

O pedido passa por `PREENCHENDO_PEDIDO → AGUARDANDO_ACEITE → EM_PREPARO → AGUARDANDO_RETIRADA → EM_ENTREGA → ENTREGUE`, ou termina em `CANCELADO` quando o restaurante recusa. Cada situação do enum `StatusPedido` guarda **qual tipo de usuário** pode avançá-la e **qual é a próxima** (`StatusPedido.java:4-23`). `SituacaoPedido.avancarStatus` confere o tipo do usuário (`SituacaoPedido.java:22`) e recusa avanços inválidos, como avançar um pedido cancelado ou já entregue. Assim a regra de transição fica em um único lugar, sem `switch` espalhado.

### 5.4 Pagamento, frete e cupom

- **Pagamento:** `Pedido.confirmar` (`Pedido.java:203`) valida, nesta ordem, dono do pedido, itens, restaurante aberto e abaixo do limite, cupom válido e saldo. Só depois muda a situação e debita o cliente; se algo falhar, nem a situação nem o saldo mudam. O valor cobrado fica gravado e é devolvido ao cliente se o restaurante recusar.
- **Frete:** `Cobranca.calculaFrete` (`Cobranca.java:7`) calcula R$ 5,00 + R$ 1,50 por km, e a distância é a de Manhattan entre coordenadas inteiras (`Endereco.java:18`).
- **Total:** `Pedido.getTotal` (`Pedido.java:303`) = subtotal − desconto + frete, nunca abaixo de zero.
- **Código de entrega:** é gerado junto com o pedido e só o cliente dono consegue lê-lo (`Pedido.java:309`). O motoboy precisa digitá-lo para encerrar a entrega (`Pedido.java:317`).

### 5.5 Persistência

Cada entidade tem um repositório que lê e grava um CSV com `;` como separador, em `data/`:

| Arquivo | Conteúdo |
| --- | --- |
| `usuarios.csv` | Contas dos três perfis. O primeiro campo (`CLIENTE`, `RESTAURANTE` ou `MOTOBOY`) define as colunas. |
| `cardapio.csv` | Produtos com restaurante e seção. |
| `pedidos.csv` e `pedido_itens.csv` | Cabeçalho do pedido e seus itens. |
| `cupons.csv` | Cupons fixos e percentuais. |
| `avaliacoes.csv` | Notas, comentários e gorjetas. |

A gravação é feita em um arquivo temporário que depois substitui o original (`ArmazenamentoArquivo.java:60-83`), de modo que uma falha no meio da escrita não corrompe os dados.

### 5.6 Validação dos dados de entrada

O `Validador` (`util/Validador.java`) concentra as regras: campo obrigatório (`:8`), nome com mais de um caractere (`:15`), valores positivos (`:23`, `:30`), CPF (`:77`) e CNPJ (`:94`) com dígitos verificadores. Ele é usado no cadastro (`CadastroService.java:71-93`), nas entidades (`Produto.java:35-43`, `Avaliacao.java:33-55`) e ao ler os arquivos (`UsuarioRepositorio.java`). O e-mail repetido é recusado em `UsuarioRepositorio.java:49`.

## 6. Conceitos de Orientação a Objetos

### 6.1 Herança

| Hierarquia | Arquivos e linhas | Motivação |
| --- | --- | --- |
| `Usuario` → `Cliente`, `Restaurante`, `Motoboy` | `Usuario.java:3`, `Cliente.java:17`, `Restaurante.java:11`, `Motoboy.java:9` | Os três perfis têm id, nome, e-mail, senha e endereço. Esses atributos e o `equals`/`hashCode` por id (`Usuario.java:65-79`) ficam na superclasse, e cada perfil acrescenta só o que é seu (saldo, horário de funcionamento, preferências de entrega). |
| `Cupom` → `CupomFixo`, `CupomPercentual` | `Cupom.java:9`, `CupomFixo.java:10`, `CupomPercentual.java:10` | Código, validade e restaurante são comuns. Só a forma de calcular o desconto muda. |
| `RepositorioArquivo` → `RepositorioArquivoPorId` → repositórios concretos | `RepositorioArquivo.java:22`, `RepositorioArquivoPorId.java:19`, `UsuarioRepositorio.java:28`, `CardapioRepositorio.java:30`, `PedidoRepositorio.java:30` | A leitura linha a linha do CSV é escrita uma vez. Cada repositório só diz como converter o seu objeto em linha e vice-versa. |
| `RufoodException` → exceções do sistema | `RufoodException.java:3`, `ValidacaoException.java:3`, `PersistenciaException.java:13` | Permite capturar qualquer erro de regra de negócio com um único `catch`. |

### 6.2 Classes abstratas

| Classe | Métodos abstratos | Motivação |
| --- | --- | --- |
| `Usuario` (`Usuario.java:3`) | `descreverPerfil()` (`:11`) | Não existe "usuário genérico": toda conta é de um dos três perfis. A classe não pode ser instanciada e obriga cada perfil a se descrever. |
| `Cupom` (`Cupom.java:9`) | `getTipo()` (`:37`), `getValor()` (`:39`) | O cupom só faz sentido como fixo ou percentual. O método `aplicar` (`:49`) é `final` e valida restaurante e validade antes de chamar `calcularDesconto`, que cada subclasse implementa. |
| `RepositorioArquivo<T>` (`RepositorioArquivo.java:22`) | `serializar` (`:30`), `desserializar` (`:32`) | `carregar` e `salvarTodos` são comuns, e só a conversão de linha muda. |
| `RepositorioArquivoPorId<T>` (`RepositorioArquivoPorId.java:19`) | `idDe` (`:26`) | `salvar`, `buscar` e `remover` por id são escritos uma vez só. |

### 6.3 Interfaces

| Interface | Arquivos e linhas | Motivação |
| --- | --- | --- |
| `Avaliavel` | `Avaliavel.java:5`; implementada em `Restaurante.java:11` e `Motoboy.java:9` | Restaurante e Motoboy são avaliados e não têm uma superclasse em comum além de `Usuario` (o Cliente não é avaliado). A interface define o contrato e traz a média como método `default` (`:9`). |
| `Descontavel` | `Descontavel.java:5`; implementada em `Cupom.java:9` | Contrato de "algo que calcula desconto sobre um subtotal". |
| `ItemConsultavel` e `RestauranteConsultavel` | `ItemConsultavel.java:13`, `RestauranteConsultavel.java:4` | Expõem só leitura de dados do cardápio e do restaurante para a busca do cliente. |
| `Repositorio<T>` | `Repositorio.java:7` | Os serviços dependem do contrato (`salvar`, `buscar`, `listar`, `remover`), não do arquivo. Ex.: `ConfirmarPedidoService.java:36-44`, `ContaService.java:48`. |
| `FonteCupons`, `FonteRestaurantes`, `VerificadorIntegridadeConta` | `MontarPedidoService.java:26`, `BuscaRestauranteService.java:42`, `VerificadorIntegridadeConta.java:38` | Permitem que um serviço use dados de outro (cupons da sessão, lista de restaurantes, checagem antes de apagar conta) sem depender da classe concreta. |
| `ActionListener` (da biblioteca) | `controller/*Listener.java` | Tratamento dos eventos dos botões. |

### 6.4 Polimorfismo

- **`descreverPerfil()`:** cada perfil devolve um texto próprio (`Cliente.java:22`, `Restaurante.java:169`, `Motoboy.java:17`). A `JanelaPrincipal` mostra o texto de qualquer usuário logado sem saber o tipo (`JanelaPrincipal.java:106`, `:113`).
- **`calcularDesconto()`:** `CupomFixo` abate um valor limitado ao subtotal (`:25`) e `CupomPercentual` aplica uma porcentagem (`:26`). `Pedido.getDesconto` (`Pedido.java:296-300`) chama o método sem conhecer o tipo do cupom.
- **`Avaliavel`:** `Avaliavel.formatarNomeComMedia` (`:31`) e `AvaliacaoRepositorio` (`:65`, `:74`) tratam restaurantes e motoboys da mesma forma.
- **`serializar`/`desserializar`:** `RepositorioArquivo.carregar` (`:35`) chama os métodos abstratos, e cada repositório responde com o seu formato (`UsuarioRepositorio.java:91`, `:112`, `PedidoRepositorio.java:100`, `:119`).
- **Tipo do usuário na tela:** `JanelaPrincipal.abrirAreaDoUsuario` (`:96-102`) escolhe o painel conforme o tipo do usuário.
- **Sobrecarga:** `Validador.validarPositivo` para `double` e `int` (`Validador.java:23`, `:30`), `MotoboyService.assumirEntrega` (`:336`, `:366`) e os construtores de `ConfirmarPedidoService` (`:27-44`).

### 6.5 Coleções

Ver a tabela da seção 5.1. Além dela, o cardápio, os pedidos e as avaliações são percorridos e filtrados com `List` e laços nos serviços (`BuscaRestauranteService`, `PedidosRestauranteService`, `MotoboyService`). O limite de pedidos do restaurante é calculado a partir da lista de pedidos (`Restaurante.java:272-284`), e não de um contador separado, para não ficar fora de sincronia.

### 6.6 Tratamento de exceções

```
Exception
├─ RufoodException            (verificadas: o compilador obriga a tratar)
│   ├─ ValidacaoException         dado de entrada inválido
│   ├─ PersistenciaException      falha ao ler/gravar arquivo
│   ├─ SaldoInsuficienteException · CupomInvalidoException
│   ├─ RestauranteFechadoException · LimitePedidosException
│   ├─ CodigoEntregaInvalidoException · AcessoNegadoException
│   └─ RemocaoContaException
└─ ItemInvalidoException
RuntimeException              (uso indevido do modelo)
├─ QuantidadeInvalidaException ← QuantidadeNegativaException
├─ AvancoStatusNegadoException · AdicaoItemNegadaException
├─ AlteracaoPedidoNegadaException · RecusaDoPedidoNegadaException
└─ PedidoFinalizadoException
```

- **Verificadas:** representam erros que o usuário pode provocar e que a tela deve explicar (saldo insuficiente, restaurante fechado, código errado). Por herdarem de `Exception`, o compilador obriga o tratamento. Ex.: `Pedido.confirmar` declara quatro delas (`Pedido.java:203-204`).
- **Não verificadas:** indicam uso incorreto do modelo, como avançar um pedido já entregue (`SituacaoPedido.java:25`, `:31`).
- **Tratamento:** as telas capturam e mostram a mensagem ao usuário com `JOptionPane` (`TelaLogin.java:84`, `PainelMotoboy.java:421`).
- **Conversão de erros:** `RepositorioArquivo.carregar` captura erros de formato e relança como `PersistenciaException` com o número da linha (`RepositorioArquivo.java:43-50`).
- **Limpeza:** `ArmazenamentoArquivo.escreverLinhas` apaga o arquivo temporário se a gravação falhar (`:69-73`).

### 6.7 Leitura e escrita em arquivos

- `ArmazenamentoArquivo` (`repository/ArmazenamentoArquivo.java`) lê (`:44`) e grava (`:60`) em UTF-8 com `java.nio.file`, usando arquivo temporário e `Files.move` com `ATOMIC_MOVE` (`:76-83`).
- `LinhaArquivo` (`util/LinhaArquivo.java`) monta e divide as linhas com `;` e escape de caracteres especiais.
- `RepositorioArquivo.carregar` (`:35`) e `salvarTodos` (`:56`) usam as duas classes acima.
- Cada repositório concreto define o formato do seu arquivo (seção 5.5).

### 6.8 Interface gráfica

A interface usa Java Swing.

- `JanelaPrincipal.java:74` cria a janela e `mostrarTela` (`:86`) alterna entre login, cadastro, área do usuário e gerenciamento de conta.
- A janela é redimensionável e pode ser maximizada: abre em 1280×800 limitado à área útil da tela e tem mínimo de 1000×600 (`JanelaPrincipal.java:45-49`, `:74-78`). Os painéis usam gerenciadores de layout (`BorderLayout`, `GridBagLayout`), que se ajustam ao tamanho da janela.
- Cada perfil tem um painel com abas (`JTabbedPane`): Cliente (`PainelCliente.java:171-182`), Restaurante (`PainelRestaurante.java:44-49`) e Motoboy (`PainelMotoboy.java:120-124`).
- O pacote `controller` isola o tratamento dos botões de login e cadastro em classes `ActionListener` (`TelaLogin.java:65-67`). Nos demais painéis os eventos são tratados com expressões lambda.
- Erros e confirmações aparecem em caixas de diálogo (`JOptionPane`).

## 7. Requisitos do enunciado e onde estão

| Requisito | Implementação |
| --- | --- |
| Acesso por três perfis | `TelaLogin`, `AutenticacaoService`, `JanelaPrincipal.abrirAreaDoUsuario` |
| Cadastro, edição e remoção de conta | `TelaCadastro`, `CadastroService`, `ContaService`, `PainelGerenciamentoConta` |
| Cadastro, edição e remoção de itens do cardápio | `CardapioService`, `PainelCardapioRestaurante` |
| Validação de entradas | `Validador` (seção 5.6) |
| Persistência em arquivos | Pacote `repository` (seção 5.5) |
| Situação do pedido e transições válidas | `StatusPedido`, `SituacaoPedido` (seção 5.3) |
| Cliente: buscar, pedir, acompanhar, avaliar e dar gorjeta | `BuscaRestauranteService`, `MontarPedidoService`, `ConfirmarPedidoService`, `PedidosClienteService`, `AvaliacaoService`, painéis do Cliente |
| Restaurante: cardápio, funcionamento, pedidos e cupons | `CardapioService`, `PedidosRestauranteService`, `CupomService`, painéis do Restaurante |
| Motoboy: preferências, escolher e encerrar entregas, extrato | `MotoboyService`, `PainelMotoboy` |
| Pagamento por saldo, frete e cupom | `Pedido`, `Cobranca`, `Cupom` (seção 5.4) |
