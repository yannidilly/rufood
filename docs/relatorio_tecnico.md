# Relatório Técnico Final — Sistema RUFood

---

## 1. Identificação do Trabalho (Capa)

- **Projeto:** RUFood — Sistema de Venda e Entrega de Refeições
- **Disciplina:** DCC025 — Orientação a Objetos (Universidade Federal de Juiz de Fora — UFJF)
- **Grupo:** Grupo 1
- **Repositório GitHub:** https://github.com/yannidilly/rufood

### Integrantes da Equipe

| Integrante | Matrícula | Escopo Principal |
|---|---|---|
| **Davi Santos** | `202565136AC` | Membro 4 — Modelagem UML (`DOM-01`), Edição e Remoção de Contas (`CON-03`, `CON-04`, `GUI-06`), Testes JUnit (`QUA-01`), Base Pré-Preenchida e Fechamento (`QUA-04` a `QUA-06`) |
| **Marcos César** | `[TODO: inserir matrícula]` | Hierarquia de Pacotes, Cupons e Estratégias de Desconto (`DOM-07`) |
| **Bernardo Guimarães** | `[TODO: inserir matrícula]` | Avaliações e Contrato `Avaliavel` (`DOM-08`) |
| `[TODO: Nome Membro 1]` | `[TODO: inserir matrícula]` | Hierarquia de Usuários, Endereço e Cadastro/Login |
| `[TODO: Nome Membro 5]` | `[TODO: inserir matrícula]` | Fluxos de Pedidos, Persistência e Telas de Perfil |

---

## 2. Instruções de Compilação, Testes e Execução (Windows e Linux)

O projeto utiliza **Apache Maven** (`pom.xml`) com codificação `UTF-8` e compatibilidade configurada para **Java 21+** (testado e homologado também em **JDK 25/26**). O repositório inclui o **Maven Wrapper** (`mvnw` e `mvnw.cmd`), dispensando instalação manual prévia do Maven caso o ambiente possua apenas o JDK configurado.

### 2.1. Execução no Linux / Unix

```bash
# 1. Clonar o repositório e acessar a pasta
git clone https://github.com/yannidilly/rufood.git
cd rufood

# 2. Dar permissão de execução ao Maven Wrapper (opcional se usar 'mvn' global)
chmod +x mvnw

# 3. Limpar e compilar todo o código-fonte
./mvnw clean compile
# (ou: mvn clean compile)

# 4. Executar a suíte completa de testes automatizados (JUnit 5)
./mvnw test
# (ou: mvn test)

# 5. Empacotar e executar a aplicação principal
./mvnw package
java -cp target/classes com.rufood.Main

# 6. Executar diretamente a tela Swing de Gerenciamento de Contas (GUI-06)
java -cp target/classes com.rufood.ui.JanelaGerenciamentoConta
```

### 2.2. Execução no Windows (PowerShell ou Prompt de Comando)

```powershell
# 1. Clonar o repositório e acessar a pasta
git clone https://github.com/yannidilly/rufood.git
cd rufood

# 2. Limpar e compilar todo o código-fonte
.\mvnw.cmd clean compile
# (ou: mvn clean compile)

# 3. Executar a suíte completa de testes automatizados (JUnit 5)
.\mvnw.cmd test
# (ou: mvn test)

# 4. Empacotar e executar a aplicação principal
.\mvnw.cmd package
java -cp target\classes com.rufood.Main

# 5. Executar diretamente a tela Swing de Gerenciamento de Contas (GUI-06)
java -cp target\classes com.rufood.ui.JanelaGerenciamentoConta
```

---

## 3. Arquitetura de Pacotes e Diagrama de Classes UML

### 3.1. Organização de Pacotes (`com.rufood`)

A arquitetura segue separação estrita em camadas com espelhamento físico de diretórios em `src/main/java/com/rufood`:

- **`com.rufood.model`**: Entidades ricas de domínio com validação interna junto ao dado (`Usuario`, `Cliente`, `Restaurante`, `Motoboy`, `Endereco`, `Cardapio`, `SecaoCardapio`, `ItemCardapio`, `Cupom`, `CupomFixo`, `CupomPercentual`, `Pedido`, `ItemPedido`, `StatusPedido`, `Avaliacao`) e interfaces de domínio (`Avaliavel`, `Descontavel`, `Identificavel`).
- **`com.rufood.exception`**: Hierarquia de exceções verificadas de negócio (`DadosInvalidosException`, `UsuarioNaoEncontradoException`, `RemocaoContaException`, `SaldoInsuficienteException`, `CupomInvalidoException`, `TransicaoStatusInvalidaException`, `CodigoEntregaInvalidoException`).
- **`com.rufood.repository`**: Contrato genérico `Repositorio<T extends Identificavel>` e implementações de armazenamento em memória e persistência em arquivos na pasta `data/`.
- **`com.rufood.service`**: Orquestração de regras de negócio entre entidades e repositórios (`ContaService`, `GerenciadorSessao`, `VerificadorIntegridadeConta`, `CupomService`, `InicializadorDadosStub`).
- **`com.rufood.util`**: Classes utilitárias com métodos `static` puros e construtor `private` (`ValidadorUtil` para CPF, CNPJ, nomes e números positivos).
- **`com.rufood.ui`**: Camada de visualização gráfica em **Java Swing** (`PainelGerenciamentoConta`, `JanelaGerenciamentoConta`), estritamente desacoplada da lógica de domínio.

### 3.2. Diagrama de Classes UML (`DOM-01`)

O diagrama abaixo (também disponível em PlantUML em `docs/diagrama_classes.puml`) segue o padrão de Martin Fowler: omite *getters/setters* triviais, evita duplicar atributos que já figuram como associações, sinaliza atributos derivados com `/` e destaca interfaces, classes abstratas e membros estáticos.

```mermaid
classDiagram
    direction TB

    class Avaliavel {
        <<interface>>
        +adicionarAvaliacao(avaliacao: Avaliacao) void
        +calcularMediaAvaliacoes() double
    }

    class Descontavel {
        <<interface>>
        +calcularDesconto(subtotal: BigDecimal) BigDecimal
    }

    class Endereco {
        +TAXA_FIXA_FRETE: BigDecimal$
        +TAXA_POR_KM: BigDecimal$
        -logradouro: String
        -numero: String
        -bairro: String
        -coordenadaX: int
        -coordenadaY: int
        +calcularDistanciaManhattan(destino: Endereco) int
        +calcularFrete(destino: Endereco) BigDecimal
    }

    class Usuario {
        <<abstract>>
        -id: String
        -nome: String
        -login: String
        -senha: String
        -telefone: String
        +autenticar(senhaInformada: String) boolean
        +alterarSenha(senhaAtual: String, novaSenha: String) void
        +atualizarDadosComuns(nome: String, login: String, telefone: String, endereco: Endereco) void
        +getPerfil()* String
    }

    class Cliente {
        -cpf: String
        -saldo: BigDecimal
        +adicionarCredito(valor: BigDecimal) void
        +debitar(valor: BigDecimal) void
        +estornar(valor: BigDecimal) void
        +atualizarCadastroCompleto(...) void
    }

    class Restaurante {
        -cnpj: String
        -aberto: boolean
        -limitePedidosSimultaneos: int
        +/mediaAvaliacoes: double
        +abrir() void
        +fechar() void
        +podeAceitarPedido(pedidosAtivos: int) boolean
        +atualizarCadastroCompleto(...) void
    }

    class Motoboy {
        -cpf: String
        -placaVeiculo: String
        -disponivel: boolean
        -saldoGorjetas: BigDecimal
        +/mediaAvaliacoes: double
        +alterarDisponibilidade(disponivel: boolean) void
        +receberGorjeta(valor: BigDecimal) void
        +atualizarCadastroCompleto(...) void
    }

    class Cardapio {
        +adicionarSecao(secao: SecaoCardapio) void
        +definirPratoDoDia(item: ItemCardapio) void
        +listarItensDisponiveis() List~ItemCardapio~
    }

    class SecaoCardapio {
        -nome: String
        +adicionarItem(item: ItemCardapio) void
    }

    class ItemCardapio {
        -id: String
        -nome: String
        -descricao: String
        -preco: BigDecimal
        -disponivel: boolean
        -pratoDoDia: boolean
    }

    class Cupom {
        <<abstract>>
        -codigo: String
        -validade: LocalDate
        +aplicar(idRestaurante: String, subtotal: BigDecimal, hoje: LocalDate) BigDecimal
        +getTipo()* String
        +getValor()* BigDecimal
    }

    class CupomFixo {
        -valor: BigDecimal
        +calcularDesconto(subtotal: BigDecimal) BigDecimal
    }

    class CupomPercentual {
        -CEM: BigDecimal$
        -percentual: BigDecimal
        +calcularDesconto(subtotal: BigDecimal) BigDecimal
    }

    class StatusPedido {
        <<enumeration>>
        AGUARDANDO_ACEITE
        EM_PREPARO
        EM_ENTREGA
        ENTREGUE
        RECUSADO
        +podeTransicionarPara(novoStatus: StatusPedido) boolean
    }

    class Pedido {
        -id: String
        -codigoEntrega: String
        -gorjeta: BigDecimal
        +/volume: int
        +/subtotal: BigDecimal
        +/frete: BigDecimal
        +/desconto: BigDecimal
        +/valorTotal: BigDecimal
        +aceitar() void
        +recusar() void
        +iniciarEntrega(motoboy: Motoboy) void
        +confirmarEntrega(codigoInformado: String) void
        +avaliarEntrega(...) void
    }

    class ItemPedido {
        -quantidade: int
        -precoUnitario: BigDecimal
        +/subtotalItem: BigDecimal
    }

    class Avaliacao {
        -nota: int
        -comentario: String
        -horario: LocalDateTime
    }

    Usuario <|-- Cliente
    Usuario <|-- Restaurante
    Usuario <|-- Motoboy
    Avaliavel <|.. Restaurante
    Avaliavel <|.. Motoboy
    Descontavel <|.. Cupom
    Cupom <|-- CupomFixo
    Cupom <|-- CupomPercentual

    Usuario "1" --> "1" Endereco : endereco
    Restaurante "1" *-- "1" Cardapio : cardapio
    Cardapio "1" *-- "0..*" SecaoCardapio : secoes
    SecaoCardapio "1" *-- "0..*" ItemCardapio : itens
    Restaurante "1" --> "0..*" Cupom : emite
    Pedido "1" *-- "1..*" ItemPedido : itens
    ItemPedido "0..*" --> "1" ItemCardapio : itemCardapio
    Pedido "0..*" --> "1" Cliente : cliente
    Pedido "0..*" --> "1" Restaurante : restaurante
    Pedido "0..*" --> "0..1" Motoboy : motoboy
    Pedido "0..*" --> "1" Endereco : enderecoEntrega
    Pedido "0..*" --> "0..1" Cupom : cupomAplicado
    Pedido "0..*" --> "1" StatusPedido : status
    Restaurante "1" o-- "0..*" Avaliacao : avaliacoes
    Motoboy "1" o-- "0..*" Avaliacao : avaliacoes
```

---

## 4. Justificativas Arquiteturais dos Conceitos de Orientação a Objetos

1. **Herança e Princípio da Substituição de Liskov (LSP):**  
   Aplicada apenas em relações genuínas *"é-um"*: `Cliente`, `Restaurante` e `Motoboy` estendem `Usuario` (compartilhando identificação, credenciais, telefone e `Endereco` sem duplicar código), enquanto `CupomFixo` e `CupomPercentual` estendem `Cupom`. Todo `Usuario` pode ser manipulado uniformemente por `Repositorio<Usuario>` e `GerenciadorSessao`.
2. **Classes Abstratas:**  
   `Usuario` e `Cupom` são declaradas `abstract` porque não faz sentido instanciar um usuário sem perfil definido nem um cupom sem regra concreta de desconto. Em `Cupom`, o método `final aplicar(...)` implementa o padrão *Template Method*: valida restaurante emissor e vigência antes de delegar o cálculo ao método abstrato `calcularDesconto(...)`.
3. **Interfaces e Composição antes de Herança:**  
   - `Avaliavel` é implementada apenas por `Restaurante` e `Motoboy` (já que `Cliente` não recebe estrelas no RUFood), evitando colocar métodos inúteis na superclasse `Usuario`.
   - `Descontavel` desacopla a regra matemática do abatimento (`CupomFixo` vs `CupomPercentual`).
   - `Repositorio<T>` e `VerificadorIntegridadeConta` desacoplam os serviços de regras de negócio dos detalhes de armazenamento e de módulos externos.
4. **Polimorfismo:**  
   `Pedido` aplica qualquer `Cupom` polimorficamente via `Descontavel.calcularDesconto(subtotal)`, `Restaurante` e `Motoboy` calculam suas médias via método `default` de `Avaliavel`, e `Repositorio<Usuario>` armazena e recupera os três perfis de forma transparente.
5. **Encapsulamento, Imutabilidade Monetária (`BigDecimal`) e Coleções com Generics:**  
   Todos os atributos de domínio são `private`. Valores monetários utilizam exclusivamente `BigDecimal` instanciado via `String` e comparado com `compareTo(...) == 0`. Não há *setters* indiscriminados (ex.: `Cliente` expõe `adicionarCredito`, `debitar` e `estornar`). Todas as listas internas retornam cópias defensivas não modificáveis (`Collections.unmodifiableList(new ArrayList<>(...))`) e remoções utilizam `Iterator` (nunca remoção direta em `for-each`).
6. **Tratamento de Exceções (Verificadas vs. Não Verificadas):**  
   - *Checked (`extends Exception`)* para falhas recuperáveis de negócio: `DadosInvalidosException`, `UsuarioNaoEncontradoException`, `RemocaoContaException`, `SaldoInsuficienteException`, `CupomInvalidoException`, `TransicaoStatusInvalidaException` e `CodigoEntregaInvalidoException`.
   - *Unchecked (`IllegalArgumentException`)* para violações de pré-condições de programação (referências nulas, quantidades ou preços negativos/zero).
7. **Persistência em Arquivos:**  
   Utiliza fluxos de leitura/escrita em arquivos UTF-8 na pasta `data/` com fechamento automático via `try-with-resources`, sincronizados pelos repositórios ao editar/remover contas ou carregar a base inicial.
8. **Interface Gráfica em Swing:**  
   Construída com `JFrame`, `JPanel`, `JTabbedPane`, `JScrollPane`, `BorderFactory.createTitledBorder`, `DefaultComboBoxModel` e `JOptionPane`, usando exclusivamente *Layout Managers* (`BorderLayout`, `GridLayout`, `FlowLayout`) e `pack()` para portabilidade entre Windows e Linux.

### 4.1. Tabela de Rastreabilidade no Código-Fonte

| Conceito Exigido | Arquivo Principal | Linhas de Referência | Status de Integração |
|---|---|---|---|
| Classe Abstrata e Encapsulamento | `src/main/java/com/rufood/model/Usuario.java` | Linhas `17–140` | `[TODO: revisar linhas após merge com DOM-02]` |
| Herança e Métodos de Domínio (`BigDecimal`) | `src/main/java/com/rufood/model/Cliente.java`, `Restaurante.java`, `Motoboy.java` | `Cliente.java` (`17–94`), `Restaurante.java` (`19–132`), `Motoboy.java` (`21–128`) | `[TODO: revisar linhas após merge com DOM-02]` |
| Polimorfismo e Template Method | `src/main/java/com/rufood/model/Cupom.java`, `CupomFixo.java`, `CupomPercentual.java` | `Cupom.java` (`18–105`), `CupomFixo.java` (`18–51`), `CupomPercentual.java` (`18–57`) | `[TODO: revisar linhas após merge com DOM-07]` |
| Interfaces de Domínio | `src/main/java/com/rufood/model/Avaliavel.java`, `Descontavel.java` | `Avaliavel.java` (`13–34`), `Descontavel.java` (`12–16`) | `[TODO: revisar linhas após merge com DOM-08]` |
| Coleções, Generics e `Iterator` | `src/main/java/com/rufood/repository/Repositorio.java`, `RepositorioMemoria.java` | `Repositorio.java` (`17–31`), `RepositorioMemoria.java` (`23–116`) | `[TODO: revisar linhas após merge com PER-01]` |
| Validações Utilitárias `static` | `src/main/java/com/rufood/util/ValidadorUtil.java` | Linhas `15–144` | Implementado e testado |
| Tratamento de Exceções de Negócio | `src/main/java/com/rufood/service/ContaService.java`, `model/Pedido.java` e pacote `exception` | `ContaService.java` (`23–204`), `Pedido.java` (`30–279`) | Implementado e testado |
| Persistência e Carga Inicial em Arquivos (`try-with-resources`) | `src/main/java/com/rufood/service/InicializadorDadosStub.java` | Linhas `47–412` (`gravarArquivosPersistencia` em `285–394`) | `[TODO: conectar ao repositório definitivo PER-02/PER-03]` |
| Interface Gráfica Swing (Layout Managers) | `src/main/java/com/rufood/ui/PainelGerenciamentoConta.java`, `JanelaGerenciamentoConta.java` | `PainelGerenciamentoConta.java` (`40–514`), `JanelaGerenciamentoConta.java` (`41–185`) | `[TODO: conectar ao menu principal GUI-01]` |

---

## 5. Credenciais da Base de Dados Pré-Preenchida (`QUA-05`)

Para agilizar a apresentação e a entrevista individual (15 a 20 minutos), a rotina de carga inicial e os arquivos em `data/` disponibilizam os seguintes usuários prontos para login imediato:

| ID | Perfil | Nome / Nome Fantasia | Login | Senha | Documento (CPF/CNPJ) | Observações na Base |
|---|---|---|---|---|---|---|
| `CLI-01` | `CLIENTE` | Ana Carolina Souza | `ana.souza` | `123456` | `52998224725` | Saldo ativo, pedidos entregues e em preparo |
| `CLI-02` | `CLIENTE` | Bruno Henrique Costa | `bruno.costa` | `123456` | `11144477735` | Saldo ativo, pedidos aguardando aceite e em entrega |
| `CLI-03` | `CLIENTE` | Mariana Ferreira | `mariana.ufjf` | `123456` | `98765432100` | Saldo estornado após pedido recusado |
| `REST-01` | `RESTAURANTE` | Cantina Universitária UFJF | `cantina.ufjf` | `123456` | `11222333000181` | Aberto, cardápio completo, prato do dia e cupons |
| `REST-02` | `RESTAURANTE` | Pizzaria Forno do Campus | `forno.campus` | `123456` | `11444777000161` | Aberto, pizzas, bebidas, item indisponível e cupons |
| `MOT-01` | `MOTOBOY` | Carlos Eduardo Lima | `carlos.moto` | `123456` | `39053344705` | Placa `RUF-2026`, disponível, avaliações e gorjeta |
| `MOT-02` | `MOTOBOY` | Juliana Rocha | `juliana.moto` | `123456` | `12345678909` | Placa `JFA-9080`, em rota de entrega ativa |
