import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';

const TARGET_URL = __ENV.TARGET_URL || 'http://localhost:8081/api/v1/transactions';
const ARCH_NAME = __ENV.ARCH_NAME || 'GRUPO_A_SINC';

const latencyTrend = new Trend('transaction_duration_ms', true);
const errorRate = new Rate('transaction_error_rate');

export const options = {
    stages: [
        { duration: '15s', target: 20 },   // Calentamiento JIT
        { duration: '30s', target: 100 },  // Carga media concurrente
        { duration: '45s', target: 200 },  // Estres de alta concurrencia
        { duration: '15s', target: 0 },    // Enfriamiento
    ],
    thresholds: {
        http_req_duration: ['p(95)<2000'],
    },
};

export default function () {
    const uniqueRef = `${ARCH_NAME}-VU${__VU}-IT${__ITER}-${Date.now()}`;

    const payload = JSON.stringify({
        externalReference: uniqueRef,
        sourceAccount: '1002003001',
        targetAccount: '9008007002',
        amount: 150000.00,
        currency: 'COP',
    });

    const params = {
        headers: {
            'Content-Type': 'application/json',
        },
    };

    const res = http.post(TARGET_URL, payload, params);

    latencyTrend.add(res.timings.duration);
    const ok = check(res, {
        'status is 201 or 202': (r) => r.status === 201 || r.status === 202,
    });
    errorRate.add(!ok);

    sleep(0.05);
}

export function handleSummary(data) {
    const summaryPath = `/scripts/resultados/${ARCH_NAME.toLowerCase()}-summary.json`;
    const dur = data.metrics.http_req_duration.values;
    const reqs = data.metrics.http_reqs.values;
    const fails = data.metrics.http_req_failed.values;

    const summary = `
====================================================
RESUMEN BENCHMARK: ${ARCH_NAME}
====================================================
Total Peticiones : ${reqs.count}
Throughput (RPS) : ${reqs.rate.toFixed(2)} req/s
Latencia Avg     : ${dur.avg.toFixed(2)} ms
Latencia p50     : ${dur.med.toFixed(2)} ms
Latencia p90     : ${dur['p(90)'].toFixed(2)} ms
Latencia p95     : ${dur['p(95)'].toFixed(2)} ms
Latencia Max     : ${dur.max.toFixed(2)} ms
Tasa Error HTTP  : ${(fails.rate * 100).toFixed(2)} %
====================================================
`;

    return {
        [summaryPath]: JSON.stringify(data, null, 2),
        stdout: summary,
    };
}
