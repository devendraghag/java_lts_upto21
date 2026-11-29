# Operating an executor in a service

## Choose an owner and a workload

Create a platform pool once for a service component. Inject it into request handlers. If each request creates ten workers, one hundred concurrent requests can demand a thousand platform workers and a hundred separate queues. A shared pool gives the service one capacity budget and one place to observe overload. The main method in these labs represents the whole application lifetime.

Classify tasks by what they consume. A calculation needs CPU. A blocking query occupies a connection and spends time waiting. Keep a small latency-critical workload separate from slow batch work when independent capacity guarantees matter. If both pools still share one exhausted database, separate workers alone cannot restore throughput.

## Size with measurements

Start a CPU-bound experiment near the JVM-visible processor count. Leave room for the rest of the process. For mixed workloads, measure time waiting and time computing under representative load.

```text
initial workers ~ available processors * target utilization * (1 + wait / compute)
example: 4 processors * 0.75 * (1 + 30 ms / 10 ms) = 12
```

Twelve is a candidate for a load test. If only eight connections are available to the workload, limit concurrent checkouts accordingly. As utilization approaches saturation, queue latency can increase much faster than throughput. Test bursts, steady traffic, slow dependencies and recovery. Compare percentiles as well as means. Short nanoTime experiments include JIT compilation, GC, scheduling and startup costs. Use warm-up, repeated independent runs and a benchmark harness for performance claims.

## Bound the waiting room

Choose a memory budget and a maximum acceptable queue delay. At 100 completions per second, a steady backlog of 50 jobs corresponds roughly to half a second of waiting under stable conditions. Measure actual queue age since service times vary. Estimate retained bytes per waiting request including captured payloads. A fixed pool created by the convenience factory has no useful application-level queue bound.

Use ThreadPoolExecutor with a bounded queue and an explicit handler where admission must be controlled. Its normal path offers to the queue before expanding beyond core size. A larger maximum cannot help until queue offers fail. Reserve capacity separately for operations with different deadlines.

## Make overload observable

For critical business work, throw on rejection, count it and let the caller report or persist the outcome. CallerRunsPolicy can slow a producer while the pool is open, but an event-loop caller or a thread holding a needed lock can make inline execution dangerous. After shutdown the policy drops the task. Discard policies can leave FutureTask handles incomplete. If work can be dropped by design, record that decision and complete or cancel its handle.

An in-memory executor cannot recover queued work after a crash. A durable outbox or Kafka producer with appropriate acknowledgements and consumer offset handling can support replay. Retried messages can be duplicated. Persist an idempotency key alongside the business update when duplicate charging or delivery would cause harm.

## Carry one deadline

Start a request-wide deadline at admission and spend its remaining time on queueing, checkout, client connection and response reads. Three sequential waits of 500 ms each can exhaust a 500 ms request budget. Configure client timeouts as well as timed Future waits. In an aggregation, recover an optional price lookup with a visibly cached price. Fail the response when the missing field is mandatory.

A timed get releases only the caller. Use cancel(true) for work the caller owns and no longer needs. Make task loops test interruption, close acquired resources in finally and propagate InterruptedException where possible. When catching it without propagation, restore the interrupted flag. CompletableFuture cancellation or orTimeout does not by itself interrupt its supplier. Manage the underlying operation separately when stopping work matters.

## Record failures at their boundary

With execute, an unchecked exception can end the worker. A ThreadFactory can install an uncaught-exception handler for diagnosis. With submit, inspect the returned Future and its ExecutionException cause. A null Throwable in afterExecute does not prove a FutureTask succeeded. If using a hook to inspect a Future, ensure it is done before retrieving the outcome. For periodic jobs, decide which failures should end the series. Handle recoverable failures inside the task and expose a health signal.

## Protect mutable state and downstream resources

Keep task inputs immutable or confined to one task. Use atomic counters for single-variable updates, ConcurrentHashMap.merge for per-key counters and a common lock for multi-field invariants. Avoid a worker waiting on child work queued in its own exhausted pool. Compose dependent stages or coordinate them from outside the pool. Establish a consistent lock acquisition order.

Limit simultaneous database and partner calls with a connection pool or a semaphore. Acquire before using the resource and release only a successfully acquired permit in finally. Limit acquisition time under request deadlines. A concurrency cap controls simultaneous calls. A rate limiter controls starts over time. Retry only transient, idempotent operations, with a deadline, capped attempts, backoff and jitter.

## Measure the path through the service

| Signal | Interpretation and next check |
|---|---|
| Rising queue age and full workers | Inspect worker stacks. Separate CPU contention from downstream waits |
| Large queue and low completed-task rate | Check nested Future.get calls, locks and connection checkout delays |
| Rising rejections | Compare arrival rate to capacity. Check shutdown state and queue limits |
| Rising threads with little backlog | Check cached pools, direct handoff and per-request executor creation |
| Low CPU and high response latency | Compare queue delay, connection wait and remote response time |
| Heap growth during overload | Inspect payloads captured by queued tasks and stale ThreadLocal values |
| Missing audits or notifications | Inspect rejection, failed Futures, crash recovery and delivery guarantees |

Name worker threads by workload. Export pool size, active count, queue capacity and occupancy, completed work, rejection rate, timeouts and latency distributions. Sample gauges together and interpret trends. A single approximate active-count snapshot cannot establish deadlock.

## Shut down in dependency order

1. Stop new request admission and stop recurring producers.
2. Call shutdown on application-owned executors. Keep their dependencies alive during the drain.
3. Await termination for the service's remaining grace period.
4. On expiry, use shutdownNow, reconcile returned jobs and cancel never-started Future handles as appropriate.
5. Wait again within the remaining process budget. Report uncooperative tasks with their thread stacks. Release database and client resources once work has stopped.

ExecutorService.close is convenient when every task has a bounded lifetime. close can wait indefinitely for an uncooperative task. Use an explicit shutdown budget and diagnostics when operating a long-running service. The common ForkJoinPool belongs to the JVM.

## Virtual-thread services

Use one virtual thread per task for compatible blocking workloads. Pool scarce resources such as connections. Each parked request still retains state and contributes to total memory. Apply an admission limit if queued or parked requests could grow without bound. Do CPU sizing at the carrier and processor level.

On JDK 21 inspect long blocking operations performed inside synchronized regions when investigating pinning. On JDK 24 and later monitor handling changed substantially. Verify the deployed JDK before interpreting a pinning report. Ordinary thread names identify application threads and cannot establish carrier mounting or migration. [JEP 491](https://openjdk.org/jeps/491)

## Spring Boot integration

Register a named ThreadPoolTaskExecutor bean per workload that needs independent capacity. Set corePoolSize, maxPoolSize, queueCapacity, threadNamePrefix and a rejection handler deliberately. Select the intended executor with a qualifier or a named @Async executor. The container owns the bean lifecycle. Match wait-for-completion and await-termination settings to the service shutdown budget, and coordinate them with dependent beans. Treat task rejection as a submission failure at the application boundary.

Use a TaskDecorator for request context where appropriate. Capture a small snapshot at submission, install it on the execution thread and restore the previous values in finally. This also matters when rejection policies execute work on a caller thread. Observe exceptions through the task's completion mechanism. A decorated callback can be a Future wrapper. [Spring ThreadPoolTaskExecutor API](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/scheduling/concurrent/ThreadPoolTaskExecutor.html)
