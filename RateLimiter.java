import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimiter {

    public enum Strategy { SLIDING_WINDOW, TOKEN_BUCKET }

    private final int maxRequests;
    private final long windowMillis;
    private final Strategy strategy;
    private final Map<String, Deque<Long>> slidingMap = new ConcurrentHashMap<>();
    private final Map<String, double[]> bucketMap = new ConcurrentHashMap<>();

    public RateLimiter(int maxRequests, long windowMillis, Strategy strategy) {
        this.maxRequests = maxRequests;
        this.windowMillis = windowMillis;
        this.strategy = strategy;
    }

    public synchronized boolean allow(String userId) {
        long now = System.currentTimeMillis();
        if (strategy == Strategy.SLIDING_WINDOW) {
            Deque<Long> q = slidingMap.computeIfAbsent(userId, k -> new ArrayDeque<>());
            while (!q.isEmpty() && now - q.peekFirst() >= windowMillis) q.pollFirst();
            if (q.size() >= maxRequests) return false;
            q.addLast(now);
            return true;
        } else {
            double refillRate = (double) maxRequests / windowMillis;
            double[] bucket = bucketMap.computeIfAbsent(userId, k -> new double[]{maxRequests, now});
            double tokens = Math.min(maxRequests, bucket[0] + (now - bucket[1]) * refillRate);
            bucket[1] = now;
            if (tokens < 1) { bucket[0] = tokens; return false; }
            bucket[0] = tokens - 1;
            return true;
        }
    }

    public static void main(String[] args) {
        RateLimiter limiter = new RateLimiter(3, 10000, Strategy.SLIDING_WINDOW);
        for (int i = 1; i <= 5; i++) {
            System.out.println("Request " + i + ": " + limiter.allow("user1"));
        }
    }
}
