# Roteiro de demonstração (aprox. 2 minutos)

**1 — Objetivo (Alan)**
"O CineTrack é uma aplicação simples de avaliações de filmes. Nesta etapa, conectamos uma interface em Java ao banco MySQL definido no Checkpoint II."

**2 — Banco e modelo (Levi)**
"O sistema usa quatro tabelas: gêneros, usuários, filmes e avaliações. No DER definimos três relacionamentos: um gênero para vários filmes, um usuário para várias avaliações e um filme para várias avaliações."

**3 — Cadastro (Alan)**
"Vamos cadastrar um gênero, um usuário e um filme. Ao salvar, o aplicativo envia comandos INSERT ao MySQL. Os registros são listados nas tabelas da interface."

**4 — JOIN (Levi)**
"Agora registramos uma avaliação. Na listagem, uma consulta JOIN reúne informações das tabelas avaliações, usuários e filmes para mostrar o nome do usuário, o título do filme e a nota na mesma linha."

**5 — Conclusão (Alan)**
"Assim demonstramos a integração entre Java e MySQL e o uso dos relacionamentos do banco."

## Conferência antes do vídeo

- MySQL80 está em execução;
- Uma janela do CineTrack abre e conecta à base cinetrack;
- Cadastrar gênero funciona;
- Cadastrar usuário funciona;
- Cadastrar filme com um gênero funciona;
- Cadastrar avaliação funciona;
- A aba de avaliações exibe os dados da consulta JOIN;
- Capturar vídeo curto mostrando essas ações (se o professor solicitar demonstração em vídeo).

## Nota sobre autoria

Apresentem as contribuições reais de cada integrante. O DER desenhado à mão é uma contribuição do Levi; a implementação Java pode ser atribuída a quem a realizou. Ter só um usuário enviando commits não é, por si só, prova de que só ele participou de todas as etapas.
