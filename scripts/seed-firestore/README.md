# Seed do Firestore (eventos de amostra)

O app não lê mais `assets/events.json` — todos os eventos vêm da coleção `events` no Cloud
Firestore. Este script popula essa coleção com os mesmos 12 eventos de amostra que existiam
no JSON, convertidos para o novo formato (`EventDto`).

## Passo a passo

1. Instale as dependências:
   ```
   npm install
   ```
2. No [Firebase Console](https://console.firebase.google.com/), abra o projeto usado pelo app
   (o mesmo do `app/google-services.json`) → **Configurações do projeto** → **Contas de
   serviço** → **Gerar nova chave privada**. Salve o arquivo baixado como
   `service-account.json` nesta pasta (`scripts/seed-firestore/`) — já está no `.gitignore`,
   nunca deve ser versionado.
3. Rode o script:
   ```
   node seed.js
   ```

Isso grava (ou sobrescreve, se já existirem) os documentos `events/evt-001` .. `events/evt-012`.

## Depois de popular os dados

Publique as regras de segurança e os índices compostos (`firestore.rules`/
`firestore.indexes.json`, na raiz do repositório) — sem isso, eventos/ingressos não carregam
(regras) e a aba "Meus ingressos" falha com `FAILED_PRECONDITION` (falta o índice composto
`tickets` por `userId` + `purchaseDate`):
```
firebase deploy --only firestore
```
(requer a [Firebase CLI](https://firebase.google.com/docs/cli) autenticada no mesmo projeto).
