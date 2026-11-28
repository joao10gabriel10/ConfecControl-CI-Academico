# ConfecControl — integração contínua

Cópia acadêmica do ConfecControl para a disciplina de Teste de Software. O sistema oferece funcionalidades de gestão de pedidos, produção, estoque e recebimentos. Esta seleção contém o código da aplicação e os testes necessários para a atividade, sem histórico anterior, documentação operacional ou dados de produção.

O backend utiliza Java 17, Spring Boot e Maven; o frontend utiliza React e Vite. A aplicação recebe a URL, o usuário e a senha do banco exclusivamente pelas variáveis `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`. Os testes abaixo usam mocks e não necessitam de banco de dados.

## Integração contínua

O workflow `.github/workflows/ci.yml` é acionado por push ou pull request em `main` e também manualmente. Ele configura Java 17 Temurin, compila o backend e executa as classes `PedidoCriacaoServiceTests`, `AjusteEstoqueServiceTests` e `FinalizacaoProducaoServiceTests` com Maven. Um job independente executa Semgrep usando `p/java` e `p/owasp-top-ten`; `--error` faz o job falhar se houver achados. Os resultados ficam nos logs do job e não são suprimidos.

## Testes locais

Com JDK 17 instalado, execute na raiz:

```sh
chmod +x ./mvnw
./mvnw test "-Dtest=PedidoCriacaoServiceTests,AjusteEstoqueServiceTests,FinalizacaoProducaoServiceTests"
```

No Windows, use `mvnw.cmd` no lugar de `./mvnw`. O Maven Wrapper pode precisar de rede para obter sua distribuição e dependências. O frontend foi incluído como código da aplicação; seus testes originais não integram esta seleção acadêmica.

Após a publicação, abra **Actions** no GitHub, selecione **CI - ConfecControl** e a execução desejada para consultar os resultados. Para execução manual, use **Run workflow** na branch `main`.
