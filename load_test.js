import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  stages: [
    { duration: '30s', target: 100 }, // Ramp up to 100 users
    { duration: '1m', target: 100 },  // Stay at 100 users (approx 100 req/s)
    { duration: '10s', target: 0 },   // Ramp down
  ],
};

export default function () {
  const payload = JSON.stringify({
    userId: `user-${Math.floor(Math.random() * 10000)}`,
    pickupLat: 12.9716 + (Math.random() * 0.01),
    pickupLon: 77.5946 + (Math.random() * 0.01),
    dropoffLat: 13.1986,
    dropoffLon: 77.7066,
  });

  const params = {
    headers: {
      'Content-Type': 'application/json',
    },
  };

  const res = http.post('http://localhost:8080/api/rides/book', payload, params);

  check(res, {
    'is status 200': (r) => r.status === 200,
    'latency < 300ms': (r) => r.timings.duration < 300,
  });

  sleep(1);
}
