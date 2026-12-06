# RUFood

Sistema de venda de comidas em Java (Swing) com três perfis: Cliente, Restaurante e Motoboy. Trabalho prático de Orientação a Objetos (DCC/UFJF).

A documentação completa (arquitetura, diagramas e decisões de projeto) está em [`docs/documentacao.md`](docs/documentacao.md).

## Requisitos

- JDK 21
- Maven

Conferir com `java -version` e `mvn -version`. No Ubuntu/Debian: `sudo apt install openjdk-21-jdk maven`. No Windows: JDK em https://adoptium.net e Maven em https://maven.apache.org/download.cgi, com `JAVA_HOME` configurado e a pasta `bin` do Maven no `PATH`.

## Compilar e executar

Na raiz do projeto (a pasta `data/` é lida a partir do diretório atual):

```bash
mvn compile
java -cp target/classes com.rufood.Main
```

## Contas de demonstração

A pasta `data/` já traz usuários, cardápios, cupons e pedidos em várias situações.

| Perfil | Login | Senha |
| --- | --- | --- |
| Cliente | `cliente@example.com` | `ClienteDemo123` |
| Cliente (com histórico) | `ana@example.com` | `AnaDemo123` |
| Restaurante | `restaurante@example.com` | `RestauranteDemo123` |
| Restaurante (pizzaria) | `pizzaria@example.com` | `PizzariaDemo123` |
| Motoboy | `motoboy@example.com` | `MotoboyDemo123` |
| Motoboy | `beto@example.com` | `BetoDemo123` |

Cupons para testar: `BEMVINDO10` e `LANCHE5` (Restaurante Demonstração), `PIZZA5` e `PIZZA10` (Pizzaria).

## Autores

- Bernardo Guimarães Paio Martins - 202535042
- Davi Henrique Da Costa Santos - 202565136AC
- Marcos César Castilhos Zamboni - 202565192AB
- Diego Gilberto Marques - 202565516B
- Mariana Silva Piffano - 202565610C
- Yanni Abritta Brito Dilly - 202565107AC
- Davi Reis Ciribelli - 202465105A
