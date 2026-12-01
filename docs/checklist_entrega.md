# Checklist Executável de Fechamento e Entrega — RUFood (`QUA-06`)

**Autor responsável (Membro 4):** Davi Santos (`202565136AC`)

Execute os scripts automatizados (`.\verificar_entrega.ps1` no Windows e `./verificar_entrega.sh` no Linux) ou revise cada item abaixo antes de enviar o arquivo `.zip` no Google Classroom.

---

## 1. Compilação, Testes e Execução Multiplataforma

- [x] `mvn clean compile` (ou `./mvnw clean compile`) executa sem erros e sem *warnings* em Windows e Linux.
- [x] `mvn test` (ou `./mvnw test`) executa e aprova todos os cenários obrigatórios de regras de negócio (`15` testes JUnit 5 passando: validações de dados, distância de Manhattan e frete `R$ 12,50`, saldo/pagamento/estorno, cupons fixo/percentual/vencido/outro restaurante, volume e transições de `Pedido`, código de entrega, avaliação/gorjeta, edição/remoção de contas e carga inicial).
- [x] `java -cp target/classes com.rufood.Main --cli` inicializa a base pré-preenchida e grava os arquivos em `data/`.
- [x] `java -cp target/classes com.rufood.ui.JanelaGerenciamentoConta` abre a tela Swing de gerenciamento de conta usando exclusivamente *Layout Managers* e `pack()` (zero `setLayout(null)`).

## 2. Padrões de Código e Cabeçalhos Obrigatórios

- [x] **Todos** os arquivos `.java` em `src/main/java` e `src/test/java` iniciam com comentário contendo nome e matrícula dos autores.
- [x] Todos os valores financeiros utilizam `java.math.BigDecimal` instanciado via `String` e comparado via `.compareTo(...) == 0` (nenhum `double`/`float` para dinheiro).
- [x] Todos os atributos de domínio são `private`, listas expostas são cópias defensivas imutáveis (`Collections.unmodifiableList`) e remoções utilizam `Iterator`.
- [ ] `[TODO na integração final do grupo]` Substituir classes marcadas com `// TODO: Substituir pela implementação real do [Membro X]` pelas branches revisadas dos colegas e incluir as matrículas completas de todos os integrantes nos cabeçalhos compartilhados.

## 3. Documentação Final em PDF e Base Pré-Preenchida

- [x] Diagrama de Classes UML atualizado em `docs/diagrama_classes.md` e `docs/diagrama_classes.puml`.
- [x] Relatório técnico atualizado com linhas reais em `docs/relatorio_tecnico.md`, `docs/relatorio_tecnico.html` e exportado em `docs/relatorio_tecnico.pdf`.
- [x] Base de dados pré-preenchida presente em `data/` (`usuarios.txt`, `cardapios.txt`, `cupons.txt`, `pedidos.txt`) com logins e senhas documentados no relatório.
- [ ] `[TODO na integração final do grupo]` Preencher matrículas faltantes dos demais colegas na capa do relatório e reexportar `docs/relatorio_tecnico.pdf` caso linhas mudem após o último *merge*.

## 4. Pacote `.zip` para o Google Classroom

- [x] Arquivo `.zip` gerado com identificação de nome e matrícula (`RUFood_DaviSantos_202565136AC.zip`) contendo:
  - `src/` (código-fonte principal e testes JUnit)
  - `pom.xml`, `mvnw`, `mvnw.cmd` e `.mvn/`
  - `data/` (arquivos da base de dados pré-preenchida)
  - `docs/` (Diagrama UML e Relatório Técnico em PDF/HTML/MD)
  - `README.md`, `verificar_entrega.ps1` e `verificar_entrega.sh`
  - *(Sem pastas `target/` ou binários temporários desnecessários)*
