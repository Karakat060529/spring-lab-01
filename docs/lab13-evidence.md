# Lab 13 Evidence — Async, Scheduling, Virtual Threads & WebFlux

## 1. Little's Law Calculation (Variant 9)
- Tomcat max threads: `15`
- Simulated delay: `300 ms` (`0.3 s`)
- Theoretical throughput ceiling: `15 / 0.3 = 50 req/s`
- Load test concurrency: `150` (`oha -n 2000 -c 150 http://localhost:8080/api/slow`)

## 2. Benchmark Results (`oha -n 2000 -c 150`, 300 ms delay)

| Mode | Concurrency | req/s | p50 | p99 | Errors |
| :--- | :--- | :--- | :--- | :--- | :--- |
| Platform threads (`server.tomcat.threads.max=15`) | 150 | 45.92 | 3442.1 ms | 5208.2 ms | 0 |
| Virtual threads (`spring.threads.virtual.enabled=true`) | 150 | 290.16 | 370.6 ms | 1796.4 ms | 0 |

- Sample thread name with virtual threads: `VirtualThread[#92,tomcat-handler-0]/runnable@ForkJoinPool-1-worker-2`

## 3. Reactive Demo (`reactive-demo` on port `8081`)
- `GET http://localhost:8081/reactive/ping` -> `{"status":"pong","thread":"parallel-1"}`
- `GET http://localhost:8081/reactive/stream` -> SSE stream `data:event-1 (parallel-2)` .. `data:event-5 (parallel-6)`