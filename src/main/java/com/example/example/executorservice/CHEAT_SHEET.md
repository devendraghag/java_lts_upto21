# ExecutorService quick reference

## Choose a factory

| Executors factory | Thread creation and reuse | Waiting mechanism and idle behavior | Good fit | Avoid when |
|---|---|---|---|---|
| newFixedThreadPool(n) | Default platform factory, lazy up to n workers, reused | Effectively unbounded FIFO. Idle workers wait until shutdown | Fixed parallelism for bounded input | Continuous producers can outrun consumers |
| newSingleThreadExecutor() | One lazy platform worker, replaceable after failure | FIFO and serial execution. Idle worker stays | Ordered local writes | One slow job would stall urgent work |
| newCachedThreadPool() | Create platform workers on demand when handoff fails, reuse idle workers | SynchronousQueue stores no backlog. Idle workers normally expire after 60 s | Small controlled bursts of short tasks | Large or untrusted blocking workloads |
| newScheduledThreadPool(n) | Factory creates reusable core workers on demand | Unbounded delay-ordered queue. Core workers normally remain | Multiple periodic maintenance jobs | Long work monopolizes scheduler threads |
| newSingleThreadScheduledExecutor() | One reusable worker | Same delayed scheduling mechanism. Jobs run serially | Ordered lightweight timer jobs | Independent timers need isolation |
| newWorkStealingPool(p) | Fork/join worker factory, managed target parallelism p | Worker deques and external submissions. Idle workers seek work or park. Worker count may vary | Splittable CPU computations | Unmanaged blocking or strict ordering |
| newThreadPerTaskExecutor(factory) | Factory supplies a fresh thread for each task. Thread exits after task | No executor worker backlog or reuse. Concurrency can grow with submissions | Explicit platform or virtual thread policies | Thread creation must enforce a downstream quota |
| newVirtualThreadPerTaskExecutor() | New virtual thread per task on JVM-managed carriers | No reusable task threads. Runnable virtual threads await scheduler capacity, blocked threads can park | High-concurrency blocking I/O | Higher CPU throughput is the only objective |

Fixed and scheduled factories normally buffer while busy. Cached and per-task factories can grow very large. Their defaults do not bound requests to the capacity of a database. Fixed, cached, single and scheduled pools normally throw on submission after shutdown. The thread-per-task executors also reject after shutdown. ForkJoinPool can reject on shutdown or internal scheduling-resource exhaustion. Submission to an open executor can also fail because resources are exhausted. Operational limits should be set before that point.

## Contracts

| Choice | Responsibility | Typical call |
|---|---|---|
| Executor | Dispatch a Runnable according to the implementation's policy | execute(command) |
| ExecutorService | Own task submission, bulk execution, completion handles and shutdown | submit(callable) |
| Executors | Construct configured services and adapters | newFixedThreadPool(4) |
| Runnable | Side effect, void run(), no declared checked failure | execute(writeReceipt) |
| Callable<T> | Return T from call(), may throw checked exceptions | submit(readPrice) |
| execute | Dispatch Runnable, return void. With ThreadPoolExecutor an escaping runtime error reaches the worker's uncaught handler | execute(send) |
| submit | Wrap work and return a Future. get exposes failure through ExecutionException | submit(send, receiptId) |

## Completion and bulk operations

| Operation | Result and waiting | Failure or limitation |
|---|---|---|
| Future.get | Wait for result and publish task writes | Checked interruption or wrapped task error, unchecked cancellation |
| Future.get(timeout, unit) | Wait up to the caller budget | TimeoutException leaves computation alive |
| Future.isDone / isCancelled | Immediate state checks | Done includes failure and cancellation |
| Future.cancel(false / true) | Attempt cancellation, optionally interrupt an executing runner | Cooperation determines when side effects actually stop |
| CompletableFuture | Compose continuations, recover and time out | join throws unchecked CompletionException for failure. Cancellation does not interrupt a supplier |
| invokeAll | Wait for all, return Futures in input order | Timed variant cancels unfinished tasks. Inspect each get |
| invokeAny | Return one successful value | Other tasks are cancelled if unfinished. All failures lead to ExecutionException |
| CompletionService.take | Remove next completed Future | Completion can include failure. Call get to inspect it |

## Lifecycle

| Method | Responsibility |
|---|---|
| shutdown | Close admission and drain previously accepted tasks |
| shutdownNow | Attempt interruption and return queued work that never started |
| awaitTermination | Wait for termination up to a deadline and return a boolean |
| isShutdown / isTerminated | Distinguish closed admission from final termination |
| close | Initiate orderly shutdown and wait for executor termination |
| prestartAllCoreThreads | Start currently missing core workers before demand |
| allowCoreThreadTimeOut | Extend positive idle expiry to core workers |

## Queue selection

| Type | Admission and retrieval | Watch for |
|---|---|---|
| ArrayBlockingQueue | Fixed array, bounded FIFO | Size queue from latency and memory budgets |
| LinkedBlockingQueue | Linked FIFO, optionally bounded | Default capacity is Integer.MAX_VALUE |
| SynchronousQueue | Direct producer/consumer rendezvous | An immediate offer fails without a waiting taker |
| PriorityBlockingQueue | Unbounded, least comparator value removed first | Compare wrappers from submit. Equal priority does not enforce FIFO |
| DelayQueue | Unbounded, take waits for head expiry | ScheduledThreadPoolExecutor uses an internal delayed queue |

offer attempts admission, put can wait for capacity, take can wait for data and poll can return null. Timed offer and poll bound waiting. ThreadPoolExecutor.execute uses nonblocking queue offers in its admission algorithm.

## Saturation

| Policy | Open but full | After shutdown | Future hazard |
|---|---|---|---|
| AbortPolicy | Throw RejectedExecutionException | Throw | Caller sees submission failure |
| CallerRunsPolicy | Run on submitting thread | Drop | Dropped wrapper can stay pending |
| DiscardPolicy | Drop incoming task | Drop | Incoming Future can stay pending |
| DiscardOldestPolicy | Drop queue head, retry admission | Drop incoming task | Evicted Future can stay pending |
| Custom handler | Record, reject, cancel or otherwise act by contract | Define explicit behavior | Every promised completion needs an outcome |

## Platform and virtual execution

| Property | Platform thread | Virtual thread |
|---|---|---|
| Scheduling | OS schedules its underlying thread | JVM mounts it on a carrier |
| Lifetime in common pools | Worker reused across tasks | Normally create one per task |
| Supported blocking wait | Occupies a platform thread | Can park and release the carrier |
| CPU and external limits | Finite cores and connections | Same finite cores and connections |
| Diagnostics | Thread dumps and OS metrics | Virtual-thread-aware dumps and JFR events |

## Pool metrics

| Question | Methods |
|---|---|
| What limits are configured? | getCorePoolSize, getMaximumPoolSize |
| How many workers exist or are busy? | getPoolSize, getActiveCount |
| How much work has arrived or finished? | getTaskCount, getCompletedTaskCount |
| How large has the pool been? | getLargestPoolSize |
| How much work is waiting, and how much fits? | getQueue().size(), getQueue().remainingCapacity() |

Sample related gauges over time. Counters are approximate and separate reads do not form a transactional snapshot.
