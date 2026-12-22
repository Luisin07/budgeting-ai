# Budgeting AI: orçamento por comando de voz

API REST em Java que registra e consulta gastos a partir de um áudio. Você fala "gastei 80 reais no mercado", a IA entende a intenção, executa uma função real da aplicação e responde em áudio.

Projeto do desafio de Spring AI da DIO, evoluído a partir do [módulo 05 da trilha de Spring Boot](https://github.com/digitalinnovationone/dio-spring-boot-learning-track/tree/main/05-spring-ai), do expert Poiani.

## Como funciona

1. O cliente envia um arquivo de áudio para `POST /transactions/ai`.
2. O `TranscriptionModel` transforma o áudio em texto.
3. O `ChatClient` interpreta o pedido e escolhe uma ferramenta (Tool Calling).
4. O caso de uso valida e salva, ou consulta, os dados no MySQL.
5. O `TextToSpeechModel` transforma a resposta final em MP3.

A IA só escolhe qual caso de uso chamar. As regras ficam no domínio, e os endpoints REST usam os mesmos casos de uso.

## O que eu melhorei

### 1. Total gasto por categoria

Nova ferramenta `summarize-transactions-by-category`, também disponível em `GET /transactions/{category}/summary`. A soma é feita em Java, em centavos, porque modelos de linguagem podem errar contas.

### 2. Correção do valor em reais

O valor é gravado em centavos, mas o projeto base o devolvia sem dividir por 100: um gasto de R$ 80,50 (`8050`) voltava como `8050.0`. Agora volta como `80.5`.

### 3. Validação antes de salvar

Descrição vazia, valor zero ou negativo e categoria ausente são recusados. A regra fica em `Transaction`, então vale para o REST e para a IA. No REST, a resposta é `400`. Na IA, o motivo volta ao modelo, que é instruído a explicá-lo.

### 4. Testes sem chave e sem Docker

Testes das regras acima e de inicialização da aplicação com banco H2 em memória. Os testes que chamam a OpenAI (`*IT`) só rodam quando `OPENAI_API_KEY` está definida. O GitHub Actions executa a suíte a cada push.

## Tecnologias

Java 25, Spring Boot 4, Spring AI 2 (OpenAI), Spring Data JPA, MySQL, Docker Compose, Gradle, Lombok, JUnit e H2 (testes).

## Como executar

Você precisa de JDK 25, Docker em execução e uma chave da API da OpenAI com créditos.

Linux ou macOS:

```bash
export OPENAI_API_KEY="sua_chave"
./gradlew bootRun
```

Windows (PowerShell):

```powershell
$env:OPENAI_API_KEY="sua_chave"
.\gradlew.bat bootRun
```

O MySQL sobe sozinho pelo `compose.yml`. A API fica em `http://localhost:8080`. Nunca envie sua chave para o GitHub.

## Como testar

Testes automatizados: `./gradlew test`

Os exemplos usam a sintaxe do bash. No Windows, use o Git Bash.

### Fluxo principal, com áudio

```bash
curl -X POST http://localhost:8080/transactions/ai \
  -F "file=@src/test/resources/audio/recording-1.m4a" \
  -o resposta.mp3
```

Abra `resposta.mp3` para ouvir a resposta. Para testar o total, grave um áudio perguntando "quanto gastei no mercado?" e envie do mesmo jeito.

### REST

Na entrada, `amount` é em centavos. Nas respostas, os valores são em reais.

```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{"description":"Mercado","category":"GROCERIES","amount":8050}'

curl http://localhost:8080/transactions/GROCERIES

curl http://localhost:8080/transactions/GROCERIES/summary
```

Em um banco vazio, o resumo depois desse cadastro é:

```json
{"category":"GROCERIES","transactionCount":1,"total":80.5}
```

Um valor inválido retorna `400`:

```bash
curl -i -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{"description":"Mercado","category":"GROCERIES","amount":0}'
```

Categorias disponíveis: `GROCERIES`, `PHARMA` e `AUTO`.

## O que eu aprendi

- A IA não salva nada sozinha. Com Tool Calling, ela só decide qual método do meu código chamar e com quais dados. Quem executa e valida é o Java.
- Conta não fica com a IA. Modelo de linguagem pode errar soma, então o total por categoria é calculado no código, em centavos.
- Regra de negócio fica no domínio. Coloquei a validação em `Transaction`, e ela passou a valer para o REST e para a IA sem repetir código.
- Dinheiro em centavos evita erro de arredondamento, mas precisa ser convertido na saída. O projeto base esquecia de dividir por 100, e eu provei o bug com um teste.
- Dá para testar as regras sem depender de nada externo: usei um repositório em memória e o banco H2, sem chave da OpenAI e sem Docker.
- **Testes sem dependência externa:** com um repositório em memória e H2, as regras são testadas sem chave da OpenAI e sem Docker.

## Status dos testes

- Os testes automatizados (validação, cálculo do resumo, conversão de centavos e inicialização da aplicação) rodam no GitHub Actions e passam.
- Não executei o fluxo de áudio com a API real da OpenAI. Os comandos para testá-lo estão em "Como testar".
