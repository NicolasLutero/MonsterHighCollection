# MonsterHighCollection

Para atualizar um banco existente, execute o runner de migrações a partir da raiz
do projeto:

```powershell
.\mvnw -q -DskipTests compile exec:java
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
