# Plano de entrega — entregáveis não técnicos (RUFood)

Base: `Trabalho Final - V2.pdf` (Orientação a Objetos, DCC/UFJF, prof. Gleiph Ghiotto). Código considerado final.

## Prazos críticos

| Marco | Data | Situação |
| --- | --- | --- |
| Entrega no Google Classroom | 04/10/2026 | **Já passou** (hoje é 06/12/2026). Penalidade de 5 pontos por dia de atraso. Confirmar com o professor se houve entrega e qual é a regra aplicada. |
| Apresentação/entrevista | **até 10/12/2026** | **Faltam 4 dias.** Sem apresentação até essa data, a nota é zero. |

Prioridade imediata: escrever para `gleiph.ghiotto@ufjf.br` e marcar a entrevista. A marcação é responsabilidade do grupo, e todos os 7 integrantes precisam estar presentes (quem faltar fica com zero).

## O que já existe

- Código-fonte Java e `pom.xml` (Maven).
- `README.md` com requisitos, como compilar e rodar, contas de demonstração e roteiro sugerido.
- `arquitetura.html` com a explicação da arquitetura. É o material de partida para a documentação.
- Base de dados preenchida em `data/*.csv` (usuários dos 3 perfis, cardápios, pedidos em vários status, cupons, avaliações).
- Repositório no GitHub, com commits de todos os integrantes. Falta conferir a lista completa (ver item 6).

## O que falta

### 1. Documentação em PDF (principal entregável pendente)

O PDF não pode ser cópia do código. Deve conter:

- [ ] Capa com **nome e matrícula** de todos os autores (matrículas estão no README).
- [ ] **Link do repositório GitHub** (`https://github.com/yannidilly/rufood`).
- [ ] **Logins e senhas** das contas de demonstração, dos três perfis. Copiar a tabela do README.
- [ ] **Instruções de compilação e execução** com Maven, em Linux e Windows (JDK 21, `mvn compile`, comando de execução, `mvn test`).
- [ ] **Organização de classes e pacotes**: `controller`, `exception`, `model`, `repository`, `service`, `ui`, `util`, com a responsabilidade de cada um.
- [ ] **Diagrama de classes** (exportar como imagem a partir do Mermaid de `arquitetura.html` ou refazer, e conferir se bate com o código final).
- [ ] **Decisões de projeto**: estruturas de dados escolhidas (e por quê), arquitetura em camadas, regras de negócio (máquina de estados do pedido, frete, cupom, pagamento por saldo).
- [ ] **Justificativa de cada conceito de OO**, com a **motivação** e os **arquivos e linhas** onde foi aplicado:
  - [ ] Herança
  - [ ] Polimorfismo
  - [ ] Classes abstratas
  - [ ] Interfaces
  - [ ] Coleções
  - [ ] Tratamento de exceções
  - [ ] Leitura e escrita em arquivos
  - [ ] Interface gráfica
- [ ] Persistência: formato dos CSVs e onde ficam os arquivos.
- [ ] Mapeamento dos requisitos da Seção 4 do enunciado para as telas e classes (Cliente, Restaurante, Motoboy, conta), para a banca ver que nada ficou de fora.

Sugestão: escrever em Markdown ou LaTeX a partir do `arquitetura.html` e do README, e exportar para PDF. Os números de linha devem ser tirados do commit final, depois de qualquer ajuste de código.

### 2. Conferências do pacote de entrega

Estas são verificações, não mudanças de funcionalidade.

- [ ] Cabeçalho com nome e matrícula **no início de todos os arquivos-fonte**. Pela checagem de hoje, cerca de 109 dos 137 `.java` não têm o bloco `Autores` (por exemplo `Main.java`). Confirmar se é exigência para o grupo e, se for, padronizar.
- [ ] `mvn clean compile` e `mvn test` passando em **Linux e Windows** (programa que não compila vale zero).
- [ ] Os dados de `data/` estão no estado de demonstração. `usuarios.csv` tem um usuário de teste pessoal (`yanni@email.com`, saldo estranho) que deve ser removido ou resetado antes de entregar.
- [ ] Contas e senhas do relatório conferem com `data/usuarios.csv`.
- [ ] O `pom.xml` gera algo executável de forma simples (ou o comando de execução está documentado sem ambiguidade).
- [ ] Remover `target/` e arquivos soltos do zip (inclusive o PDF do enunciado, se não for necessário).

### 3. Arquivo ZIP

- [ ] Nome identificado com nome e matrícula dos autores.
- [ ] Conteúdo: código-fonte, `pom.xml`, pasta `data/` preenchida, PDF da documentação.
- [ ] Descompactar em outra pasta, compilar e rodar uma vez para garantir que funciona.

### 4. Apresentação e entrevista (15 a 20 min + perguntas)

- [ ] Marcar data e horário por e-mail com o professor (dentro do prazo de 10/12).
- [ ] Confirmar a presença dos 7 integrantes.
- [ ] Montar o roteiro de 15 a 20 min, sem estourar o tempo. Sugestão:
  1. Visão geral e arquitetura (2 a 3 min)
  2. Demo do Cliente: busca, pedido com cupom, saldo, código de entrega, avaliação e gorjeta (4 min)
  3. Demo do Restaurante: cardápio, funcionamento, aceitar e recusar, cupons (3 min)
  4. Demo do Motoboy: disponibilidade, escolher entrega, encerrar com código, extrato (3 min)
  5. Conceitos de OO no código: herança, polimorfismo, abstratas, interfaces, exceções, arquivos (3 a 4 min)
  6. Perguntas
- [ ] Ensaiar a demo completa com os dados preenchidos e o roteiro de contas do README.
- [ ] Ter um plano B caso a demo falhe (ambiente já compilado, prints ou vídeo curto).
- [ ] Cada integrante estudar **todo** o código, não só a sua parte. As perguntas são individuais e uma resposta fraca penaliza o grupo. Fazer um ensaio de perguntas cruzadas (um integrante pergunta sobre a parte do outro).

### 5. Envio no Google Classroom

- [ ] Confirmar com o professor como proceder, já que o prazo de 04/10/2026 passou. Se a entrega original ainda não foi feita, enviar o quanto antes.
- [ ] Um integrante envia, e o grupo confere se o arquivo subiu corretamente.

### 6. Contribuições no GitHub

O enunciado diz que quem não tiver commits recebe zero.

- [ ] Conferir que os 7 integrantes têm commits. O histórico mostra: Yanni, DaviSinon / Davi / Davi Santos / Davi Sinon, MarcosCesar, BeGuima / Be-Guima, Diego-MarquesLOKT / Diego Marques, Mariana Piffano / Mariana-Piffano e castilhos30. **Não aparece nenhum autor identificável como Davi Reis Ciribelli (202465105A)**; confirmar se algum dos nomes acima é essa pessoa. Caso contrário, ver com o grupo e o professor.
- [ ] Unificar identidades com `.mailmap` se quiser que a contagem fique legível (opcional).
- [ ] Manter o repositório privado até a avaliação e dar acesso ao professor se ele pedir.

## Cronograma sugerido (até 10/12)

| Dia | Tarefas |
| --- | --- |
| 06/12 (dom) | Enviar e-mail ao professor para marcar a entrevista e perguntar sobre a entrega atrasada. Dividir a escrita do PDF. Conferir commits e matrículas. |
| 07/12 (seg) | Rascunho completo do PDF (organização, diagrama, decisões). Padronizar cabeçalhos dos arquivos, se necessário. |
| 08/12 (ter) | Seção de conceitos de OO com arquivos e linhas. Revisão cruzada do PDF. Limpar `data/`, gerar o zip e testar em Linux e Windows. |
| 09/12 (qua) | Ensaio da apresentação com cronômetro e perguntas cruzadas. Entrega final, se ainda pendente. |
| 10/12 (qui) | **Prazo-limite da apresentação.** Presença de todos. |

Quanto antes a entrevista for marcada, mais folga o grupo tem. Se o professor só tiver horário no último dia, não há margem para remarcar.

## Divisão sugerida do trabalho

| Frente | Responsável (sugestão) |
| --- | --- |
| Contato com o professor e agendamento | 1 pessoa |
| PDF: capa, instruções de build, contas, organização de pacotes | 1 pessoa |
| PDF: diagrama de classes e decisões de projeto | 1 a 2 pessoas |
| PDF: conceitos de OO com arquivos e linhas | 2 pessoas (dividir os conceitos) |
| Zip, dados de demonstração, teste em Windows/Linux | 1 pessoa |
| Roteiro e ensaio da apresentação | Todos |
