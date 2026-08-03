#!/usr/bin/env node
/**
 * Popula a coleção `events` do Firestore com os eventos de amostra que antes viviam em
 * `app/src/main/assets/events.json`. O app não lê mais esse arquivo (todos os eventos vêm do
 * Firestore) — este script é a forma de colocar dados de exemplo no projeto do Firebase.
 *
 * Uso:
 *   1. npm install
 *   2. Baixe uma chave de conta de serviço (Firebase Console > Configurações do projeto >
 *      Contas de serviço > Gerar nova chave privada) e salve como
 *      scripts/seed-firestore/service-account.json (já está no .gitignore).
 *   3. node seed.js
 */
const admin = require('firebase-admin');
const events = require('./events.seed.json');

admin.initializeApp({
  credential: admin.credential.cert(require('./service-account.json')),
});

const db = admin.firestore();

async function seed() {
  const batch = db.batch();
  for (const event of events) {
    const { id, date, endDate, ...rest } = event;
    const data = {
      ...rest,
      // O campo `id` também precisa ir DENTRO do documento (não só como ID do documento no
      // Firestore) — é ele que o app usa como Event.id; sem isso todo evento cai no default
      // de EventDto (string vazia), e a lista quebra por chave de item duplicada.
      id,
      // EventDto.date/endDate são Timestamp no Android — gravar como string (o que `data`
      // traria direto do JSON) quebra a desserialização do lado do app com um erro genérico.
      date: admin.firestore.Timestamp.fromDate(new Date(date)),
      endDate: admin.firestore.Timestamp.fromDate(new Date(endDate)),
    };
    batch.set(db.collection('events').doc(id), data);
  }
  await batch.commit();
  console.log(`Seeded ${events.length} events into Firestore.`);
}

seed()
  .catch((error) => {
    console.error('Failed to seed Firestore:', error);
    process.exitCode = 1;
  })
  .finally(() => admin.app().delete());
