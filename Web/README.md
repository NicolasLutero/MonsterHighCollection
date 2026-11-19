# MonsterHighCollection

Execute os comandos abaixo a partir da pasta `Web`. Para atualizar um banco
existente, rode o runner de migrações:

```powershell
.\mvnw.cmd -q -DskipTests compile exec:java
```

O runner usa as configurações de conexão de `application.properties`. Se preferir,
defina `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e
`SPRING_DATASOURCE_PASSWORD` no ambiente para sobrescrevê-las. Ele registra as
migrações em `public.schema_migration`, executa cada uma em uma transação e pode
ser executado novamente com segurança. Se uma migração já tiver sido aplicada
manualmente e as alterações estiverem completas, o runner detecta isso e apenas
a registra no histórico.

As migrações V2 e V3 convertem os vínculos de ofertas em itens individuais com
conservação entre `0` e `1` e adicionam as colunas de variação de sete dias.

Na inicialização, o Monster High Collection envia todas as ofertas ao serviço
Python em `POST /analisar`. O serviço retorna as séries temporais de valores
unitários; o Java atualiza os valores previstos das bonecas e acessórios e
calcula cada oferta pela soma dos itens ponderados por conservação. No CRUD de
ofertas, o botão **Ver influência desta oferta** envia ao estimador as ofertas
cadastradas e a oferta em análise, ainda não salva. A resposta compara os valores
unitários e os totais previstos das ofertas antes e depois da simulação, exibindo
variações de pelo menos 1%. A simulação usa `POST /analisar_temporario`, que não
grava payload, resposta ou diagnósticos no log do estimador, e não persiste
estimativas no banco. O recálculo persistente continua ocorrendo na inicialização
do sistema.

O serviço estimador é iniciado junto com o servidor a partir do executável
PyInstaller em `Web/servico-estimador/estimador-preco.exe`. O Java aguarda a
API local ficar pronta antes de concluir a inicialização e encerra o processo
do estimador ao desligar. O arquivo de auditoria é gravado em
`Web/servico-estimador/logs/auditoria.jsonl`. Para substituir o executável ou
ajustar host/porta, use `estimador.servico.executavel`,
`estimador.servico.host` e `estimador.servico.porta`; o início automático pode
ser desativado com `estimador.servico.embutido.enabled=false`.

Para executar automaticamente todos os testes e exibir os resultados agrupados
por pacote, classe e caso de teste, execute na pasta `Web`:

```powershell
.\mvnw.cmd -q clean verify exec:java "-Dexec.mainClass=collection.servidor.ServidorApplicationTests" "-Dexec.classpathScope=test"
```

O Maven/JUnit descobre automaticamente as classes e métodos de teste em
`Web/src/test/java`; não é necessário registrá-los no lançador. A saída é resumida
por pacote e classe, seguida da cobertura JaCoCo por pacote. Falhas são exibidas
com seus detalhes e fazem o comando terminar com código diferente de zero. O
build também falha se a cobertura de linhas ficar abaixo de 90% no total ou 80%
em qualquer pacote.

Para consultar novamente somente a cobertura depois de gerar o relatório:

```powershell
.\mvnw.cmd -q clean verify
.\mvnw.cmd -q exec:java "-Dexec.mainClass=collection.servidor.CoberturaPorPacote" "-Dexec.classpathScope=test"
```

O relatório HTML completo também fica em `target/site/jacoco/index.html`.
