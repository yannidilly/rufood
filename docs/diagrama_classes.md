# Diagrama de Classes UML — Sistema RUFood (`DOM-01`)

**Autores:** Davi Santos (202565136AC) e Equipe Grupo 1  
**Disciplina:** DCC025 — Orientação a Objetos (UFJF)

Este documento apresenta o Diagrama de Classes UML completo do sistema **RUFood**, elaborado conforme as convenções de Martin Fowler (*UML Distilled*) e as diretrizes da disciplina:

- **Omissão de getters/setters triviais**: exibimos apenas comportamentos relevantes de domínio.
- **Sem duplicação de propriedades**: referências entre entidades aparecem exclusivamente como **associações/composições** com multiplicidades explícitas, sem repetir campos internos equivalentes.
- **Atributos derivados (`/`)**: marcados com barra inicial (`/volume`, `/subtotal`, `/frete`, `/desconto`, `/valorTotal`, `/subtotalItem`, `/mediaAvaliacoes`).
- **Membros estáticos (`$`)**: sublinhados na renderização UML (`TAXA_FIXA_FRETE`, `TAXA_POR_KM`, `CEM`, `MENOR_NOTA`, `MAIOR_NOTA`, `normalizarCodigo` e métodos utilitários de `ValidadorUtil`).
- **Classes e métodos abstratos (`*` / `<<abstract>>`)**: renderizados em *itálico* (`Usuario`, `Cupom`, `getPerfil()`, `getTipo()`, `getValor()`).
- **Interfaces (`<<interface>>`)**: realização representada por linha tracejada (`..|>`), aplicadas em `Avaliavel`, `Descontavel` e `Repositorio<T>`.
- **Valores monetários**: todos representados estritamente com `BigDecimal` (proibido `double`/`float` para dinheiro).

---

## Diagrama em Mermaid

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
        +toString() String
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
        +equals(o: Object) boolean
        +hashCode() int
        +toString() String
    }

    class Cliente {
        -cpf: String
        -saldo: BigDecimal
        +adicionarCredito(valor: BigDecimal) void
        +debitar(valor: BigDecimal) void
        +estornar(valor: BigDecimal) void
        +atualizarDadosCliente(cpf: String) void
        +getPerfil() String
    }

    class Restaurante {
        -cnpj: String
        -aberto: boolean
        -limitePedidosSimultaneos: int
        +/mediaAvaliacoes: double
        +abrir() void
        +fechar() void
        +podeAceitarPedido(pedidosAtivos: int) boolean
        +atualizarDadosRestaurante(cnpj: String, limitePedidosSimultaneos: int) void
        +adicionarAvaliacao(avaliacao: Avaliacao) void
        +getPerfil() String
    }

    class Motoboy {
        -cpf: String
        -placaVeiculo: String
        -disponivel: boolean
        -saldoGorjetas: BigDecimal
        +/mediaAvaliacoes: double
        +alterarDisponibilidade(disponivel: boolean) void
        +receberGorjeta(valor: BigDecimal) void
        +atualizarDadosMotoboy(cpf: String, placaVeiculo: String) void
        +adicionarAvaliacao(avaliacao: Avaliacao) void
        +getPerfil() String
    }

    class Cardapio {
        +adicionarSecao(secao: SecaoCardapio) void
        +removerSecao(nomeSecao: String) void
        +definirPratoDoDia(item: ItemCardapio) void
        +limparPratoDoDia() void
        +listarItensDisponiveis() List~ItemCardapio~
    }

    class SecaoCardapio {
        -nome: String
        +adicionarItem(item: ItemCardapio) void
        +removerItem(idItem: String) void
    }

    class ItemCardapio {
        -id: String
        -nome: String
        -descricao: String
        -preco: BigDecimal
        -disponivel: boolean
        -pratoDoDia: boolean
        +alterarPreco(novoPreco: BigDecimal) void
        +alterarDisponibilidade(disponivel: boolean) void
        +marcarComoPratoDoDia(ativo: boolean) void
    }

    class Cupom {
        <<abstract>>
        -codigo: String
        -validade: LocalDate
        +normalizarCodigo(codigo: String)$ String
        +estaVigente(hoje: LocalDate) boolean
        +pertenceAoRestaurante(idRestaurante: String) boolean
        +aplicar(idRestaurante: String, subtotal: BigDecimal, hoje: LocalDate) BigDecimal
        +getTipo()* String
        +getValor()* BigDecimal
    }

    class CupomFixo {
        -valor: BigDecimal
        +calcularDesconto(subtotal: BigDecimal) BigDecimal
        +getTipo() String
        +getValor() BigDecimal
    }

    class CupomPercentual {
        -CEM: BigDecimal$
        -percentual: BigDecimal
        +calcularDesconto(subtotal: BigDecimal) BigDecimal
        +getTipo() String
        +getValor() BigDecimal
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
        -dataHoraCriacao: LocalDateTime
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
        +aplicarCupom(cupom: Cupom, dataReferencia: LocalDate) void
        +registrarGorjeta(valorGorjeta: BigDecimal) void
    }

    class ItemPedido {
        -quantidade: int
        -precoUnitario: BigDecimal
        +/subtotalItem: BigDecimal
    }

    class Avaliacao {
        -MENOR_NOTA: int$
        -MAIOR_NOTA: int$
        -nota: int
        -comentario: String
        -horario: LocalDateTime
    }

    class Repositorio~T~ {
        <<interface>>
        +salvar(entidade: T) void
        +buscarPorId(id: String) Optional~T~
        +listarTodos() List~T~
        +remover(id: String) boolean
        +persistir() void
    }

    class ValidadorUtil {
        -ValidadorUtil()
        +validarNome(nome: String)$ String
        +validarTextoObrigatorio(texto: String, nomeCampo: String)$ String
        +validarCpf(cpf: String)$ String
        +validarCnpj(cnpj: String)$ String
        +validarValorPositivo(valor: BigDecimal, nomeCampo: String)$ BigDecimal
        +validarInteiroPositivo(valor: int, nomeCampo: String)$ int
    }

    class ContaService {
        +editarCliente(idCliente: String, nome: String, login: String, telefone: String, endereco: Endereco, cpf: String) Cliente
        +editarRestaurante(idRestaurante: String, nome: String, login: String, telefone: String, endereco: Endereco, cnpj: String, limitePedidos: int) Restaurante
        +editarMotoboy(idMotoboy: String, nome: String, login: String, telefone: String, endereco: Endereco, cpf: String, placaVeiculo: String) Motoboy
        +removerConta(idUsuario: String) void
        +encerrarSessao() void
    }

    %% Herança e Realização de Interfaces
    Usuario <|-- Cliente
    Usuario <|-- Restaurante
    Usuario <|-- Motoboy
    Avaliavel <|.. Restaurante
    Avaliavel <|.. Motoboy
    Descontavel <|.. Cupom
    Cupom <|-- CupomFixo
    Cupom <|-- CupomPercentual

    %% Associações, Agregações e Composições
    Usuario "1" --> "1" Endereco : endereco
    Restaurante "1" *-- "1" Cardapio : cardapio
    Cardapio "1" *-- "0..*" SecaoCardapio : secoes
    Cardapio "0..1" o-- "0..1" ItemCardapio : pratoDoDia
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

    Avaliacao "0..*" --> "1" Cliente : autor
    Avaliacao "0..2" --> "1" Pedido : referenteA
    Restaurante "1" o-- "0..*" Avaliacao : avaliacoes
    Motoboy "1" o-- "0..*" Avaliacao : avaliacoes

    ContaService --> Repositorio : gerencia
    ContaService ..> ValidadorUtil : valida
```

---

## Resumo das Decisões de Modelagem (`DOM-01`)

| Elemento | Decisão de Orientação a Objetos |
|---|---|
| `Usuario` -> `Cliente`, `Restaurante`, `Motoboy` | Herança genuína (*é-um*) respeitando o Princípio da Substituição de Liskov (LSP), centralizando credenciais, telefone e `Endereco`. |
| `Avaliavel` (`<<interface>>`) | Polimorfismo por interface compartilhado apenas entre `Restaurante` e `Motoboy` (`Cliente` não é avaliado no RUFood), evitando poluir `Usuario`. |
| `Descontavel` + `Cupom` (`CupomFixo`, `CupomPercentual`) | Contrato `Descontavel` combinado com método *template* `Cupom.aplicar(...)` que valida restaurante emissor e vigência antes de delegar `calcularDesconto(...)`. |
| `Pedido` `*--` `ItemPedido` | Composição forte: itens do pedido congelam `precoUnitario` (`BigDecimal`) no momento da compra e não existem fora do `Pedido`. |
| `Restaurante` `*--` `Cardapio` `*--` `SecaoCardapio` `*--` `ItemCardapio` | Composição hierárquica do cardápio em seções, com suporte a disponibilidade e destaque de prato do dia. |
| Atributos derivados (`/`) | `/volume` (soma das quantidades dos itens), `/frete` (`R$ 5,00 + R$ 1,50 * |x1-x2| + |y1-y2|`), `/subtotal`, `/desconto`, `/valorTotal` e `/mediaAvaliacoes` são calculados dinamicamente sem estado redundante. |
