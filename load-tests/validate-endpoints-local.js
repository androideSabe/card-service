import http from 'k6/http';
import { check } from 'k6';

const BASE_URL = 'http://localhost:8080';

export const options = {
  vus: 1,
  iterations: 1,
};

export default function () {
  const idempotencyKey = crypto.randomUUID();
  const createBody = JSON.stringify({
    pan: "4532015112830366",
    expirationMonth: 12,
    expirationYear: 2027,
    cardholderName: "Juan Perez"
  });

  const createRes = http.post(BASE_URL + '/cards', createBody, {
    headers: {
      'Content-Type': 'application/json',
      'Idempotency-Key': idempotencyKey
    }
  });

  console.log('CREATE -> Status: ' + createRes.status);
  console.log('CREATE -> Body: ' + createRes.body);

  check(createRes, { 'create status is 201': (r) => r.status === 201 });

  const card = JSON.parse(createRes.body);
  const cardId = card.id;

  const getRes = http.get(BASE_URL + '/cards/' + cardId);
  console.log('GET BY ID -> Status: ' + getRes.status);
  console.log('GET BY ID -> Body: ' + getRes.body);
  check(getRes, { 'get status is 200': (r) => r.status === 200 });

  const listRes = http.get(BASE_URL + '/cards?limit=10');
  console.log('LIST -> Status: ' + listRes.status);

  const searchRes = http.get(BASE_URL + '/cards/search?last4=0366');
  console.log('SEARCH -> Status: ' + searchRes.status);

  const healthRes = http.get(BASE_URL + '/health');
  console.log('HEALTH -> Status: ' + healthRes.status);
  console.log('HEALTH -> Body: ' + healthRes.body);
}