import http from 'k6/http';
import { sleep } from 'k6';

export const options = {
  vus: 5,
  duration: '30s',
};

export default function () {
  const res = http.get('https://card-service.androidehub.com/health');
  const body = JSON.parse(res.body);
  console.log(`Status: ${res.status} - Instance: ${body.instance}`);
  sleep(1);
}