# Rate Limiter in Java

A thread-safe rate limiter that controls how many requests a user can make in a given time window.

## Strategies Used
- **Sliding Window:** Tracks timestamps of recent requests and removes expired ones.
- **Token Bucket:** Refills tokens over time and allows short bursts of requests.

## Concepts Used
- Java Collections (Map, Deque)
- ConcurrentHashMap for thread safety
- Per-user request tracking

## How to Run
Compile and run `RateLimiter.java`. The demo allows 3 requests per 10 seconds, so the 4th and 5th requests are blocked.
