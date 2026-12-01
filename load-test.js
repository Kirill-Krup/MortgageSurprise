import http from 'k6/http';
import { check, group, sleep } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const BANKSIM_URL = __ENV.BANKSIM_URL || 'http://localhost:8082';
const SCORING_URL = __ENV.SCORING_URL || 'http://localhost:8083';
const BYPASS_HEADER = __ENV.BYPASS_HEADER || 'X-Load-Test-Bypass';
const BYPASS_TOKEN = __ENV.BYPASS_TOKEN || '';

export const options = {
  stages: [
    { duration: '15s', target: 20 },
    { duration: '30s', target: 20 },
    { duration: '10s', target: 0 },
  ],
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<1000'],
  },
};

function baseHeaders(extra = {}) {
  const headers = {
    'Content-Type': 'application/json',
    ...extra,
  };
  if (BYPASS_TOKEN) {
    headers[BYPASS_HEADER] = BYPASS_TOKEN;
  }
  return headers;
}

export function setup() {
  const uniqueEmail = `k6_load_${Date.now()}@example.com`;
  const registerRes = http.post(
    `${BASE_URL}/api/v1/auth/register`,
    JSON.stringify({
      email: uniqueEmail,
      password: 'Password123!',
      firstName: 'Load',
      lastName: 'Tester',
    }),
    { headers: baseHeaders() }
  );

  check(registerRes, {
    'setup register status is 201': (r) => r.status === 201,
  });

  let token = '';
  try {
    token = registerRes.json('accessToken') || '';
  } catch (_) {
    token = '';
  }

  return { token };
}

export default function (data) {
  const headers = baseHeaders();

  group('mortgagesurprise - mortgage calculator', () => {
    const price = 8000000 + ((__VU + __ITER) % 5) * 1000000;
    const res = http.post(
      `${BASE_URL}/api/v1/calculator/calculate`,
      JSON.stringify({
        propertyPrice: price,
        downPayment: 2000000,
        termMonths: 240,
        annualInterestRate: 18.5,
        paymentType: 'ANNUITY',
        currency: 'RUB',
      }),
      { headers }
    );
    check(res, {
      'mortgage calculate 200': (r) => r.status === 200,
    });
  });

  group('mortgagesurprise - microloan calculator', () => {
    const amount = 10000 + ((__VU + __ITER) % 5) * 5000;
    const res = http.post(
      `${BASE_URL}/api/v1/calculator/microloan`,
      JSON.stringify({
        amount,
        termDays: 14,
        rateName: 'Турбо',
        type: 'BASIC_NEEDS',
        currency: 'RUB',
      }),
      { headers }
    );
    check(res, {
      'microloan calculate 200': (r) => r.status === 200,
    });
  });

  group('mortgagesurprise - bank offers', () => {
    const res = http.get(`${BASE_URL}/api/v1/bank-offers`, { headers });
    check(res, {
      'bank offers 200': (r) => r.status === 200,
    });
  });

  group('banksimulator - blacklist check', () => {
    const res = http.post(
      `${BANKSIM_URL}/api/v1/blacklist/check`,
      JSON.stringify({
        documentType: 'PASSPORT',
        documentNumber: '4515123456',
      }),
      { headers: { 'Content-Type': 'application/json' } }
    );
    check(res, {
      'blacklist check 200': (r) => r.status === 200,
    });
  });

  if (data && data.token) {
    group('credit_scoring_service - credit score', () => {
      const res = http.post(
        `${SCORING_URL}/api/v1/credit-score`,
        JSON.stringify({
          age: 30,
          country: 'RU',
          city: 'Moscow',
          gender: 'MALE',
        }),
        {
          headers: {
            'Content-Type': 'application/json',
            Authorization: `Bearer ${data.token}`,
          },
        }
      );
      check(res, {
        'credit score 200': (r) => r.status === 200,
      });
    });
  }

  sleep(0.3);
}
