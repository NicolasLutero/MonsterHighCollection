# Aplicativo mobile

O cliente usa uma interface web mobile-first empacotada no Android com
Capacitor. Ele não depende do catálogo server-rendered nem usa entidades JPA:
consome apenas a API REST do projeto em `Web/`.

## Acesso local

Na primeira abertura, informe seu nome e crie uma senha com pelo menos oito
caracteres. O aplicativo salva o perfil e um hash PBKDF2 com salt aleatório no
armazenamento local; a senha não é salva. Nas próximas aberturas, será pedida
somente a senha. O botão **Sair** bloqueia a tela, assim como colocar o app em
segundo plano.

Esse acesso protege apenas o perfil neste dispositivo. Não é uma conta remota,
não sincroniza dados pessoais e não substitui autenticação de servidor. O perfil
local pode ser apagado limpando os dados do aplicativo.

## Executar no navegador

Requer Node.js 22.12 ou superior. Copie `.env.example` para `.env`. Se a API
Spring Boot estiver rodando na mesma máquina, use:

```dotenv
VITE_API_BASE_URL=http://localhost:8080/api/mobile/v1
```

Então execute:

```powershell
npm install
npm run dev
```

## Preparar o APK

Para o emulador Android, o valor padrão da API é
`http://10.0.2.2:8080/api/mobile/v1`, que aponta para a máquina host. Em um
dispositivo físico, substitua `10.0.2.2` pelo IP da máquina na rede local e
garanta que o celular consiga alcançar a porta do servidor.

Com Android Studio e Android SDK instalados:

```powershell
py gerar_apk.py
```

O APK de depuração é gerado em
`android/app/build/outputs/apk/debug/app-debug.apk`. Use `npm run android:open`
para abrir o projeto Android no Android Studio.
O script instala as dependências npm, cria a plataforma Android na primeira
execução, sincroniza a interface e chama o Gradle para montar o APK.
Ele procura automaticamente um JDK 17–24 instalado, incluindo o JDK 21 do
Android Studio e instalações comuns do Eclipse Adoptium.

O `cleartext` HTTP está habilitado para desenvolvimento local. Antes de
distribuir o aplicativo, hospede a API em HTTPS, remova essa permissão e gere
um novo APK.

## API utilizada

`GET /api/mobile/v1/catalog/dolls` retorna as bonecas do catálogo com nome,
coleção, personagens, valor estimado e variação dos últimos sete dias. A API é
somente de leitura para os dados pessoais. O app também usa
`GET /api/mobile/v1/catalog/dolls/{id}/accessories` para obter os acessórios
cadastrados de cada boneca. O app verifica
`GET /api/mobile/v1/catalog/health` a cada cinco segundos e recarrega o catálogo
quando a conexão é restabelecida.

O endereço do servidor pode ser configurado pela aba **Servidor** no app.
Em um celular físico, use o IPv4 do computador na rede Wi-Fi, por exemplo
`http://192.168.1.20:8080`; `10.0.2.2` é reservado ao emulador Android. O
servidor precisa estar em execução e o firewall do computador deve permitir
conexões de entrada na porta 8080 pela rede privada.

## Telas do aplicativo

As telas **Servidor**, **Catálogo**, **Whish List** e **Coleção Pessoal** são
percorridas deslizando para a esquerda ou direita. **Servidor** configura o
endereço, mostra o status, permite verificar a conexão manualmente e baixar o
APK. **Catálogo** lista as bonecas; toque em uma para expandir os acessórios.
Os detalhes da conexão aparecem no catálogo somente se a conexão cair.

As bonecas da Whish List e da Coleção Pessoal, as anotações, exemplares e
acessórios conhecidos ficam salvos localmente no dispositivo e continuam
disponíveis sem conexão. Cada exemplar da coleção tem anotações e checklist de
acessórios próprios. Os dados pessoais não são enviados nem sincronizados com
o servidor. O app não mantém uma cópia local do catálogo completo: ao perder a
conexão, exibe somente bonecas salvas na Whish List ou na Coleção Pessoal.

O servidor disponibiliza o APK em
`GET /api/mobile/v1/app/download`. Por padrão, ele procura o arquivo em
`../Mobile/android/app/build/outputs/apk/debug/app-debug.apk`, relativo ao
diretório de execução do servidor. Configure `MOBILE_APK_PATH` para apontar para
o APK distribuído em outros ambientes.
