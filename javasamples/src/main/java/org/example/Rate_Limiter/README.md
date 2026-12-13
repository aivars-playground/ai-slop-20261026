Intermediate Java Live Coding Task: Thread-Safe Rate Limiter
Time: 30–40 min | Level: Intermediate (3+ years)

Prompt to give the candidate
"Implement a RateLimiter class that tracks how many requests a given userId has made within a sliding time window. It must be safe for concurrent access from multiple threads." ⁠

Requirements:

public class RateLimiter {
// e.g., max 5 requests per userId in a 60-second window
public RateLimiter(int maxRequests, long windowMillis) {}

    // Returns true if the request is allowed, false if rate-limited.
    // Must be thread-safe.
    public boolean isAllowed(String userId) {}
}

Acceptance criteria (show these as unit tests):

@Test void allows_requests_under_limit()
@Test void blocks_request_over_limit()
@Test void allows_again_after_window_expires()
@Test void tracks_users_independently()
@Test void is_safe_under_concurrent_access()  // 10 threads × 100 calls, assert exactly maxRequests succeed

What it tests
Skill	Why
ConcurrentHashMap vs synchronized	Candidate should pick ConcurrentHashMap and use computeIfAbsent / merge for atomicity
Sliding-window logic	Deciding between a list of timestamps vs. a counter + reset time; handling eviction
Thread safety	The classic bug: if (count < max) { count++; return true; } is not atomic — a strong candidate will spot this and use compute or a lock per-user
Time handling	System.currentTimeMillis() vs System.nanoTime(), avoiding Thread.sleep in tests (suggest a Clock abstraction)

Hints (escalate only if stuck)
"How would you store the timestamps for one user so you can evict old ones?"
"What happens if two threads call isAllowed for the same user at the same time and both see count == max - 1?"
"Can you make the clock injectable so the test for window expiry doesn't need to sleep?"
Scoring rubric
Pass: Correct single-threaded logic + at least one concurrency-safe mechanism (ConcurrentHashMap.compute or synchronized block per user)
Strong: Uses computeIfAbsent with a List<Long> of timestamps, evicts expired entries atomically, injectable clock, clean API
Excellent: Discusses memory leak (users who stop sending requests never get cleaned up), proposes a scheduled cleanup or WeakHashMap-style expiry, and mentions trade-offs of sliding vs. fixed window
Why this task works
It's small enough to finish in 30 min but has a natural concurrency trap (check-then-act race) that separates candidates who know ConcurrentHashMap from those who've only used it in single-threaded code. It also mirrors a real production pattern (API gateway rate limiting), so the candidate can contextualize their design choices.