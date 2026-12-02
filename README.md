# Monster High Collection

O repositório contém duas aplicações:

- [`Web/`](Web/README.md): aplicação Spring Boot existente e API do catálogo.
- [`Mobile/`](Mobile/README.md): interface mobile empacotável como APK com Capacitor.

O app mobile usa a API do servidor em `GET /api/mobile/v1/catalog/dolls`.
Configure a URL da API em `Mobile/.env` antes de executar ou empacotar o app.
O servidor também disponibiliza o APK em `GET /api/mobile/v1/app/download`;
`MOBILE_APK_PATH` pode apontar para o arquivo APK publicado.
