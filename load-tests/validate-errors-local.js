import http from 'k6/http';
import { check } from 'k6';

const BASE_URL = 'http://localhost:8080';

export const options = {
  vus: 1,
  iterations: 1,
};

export default function () {
  // 1. PAN inválido (falla Luhn) -> 400
  const invalidPanBody = JSON.stringify({
    pan: "4532015112830368",
    expirationMonth: 12,
    expirationYear: 2027,
    cardholderName: "Test Invalid Pan"
  });

  const invalidPanRes = http.post(BASE_URL + '/cards', invalidPanBody, {
    headers: { 'Content-Type': 'application/json', 'Idempotency-Key': crypto.randomUUID() }
  });

  console.log('INVALID PAN -> Status: ' + invalidPanRes.status);
  check(invalidPanRes, { 'invalid PAN returns 400': (r) => r.status === 400 });

  // 2. Tarjeta expirada -> 400
  const expiredBody = JSON.stringify({
    pan: "4532015112830366",
    expirationMonth: 1,
    expirationYear: 2020,
    cardholderName: "Test Expired"
  });

  const expiredRes = http.post(BASE_URL + '/cards', expiredBody, {
    headers: { 'Content-Type': 'application/json', 'Idempotency-Key': crypto.randomUUID() }
  });

  console.log('EXPIRED -> Status: ' + expiredRes.status);
  check(expiredRes, { 'expired card returns 400': (r) => r.status === 400 });

  // 3. Tarjeta no encontrada (ID random) -> 404
  const notFoundRes = http.get(BASE_URL + '/cards/00000000-0000-0000-0000-000000000000');

  console.log('NOT FOUND -> Status: ' + notFoundRes.status);
  console.log('NOT FOUND -> Body: ' + notFoundRes.body);
  check(notFoundRes, { 'not found returns 404': (r) => r.status === 404 });

  // 4. last4 inválido (letras en vez de números) -> 400
  const invalidLast4Res = http.get(BASE_URL + '/cards/search?last4=abcd');

  console.log('INVALID LAST4 -> Status: ' + invalidLast4Res.status);
  console.log('INVALID LAST4 -> Body: ' + invalidLast4Res.body);
  check(invalidLast4Res, { 'invalid last4 returns 400': (r) => r.status === 400 });

  // 5. Idempotencia: mismo key, mismo resultado
  const sameKey = crypto.randomUUID();
  const bodyA = JSON.stringify({
    pan: "4532015112830366",
    expirationMonth: 12,
    expirationYear: 2027,
    cardholderName: "Idempotency Test"
  });

  const firstCall = http.post(BASE_URL + '/cards', bodyA, {
    headers: { 'Content-Type': 'application/json', 'Idempotency-Key': sameKey }
  });
  const secondCall = http.post(BASE_URL + '/cards', bodyA, {
    headers: { 'Content-Type': 'application/json', 'Idempotency-Key': sameKey }
  });

  console.log('IDEMPOTENCY 1st -> Status: ' + firstCall.status);
  console.log('IDEMPOTENCY 2nd -> Status: ' + secondCall.status);
  check(secondCall, {
    'idempotent call returns same card id': (r) => JSON.parse(r.body).id === JSON.parse(firstCall.body).id,
  });
}