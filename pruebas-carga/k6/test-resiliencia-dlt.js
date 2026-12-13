import http from 'k6/http';
import { check, sleep } from 'k6';

const TARGET_URL = __ENV.TARGET_URL || 'http://localhost:8082/api/v1/transactions';
const ARCH_NAME = __ENV.ARCH_NAME || 'GRUPO_B_REAC';

export const options = {
    vus: 30,
    duration: '25s',
};

export default function () {
    const payload = JSON.stringify({
        externalReference: `RESILIENCE-${ARCH_NAME}-${__VU}-${__ITER}-${Date.now()}`,
        sourceAccount: '1002003001',
        targetAccount: '9008007002',
        amount: 95000.00,
        currency: 'COP',
    });

    const res = http.post(TARGET_URL, payload, {
        headers: { 'Content-Type': 'application/json' },
    });

    check(res, {
        'responde sin caer (201 o 202)': (r) => r.status === 201 || r.status === 202,
        'fallo controlado 5xx': (r) => r.status >= 500,
    });

    sleep(0.1);
}
