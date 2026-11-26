# CineTrack — Java + MySQL

Projeto da disciplina Banco de Dados. Aplicação desktop em Java Swing conectada ao MySQL pelo JDBC.

## O que faz

- Cadastra gêneros, usuários e filmes;
- Registra avaliações (nota de 0 a 10 e comentário);
- Lista filmes com seus gêneros e avaliações com os nomes de usuários e filmes via `JOIN`;
- Usa as quatro tabelas e as chaves estrangeiras definidas no Checkpoint II.

## Requisitos

- JDK 17 ou mais recente;
- Maven (ou IDE com suporte a Maven, como NetBeans/IntelliJ);
- MySQL Server 8.0 com o banco `cinetrack` criado.

## Como executar

1. Abra o **MySQL Workbench**. Se ainda não tiver o banco, execute o arquivo `banco/schema.sql`.
2. Abra esta pasta (`CineTrack_Checkpoint_III`) como **projeto Maven** no NetBeans/IntelliJ.
3. Aguarde a IDE baixar a dependência MySQL Connector/J declarada em `pom.xml`.
4. Execute a classe `br.ifce.cinetrack.CineTrackApp` (contém o método `main`).
5. Informe o usuário `root` e a **senha do seu MySQL local** quando a janela pedir. A senha não é gravada no projeto.

Se você tiver o Maven instalado no terminal, também funciona:

```bash
mvn compile exec:java
```

## Demonstração rápida

1. Aba **Gêneros**: cadastre `Ficção Científica`.
2. Aba **Usuários**: cadastre um nome de teste.
3. Aba **Filmes**: cadastre `Interestelar`, ano `2014`, e selecione o gênero.
4. Aba **Avaliações (JOIN)**: selecione o usuário e o filme, atribua uma nota e comentário.
5. Confira o resultado: a tabela de avaliações mostra **usuário, filme, nota e comentário**, reunidos com `JOIN`.

## Exemplo da consulta de avaliação

```sql
SELECT u.nome, f.titulo, a.nota, a.comentario
FROM avaliacoes a
JOIN usuarios u ON a.id_usuario = u.id_usuario
JOIN filmes f ON a.id_filme = f.id_filme
ORDER BY a.id_avaliacao DESC;
```

## Organização das responsabilidades

Documentar de acordo com as contribuições reais: DER no papel/modelagem, schema SQL, implementação da interface, testes, apresentação. Os commits registram quem enviou cada alteração, não necessariamente todos os que contribuíram com planejamento ou materiais offline.

## Observação

A interface foi montada para uma demonstração local; não inclui autenticação de usuários nem distribuição em rede. O MySQL Server deve estar ligado na máquina que executa o programa.
