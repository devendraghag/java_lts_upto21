# ExecutorService interview questions and answers

120 questions, six per module. Predict the result, run the linked program and explain which parts the Java API guarantees.

## 1. Multithreading fundamentals

### 1. What changes when you replace start with run?

start schedules run on a new thread. Calling run directly is an ordinary method call on the current thread. join waits for a started thread to terminate. 

**Try it.** Define the thread's run method. Start the worker. Join it before leaving main. [P01_TraditionalThreadExample](module01_basics/P01_TraditionalThreadExample.java)

### 2. Can you predict which of two started threads prints first?

Two started threads can make independent progress. Joining both waits for their completion without choosing which prints first. 

**Try it.** Create alpha and beta. Start both before waiting. Join both to finish the run. [P02_MultipleThreadsExample](module01_basics/P02_MultipleThreadsExample.java)

### 3. Can a Runnable exist before any thread is created?

Runnable describes work with no return value. Thread supplies the execution context. 

**Try it.** Define a receipt action. Give it to a named Thread. Start and join the thread. [P03_RunnableInterfaceExample](module01_basics/P03_RunnableInterfaceExample.java)

### 4. What costs appear in a loop that starts and joins platform threads?

Each start allocates a platform thread and schedules it. The measured interval includes joins and JVM warm-up. 

**Try it.** Read the monotonic clock. Start and join thirty empty platform threads. Print the total elapsed interval. [P05_ThreadCreationOverhead](module01_basics/P05_ThreadCreationOverhead.java)

### 5. How can three tasks run on one thread?

One worker takes each waiting task in turn. Reuse avoids three separate thread starts. 

**Try it.** Submit three numbered tasks. Let one worker take them in turn. Compare the printed thread names. [P09_ThreadReuseExample](module01_basics/P09_ThreadReuseExample.java)

### 6. Can the same task run on main and on a pool worker?

A task is an instruction. The same Runnable can run on main and later on a pool worker. 

**Try it.** Call the task on main. Submit the same object to a worker. Wait for the second invocation. [P10_TaskVsThreadExample](module01_basics/P10_TaskVsThreadExample.java)

## 2. ExecutorService hierarchy and architecture

### 7. Must an Executor run asynchronously?

Executor promises only execute. A valid implementation can execute synchronously on the caller. 

**Try it.** Implement execute by calling run. Dispatch a logging task. Inspect the caller name. [P01_ExecutorInterfaceExample](module02_architecture/P01_ExecutorInterfaceExample.java)

### 8. Where does Executors fit in the inheritance diagram?

Executors is a separate utility class. Its static factories construct configured implementations or wrappers. 

**Try it.** Ask Executors for a fixed pool. Print the runtime type from a task. Close the pool. [P03_ExecutorsUtilityClassExample](module02_architecture/P03_ExecutorsUtilityClassExample.java)

### 9. Which class normally implements submit for a ThreadPoolExecutor?

AbstractExecutorService implements submit by building a RunnableFuture and delegating to execute. 

**Try it.** Refer to the pool through its abstract base. Use inherited submit. Retrieve the stored string. [P04_AbstractExecutorServiceExample](module02_architecture/P04_AbstractExecutorServiceExample.java)

### 10. Who starts the Thread returned by a factory?

ThreadPoolExecutor starts the Thread. Its ThreadFactory constructs an unstarted Thread around a worker Runnable. Starting it in the factory would violate that contract. 

**Try it.** Supply a naming factory. Submit one task. Inspect the actual worker name. [P07_CustomThreadFactoryExample](module02_architecture/P07_CustomThreadFactoryExample.java)

### 11. Does a core size of two create two threads at construction?

Configured core size is a target. The constructor creates no workers by default. 

**Try it.** Read the pool size before submission. Run the first task. Sample the pool again. [P08_LazyThreadCreationExample](module02_architecture/P08_LazyThreadCreationExample.java)

### 12. Where is a second task stored while the sole worker is busy?

The first submission owns the sole worker. The second stays in the BlockingQueue until release. 

**Try it.** Occupy the only worker. Queue a second job and inspect the backlog. Release the first task. [P11_InternalTaskQueueExample](module02_architecture/P11_InternalTaskQueueExample.java)

## 3. Types of thread pools

### 13. What risk remains after you limit a fixed pool to one worker?

The OpenJDK fixed factory uses an effectively unbounded FIFO queue. Pending work can accumulate. 

**Try it.** Occupy the fixed worker. Offer another job. Inspect the queue before releasing the worker. [P03_FixedThreadPoolQueueBehaviour](module03_threadpools/P03_FixedThreadPoolQueueBehaviour.java)

### 14. When is submission order also execution order?

Sequential submissions execute in order on the single worker. 

**Try it.** Submit open, write and close in order. Use one worker throughout. Read the ordered log. [P05_SingleThreadExecutorTaskOrdering](module03_threadpools/P05_SingleThreadExecutorTaskOrdering.java)

### 15. Why can a cached pool grow rapidly during a service outage?

Cached pools hand off work through a SynchronousQueue. If no worker accepts the handoff the pool can create another thread. 

**Try it.** Submit four blocking jobs. Let the pool hand off or create workers. Read the names after each simulated wait. [P06_CachedThreadPoolBasic](module03_threadpools/P06_CachedThreadPoolBasic.java)

### 16. What eventually happens to an unused cached worker?

Cached workers expire after 60 idle seconds by default. Shorten the setting and sample until retirement. 

**Try it.** Read the factory default timeout. Shorten it and run a job. Sample idle retirement up to the deadline. [P08_CachedThreadPoolIdleTimeout](module03_threadpools/P08_CachedThreadPoolIdleTimeout.java)

### 17. From which instant is a fixed delay measured?

Fixed delay measures the interval from completion to eligibility of the next invocation. 

**Try it.** Start a fixed-delay series. Observe three ticks. Cancel after the latch opens. [P12_ScheduleWithFixedDelay](module03_threadpools/P12_ScheduleWithFixedDelay.java)

### 18. Does thread-per-task imply that the threads are virtual?

No. The general per-task executor asks its supplied ThreadFactory to create each thread. Passing Thread.ofPlatform().factory() gives each task a new platform thread. Passing a virtual factory gives it a virtual thread. 

**Try it.** Supply a platform thread factory. Submit three jobs. Inspect the distinct names. [P15_ThreadPerTaskExecutorExample](module03_threadpools/P15_ThreadPerTaskExecutorExample.java)

## 4. execute() and submit()

### 19. Why is there no result to inspect after execute?

execute returns void because its contract only dispatches a Runnable. 

**Try it.** Dispatch a side effect. Observe the worker log. Drain the executor. [P01_ExecuteRunnableExample](module04_tasksubmission/P01_ExecuteRunnableExample.java)

### 20. What does get return for a successfully submitted plain Runnable?

A submitted Runnable has a completion handle. Its successful result defaults to null. 

**Try it.** Submit a void action. Wait on its completion handle. Print the default result. [P02_SubmitRunnableExample](module04_tasksubmission/P02_SubmitRunnableExample.java)

### 21. When does submit(action, receipt) return the receipt through get?

The supplied constant becomes the result only if the Runnable completes normally. 

**Try it.** Provide a Runnable and success value. Wait until the side effect finishes. Read the supplied receipt. [P04_SubmitRunnableWithResult](module04_tasksubmission/P04_SubmitRunnableWithResult.java)

### 22. Can a failed execute task kill a worker?

An unchecked exception escaping execute can kill its worker. The pool replaces the worker if work remains. 

**Try it.** Install a worker error handler. Dispatch a throwing action. Observe the next job on a replacement. [P06_ExecuteExceptionHandling](module04_tasksubmission/P06_ExecuteExceptionHandling.java)

### 23. Why might no stack trace appear when a submitted task fails?

FutureTask catches the exception. get reports its cause inside ExecutionException. 

**Try it.** Throw during a submitted job. Call get. Read the original failure from the wrapper. [P07_SubmitExceptionHandling](module04_tasksubmission/P07_SubmitExceptionHandling.java)

### 24. Why can a FutureTask be passed to execute?

FutureTask is both Runnable and Future. run invokes the callable and records success or failure. 

**Try it.** Wrap the calculation yourself. Send the wrapper to execute. Read its result. [P09_FutureTaskInternalExample](module04_tasksubmission/P09_FutureTaskInternalExample.java)

## 5. Runnable and Callable

### 25. Which task interface is suitable for a side effect?

Runnable.run performs a side effect and returns void. 

**Try it.** Implement run explicitly. Dispatch the Runnable. Observe its side effect. [P01_RunnableBasicExample](module05_runnable_callable/P01_RunnableBasicExample.java)

### 26. How does Java know that a lambda implements Runnable?

Target typing turns this no-argument lambda into a Runnable. 

**Try it.** Assign a lambda to Runnable. Pass it to execute. Read the worker log. [P02_RunnableLambdaExample](module05_runnable_callable/P02_RunnableLambdaExample.java)

### 27. How can a Runnable deal with a checked read failure?

run cannot declare a checked IOException. Handle it locally or translate it and observe failure. 

**Try it.** Simulate a checked read failure. Handle it within run. Print the diagnostic. [P04_RunnableCheckedExceptionHandling](module05_runnable_callable/P04_RunnableCheckedExceptionHandling.java)

### 28. How can a worker return two related result fields?

A record transports related result fields together. 

**Try it.** Construct a receipt record in call. Return it through a Future. Inspect its fields in the output. [P08_CallableReturningCustomObject](module05_runnable_callable/P08_CallableReturningCustomObject.java)

### 29. Where can a caller find an IOException thrown by a Callable?

Callable.call permits checked exceptions. Future.get exposes them as the cause. 

**Try it.** Throw a checked IOException in call. Wait through get. Inspect the wrapped cause. [P09_CallableCheckedException](module05_runnable_callable/P09_CallableCheckedException.java)

### 30. Why does execute reject a bare Callable at compile time?

execute accepts Runnable only. submit adapts a Callable into a runnable FutureTask. 

**Try it.** Dispatch a side effect. Submit a calculation. Compare their outcomes. [P11_RunnableVsCallable](module05_runnable_callable/P11_RunnableVsCallable.java)

## 6. Future and FutureTask

### 31. Does calling get twice repeat the computation?

Repeated get calls return the stored result. The computation runs once. 

**Try it.** Submit one value. Read with a timeout. Read the cached result again. [P02_FutureGetExample](module06_future/P02_FutureGetExample.java)

### 32. How can a caller check progress without blocking?

isDone reads completion state immediately, allowing the caller to continue other work. 

**Try it.** Hold the result behind a latch. Check readiness and continue on main. Release the task and read the result. [P04_FutureNonBlockingCheck](module06_future/P04_FutureNonBlockingCheck.java)

### 33. Does isDone imply success?

isDone becomes true after success, failure or cancellation. 

**Try it.** Check state while gated. Release the producer and get its result. Check terminal state. [P05_FutureIsDoneExample](module06_future/P05_FutureIsDoneExample.java)

### 34. What happens to a computation after a timed get expires?

Timed get limits waiting by the caller. Releasing the task afterwards demonstrates that the underlying computation continued. 

**Try it.** Hold a task beyond the caller deadline. Catch the timeout. Release the task and read its later success. [P06_FutureTimeoutExample](module06_future/P06_FutureTimeoutExample.java)

### 35. What does cancel(false) do to a queued FutureTask?

cancel(false) prevents a queued FutureTask from running its body. It requests no interruption. 

**Try it.** Fill the only worker. Cancel the queued Future without interruption. Release the worker. [P07_FutureCancelExample](module06_future/P07_FutureCancelExample.java)

### 36. Does interrupting a waiter cancel the producer?

Interrupting a thread in get ends that wait. The producer retains its separate cancellation state. 

**Try it.** Start a separate thread waiting on get. Interrupt and join the waiter. Release the unaffected producer. [P11_FutureInterruptedException](module06_future/P11_FutureInterruptedException.java)

## 7. Bulk task execution

### 37. In what order does invokeAll return its handles?

The returned list follows input order even when the faster replica finishes second in the list. 

**Try it.** Submit the two calls together. Iterate the returned list. Read results in input order. [P02_InvokeAllMultipleResults](module07_bulktasks/P02_InvokeAllMultipleResults.java)

### 38. What happens to unfinished work when timed invokeAll returns?

Timed invokeAll cancels unfinished tasks before returning their Futures. 

**Try it.** Hold a call behind a latch. Invoke the group with a short budget. Inspect cancellation before cleanup. [P03_InvokeAllWithTimeout](module07_bulktasks/P03_InvokeAllWithTimeout.java)

### 39. How can you collect good results from a partially failed batch?

A failed task does not invalidate sibling results. Observe each Future individually. 

**Try it.** Submit one healthy and one failed call. Read each Future separately. Keep the healthy result. [P04_InvokeAllExceptionHandling](module07_bulktasks/P04_InvokeAllExceptionHandling.java)

### 40. Which bulk method fits equivalent read replicas?

invokeAny fits interchangeable read-only replicas. It returns the first success it observes and tries to cancel unfinished candidates. A fast failure alone cannot win. Avoid duplicate side effects by racing only operations safe to repeat. 

**Try it.** Race equivalent lookups. Accept one successful reply. Let invokeAny cancel unfinished work. [P05_InvokeAnyBasicExample](module07_bulktasks/P05_InvokeAnyBasicExample.java)

### 41. What if every invokeAny candidate fails?

If every task fails invokeAny reports ExecutionException instead of a result. 

**Try it.** Fail every candidate. Wait for a successful result. Inspect the failure when none succeeds. [P07_InvokeAnyFailedTasksExample](module07_bulktasks/P07_InvokeAnyFailedTasksExample.java)

### 42. How can you prove completion order differs from submission order?

Holding the first submission behind a gate makes the second result available first. 

**Try it.** Block the first submission. Take the second result first. Release and collect the first submission. [P11_CompletionOrderVsSubmissionOrder](module07_bulktasks/P11_CompletionOrderVsSubmissionOrder.java)

## 8. Executor lifecycle and shutdown

### 43. Why can a finished application keep its JVM alive?

An idle core platform worker keeps waiting for work. The timed observation ends and the enclosing resource closes the executor. 

**Try it.** Finish a task without closing admission. Observe a short termination wait. Close the still-open executor on scope exit. [P01_ExecutorWithoutShutdown](module08_lifecycle/P01_ExecutorWithoutShutdown.java)

### 44. Does shutdown wait for accepted work?

shutdown closes admission and lets accepted work drain. 

**Try it.** Submit work before shutdown. Close admission. Observe state while accepted work drains. [P02_ShutdownExample](module08_lifecycle/P02_ShutdownExample.java)

### 45. What does the list returned by shutdownNow contain?

shutdownNow interrupts workers and drains queued Runnables. Returned tasks have not started. 

**Try it.** Confirm the worker has entered. Queue another task and request immediate shutdown. Count the never-started jobs. [P03_ShutdownNowExample](module08_lifecycle/P03_ShutdownNowExample.java)

### 46. What does a false awaitTermination result mean?

False means the executor had not terminated when the wait budget expired. Inspect running jobs and shutdown state before deciding whether to escalate. Calling awaitTermination alone does not initiate shutdown. 

**Try it.** Dispatch work. Request shutdown. Wait up to the supplied deadline. [P04_AwaitTerminationExample](module08_lifecycle/P04_AwaitTerminationExample.java)

### 47. Can isShutdown be true while isTerminated is false?

A pool with a gated worker cannot terminate until that worker exits. 

**Try it.** Hold a task while shutting down. Check termination. Release the gate and check after awaiting. [P06_IsTerminatedExample](module08_lifecycle/P06_IsTerminatedExample.java)

### 48. What happens when execution leaves an executor resource block?

Java 21 ExecutorService is AutoCloseable. close initiates orderly shutdown and waits for termination. 

**Try it.** Submit inside a resource scope. Let close wait for the task. Log after leaving the scope. [P11_TryWithResourcesExecutor](module08_lifecycle/P11_TryWithResourcesExecutor.java)

## 9. ThreadPoolExecutor configuration

### 49. How does configured core size differ from current worker count?

Core size is a configured threshold. Prestarting turns the threshold into actual waiting workers. 

**Try it.** Read the core target and actual size. Prestart the core workers. Compare the two snapshots. [P02_CorePoolSizeExample](module09_threadpoolexecutor/P02_CorePoolSizeExample.java)

### 50. At what point do tasks start workers above core size?

After two core assignments and three queued tasks the next two submissions start extra workers. Maximum size four blocks a fifth worker. 

**Try it.** Hold workers during eight submissions. Observe growth after the queue fills. Identify the first rejection. [P03_MaximumPoolSizeExample](module09_threadpoolexecutor/P03_MaximumPoolSizeExample.java)

### 51. Can core workers retire while the pool is still open?

Core workers may retire on idle timeout when explicitly enabled with a positive keep-alive time. 

**Try it.** Enable core timeout with positive keep-alive. Prestart workers. Poll for their idle retirement. [P05_AllowCoreThreadTimeout](module09_threadpoolexecutor/P05_AllowCoreThreadTimeout.java)

### 52. Why can increasing maximumPoolSize fail to increase throughput?

An effectively unbounded FIFO absorbs all waiting tasks in this workload. The executor never needs more than its core size. 

**Try it.** Repeat the burst with a linked FIFO. Observe waiting tasks grow. Check whether extra workers start. [P07_UnboundedQueueExample](module09_threadpoolexecutor/P07_UnboundedQueueExample.java)

### 53. In which order should you raise maximum and core?

Raise maximum before raising core beyond the old maximum. Reverse the order when shrinking below core. 

**Try it.** Raise the maximum first. Increase the core target. Prestart and count the workers. [P10_DynamicPoolSizeModification](module09_threadpoolexecutor/P10_DynamicPoolSizeModification.java)

### 54. Why can afterExecute see a null error after a failed submission?

afterExecute receives uncaught failures from execute. FutureTask captures failures internally so the hook can receive null. 

**Try it.** Override afterExecute. Run a successful task. Inspect the hook's Throwable. [P13_AfterExecuteHook](module09_threadpoolexecutor/P13_AfterExecuteHook.java)

## 10. Blocking queues and task management

### 55. Which queue operation waits for data?

put and take can wait for space or data. poll returns immediately when empty. 

**Try it.** Put a value into a queue. Take that value. Poll the now-empty queue. [P01_BlockingQueueBasic](module10_blockingqueue/P01_BlockingQueueBasic.java)

### 56. Can a LinkedBlockingQueue have a fixed capacity?

Linked nodes grow with occupancy. Supplying a capacity bounds the retained backlog. 

**Try it.** Offer three entries to two slots. Observe the failed third offer. Remove the oldest entry. [P03_LinkedBlockingQueueExample](module10_blockingqueue/P03_LinkedBlockingQueueExample.java)

### 57. How many waiting elements does SynchronousQueue hold?

A SynchronousQueue has zero buffer capacity. put pairs with a consumer take. 

**Try it.** Submit a consumer that takes. Put a value into the zero-slot handoff. Read the consumer result. [P04_SynchronousQueueExample](module10_blockingqueue/P04_SynchronousQueueExample.java)

### 58. Does priority ordering guarantee FIFO for ties?

Natural ordering selects the smallest waiting number. Equal priority does not guarantee FIFO. 

**Try it.** Add priorities in mixed order. Remove the least value each time. Compare with insertion order. [P05_PriorityBlockingQueueExample](module10_blockingqueue/P05_PriorityBlockingQueueExample.java)

### 59. Why can a nonempty DelayQueue make take wait?

DelayQueue makes its head removable only after its delay expires. ScheduledThreadPoolExecutor uses its own delayed work queue. 

**Try it.** Create a monotonic expiry time. Insert a delayed reminder. Take it after eligibility. [P06_DelayQueueExample](module10_blockingqueue/P06_DelayQueueExample.java)

### 60. Why can ordinary submit break a naive priority executor?

submit hides each Callable in a RunnableFuture. newTaskFor preserves the rank of a priority job. The comparator also handles ordinary tasks safely. The queue ranks marked FutureTasks by job priority. Unmarked Runnable and Callable wrappers receive the lowest priority.

**Try it.** Gate the worker. Submit jobs with mixed priorities. Release it and observe queued execution. [P11_ThreadPoolWithPriorityTasks](module10_blockingqueue/P11_ThreadPoolWithPriorityTasks.java)

## 11. Rejection and backpressure

### 61. How does a caller know AbortPolicy rejected a payment?

AbortPolicy throws synchronously so the caller can fail the operation or retry under a budget. 

**Try it.** Saturate the worker and queue. Submit another job. Catch AbortPolicy's rejection. [P01_AbortPolicyExample](module11_rejectionpolicy/P01_AbortPolicyExample.java)

### 62. Why does CallerRunsPolicy slow a producer?

CallerRunsPolicy executes excess work on the submitting thread while the executor is open. 

**Try it.** Fill all executor capacity. Submit another job. Inspect which thread runs it. [P02_CallerRunsPolicyExample](module11_rejectionpolicy/P02_CallerRunsPolicyExample.java)

### 63. Which task disappears under DiscardPolicy?

DiscardPolicy silently drops the incoming task. Its log line never appears. 

**Try it.** Occupy worker and queue. Submit one more task. Compare accepted-looking return with missing output. [P03_DiscardPolicyExample](module11_rejectionpolicy/P03_DiscardPolicyExample.java)

### 64. Which waiting task does DiscardOldestPolicy remove?

DiscardOldestPolicy evicts the queue head and retries the new task. The old queued job disappears. 

**Try it.** Occupy worker and queue. Submit a replacement. Check which queued job survives. [P04_DiscardOldestPolicyExample](module11_rejectionpolicy/P04_DiscardOldestPolicyExample.java)

### 65. Does CallerRunsPolicy still execute after shutdown?

CallerRunsPolicy silently drops after shutdown. Cancel the known dropped handle so nobody waits indefinitely. 

**Try it.** Shut down the pool. Submit under CallerRunsPolicy. Inspect and cancel the dropped handle. [P08_RejectionPolicyAfterShutdown](module11_rejectionpolicy/P08_RejectionPolicyAfterShutdown.java)

### 66. How can submit return a Future that never completes?

A handler that returns normally can lose a FutureTask without completing it. A bounded get exposes the symptom. 

**Try it.** Occupy worker and queue. Submit a silently dropped job. Time out waiting and cancel its handle. [P09_SilentDiscardWithFutureProblem](module11_rejectionpolicy/P09_SilentDiscardWithFutureProblem.java)

## 12. Scheduled execution

### 67. Is the requested delay a guaranteed start time?

The delay specifies earliest eligibility. A worker may be busy or the JVM may be paused when the deadline arrives. Schedule client work with a tolerance for lateness. 

**Try it.** Schedule a delayed Callable. Wait on its handle. Read the reminder. [P02_OneTimeDelayedTask](module12_scheduling/P02_OneTimeDelayedTask.java)

### 68. What is the time reference for fixed rate?

Fixed rate preserves the sequence of target start times. 

**Try it.** Schedule against a fixed starting cadence. Record tick times. Stop after the latch opens. [P04_FixedRateScheduling](module12_scheduling/P04_FixedRateScheduling.java)

### 69. How does fixed delay avoid catch-up bursts?

Fixed delay adds a pause after each completion. 

**Try it.** Schedule relative to the previous finish. Observe tick times. Cancel the series. [P05_FixedDelayScheduling](module12_scheduling/P05_FixedDelayScheduling.java)

### 70. Will an overlong periodic job overlap itself?

One periodic task never overlaps itself. Overrunning its period makes later invocations eligible immediately. 

**Try it.** Simulate work longer than the period. Record each completion. Observe that one series stays serial. [P06_LongRunningScheduledTask](module12_scheduling/P06_LongRunningScheduledTask.java)

### 71. Why did a periodic health check stop after one failure?

An exception escaping one periodic invocation completes the series exceptionally and suppresses future runs. 

**Try it.** Throw from a periodic action. Inspect the series handle. Read the failure that ended repetition. [P08_ScheduledTaskExceptionHandling](module12_scheduling/P08_ScheduledTaskExceptionHandling.java)

### 72. Can distinct scheduled jobs run concurrently?

Distinct periodic or one-time jobs can overlap when multiple scheduler workers are available. 

**Try it.** Schedule two distinct jobs. Await both handles. Compare their worker names. [P09_MultipleScheduledTasks](module12_scheduling/P09_MultipleScheduledTasks.java)

## 13. Thread safety and concurrency issues

### 73. Does a correct count on one run prove thread safety?

Two workers can overwrite each other during read-modify-write. A result below 100 reveals a lost update. Seeing 100 once does not prove safety. 

**Try it.** Submit unsynchronized increments. Wait for the workers. Compare the final value with 100. [P01_SharedVariableProblem](module13_threadsafety/P01_SharedVariableProblem.java)

### 74. Why does synchronizing only the write lose increments?

Both workers read zero before either writes. Locking only the write still loses one increment. Protect the entire operation. 

**Try it.** Make both tasks read the old value. Release both at a barrier. Observe the lost increment. [P02_RaceConditionExample](module13_threadsafety/P02_RaceConditionExample.java)

### 75. How should multiple workers increment one map key?

ConcurrentHashMap.merge atomically updates one key. Separate get and put calls can lose updates. 

**Try it.** Merge each order into one shared key. Wait for completion. Read the aggregate. [P06_ConcurrentHashMapExample](module13_threadsafety/P06_ConcurrentHashMapExample.java)

### 76. How can you reproduce lock deadlock without hanging the JVM?

Opposite acquisition orders create a cycle. Timed second-lock attempts break the cycle. A thread dump shows the competing owners. Use the same global order at every call site.

**Try it.** Take opposite first locks. Meet at a barrier. Use finite second-lock attempts to break the cycle. [P08_DeadlockProblem](module13_threadsafety/P08_DeadlockProblem.java)

### 77. How can a one-worker pool deadlock with no application locks?

The parent occupies the only worker and waits for its queued child. A timeout breaks this dependency cycle. 

**Try it.** Let a parent occupy the only worker. Submit a child from the parent. Bound the wait and cancel the queued child. [P11_ThreadPoolStarvationDeadlock](module13_threadsafety/P11_ThreadPoolStarvationDeadlock.java)

### 78. How can a reused worker reveal an earlier user's data?

A reused worker retains its ThreadLocal values between tasks. remove in finally clears stale request data. 

**Try it.** Set context on the reused worker. Remove it in finally. Read from a later request. [P17_ThreadLocalMemoryLeakPrevention](module13_threadsafety/P17_ThreadLocalMemoryLeakPrevention.java)

## 14. CompletableFuture with ExecutorService

### 79. Which thread can execute a non-async continuation?

thenApply maps a value synchronously. The thread completing the source or a caller registering after completion can run it. 

**Try it.** Compute the source. Register a value transformation. Join its result. [P04_ThenApplyExample](module14_completablefuture/P04_ThenApplyExample.java)

### 80. When should thenCompose replace thenApply?

thenCompose flattens a dependent asynchronous lookup into a single result stage. 

**Try it.** Produce the first value. Start a dependent asynchronous calculation. Join the flattened value. [P07_ThenComposeExample](module14_completablefuture/P07_ThenComposeExample.java)

### 81. How do you merge two independent typed results?

thenCombine runs a function when both independent inputs succeed. 

**Try it.** Start two calculations. Register a combining function. Read one typed answer. [P08_ThenCombineExample](module14_completablefuture/P08_ThenCombineExample.java)

### 82. Can a failed stage win anyOf?

anyOf relays the first completion including failure. Other computations continue. 

**Try it.** Start two competing stages. Await the first completion. Read the winning value. [P10_AnyOfExample](module14_completablefuture/P10_AnyOfExample.java)

### 83. Does whenComplete normally recover a failed result?

whenComplete observes the outcome. A normally returning observer preserves the original failure. 

**Try it.** Fail a stage. Log its outcome in an observer. Catch the propagated exception. [P13_WhenCompleteExample](module14_completablefuture/P13_WhenCompleteExample.java)

### 84. Does orTimeout interrupt the supplier?

orTimeout completes the same stage exceptionally. Timeout and CompletableFuture.cancel do not interrupt the underlying supplier. 

**Try it.** Hold a supplier behind a gate. Expire the stage deadline. Release the still-owned underlying work. [P16_CompletableFutureTimeout](module14_completablefuture/P16_CompletableFutureTimeout.java)

## 15. ForkJoinPool and work stealing

### 85. What do fork and join do in a recursive calculation?

RecursiveTask.compute returns a value. fork exposes work and join retrieves its result. 

**Try it.** Define an integer range. Fork one half and compute the other. Join and sum the halves. [P02_RecursiveTaskExample](module15_forkjoin/P02_RecursiveTaskExample.java)

### 86. When is RecursiveAction preferable to RecursiveTask?

RecursiveAction performs side effects. Splitting disjoint array ranges avoids write conflicts. 

**Try it.** Split the array into disjoint ranges. Double individual elements. Print the changed array. [P03_RecursiveActionExample](module15_forkjoin/P03_RecursiveActionExample.java)

### 87. Why use half-open ranges when splitting?

A split changes granularity while preserving the range sum. Half-open ranges avoid double counting at boundaries. 

**Try it.** Run one range with several leaf sizes. Observe identical sums. Compare splitting strategies. [P04_DivideAndConquerExample](module15_forkjoin/P04_DivideAndConquerExample.java)

### 88. Where does an idle fork/join worker find more work?

Each worker can fork into its own deque. Idle peers steal from another end. Steal count varies by scheduling. 

**Try it.** Fork subranges for other workers. Log selected leaf executions. Read the approximate steal count. [P05_WorkStealingConcept](module15_forkjoin/P05_WorkStealingConcept.java)

### 89. Why can very small leaf tasks reduce performance?

Small leaf thresholds increase splitting overhead. JIT warm-up and processor availability influence these illustrative timings. 

**Try it.** Change the leaf threshold. Time each complete reduction. Compare elapsed intervals and results. [P10_ForkJoinPerformanceComparison](module15_forkjoin/P10_ForkJoinPerformanceComparison.java)

### 90. How can a blocking lookup delay CPU work in a ForkJoinPool?

Unmanaged blocking can occupy the only fork/join worker. Isolate blocking calls or use managed blocking where appropriate. 

**Try it.** Occupy the only worker with a wait. Submit CPU work and observe its timeout. Release and collect the answer. [P12_ForkJoinBlockingProblem](module15_forkjoin/P12_ForkJoinBlockingProblem.java)

## 16. Virtual threads

### 91. Where can a suspended virtual thread keep its stack state?

A virtual thread is a Java Thread scheduled by the JVM. Its execution stack can be stored on the heap. 

**Try it.** Build an unstarted virtual thread. Start the thread. Join after its probe. [P02_VirtualThreadBasic](module16_virtualthreads/P02_VirtualThreadBasic.java)

### 92. Why use ExecutorService with virtual threads?

ExecutorService retains submission, result and lifecycle management when its execution threads are virtual. 

**Try it.** Submit a blocking lookup. Read its Future. Close the service. [P06_VirtualThreadExecutorService](module16_virtualthreads/P06_VirtualThreadExecutorService.java)

### 93. Will adding virtual threads accelerate a CPU-bound sum?

A running calculation consumes carrier CPU time. More virtual threads do not create additional processor capacity. 

**Try it.** Submit a CPU-only reduction. Return its sum. Consider the processor demand. [P11_CPUIntensiveVirtualThreadExample](module16_virtualthreads/P11_CPUIntensiveVirtualThreadExample.java)

### 94. What does currentThread identify inside a virtual thread?

A carrier is a platform thread on which the JVM runs a mounted virtual thread. currentThread identifies the virtual thread. 

**Try it.** Run a probe inside the virtual thread. Read its logical thread flag. Trace the conceptual scheduler diagram. [P12_CarrierThreadConcept](module16_virtualthreads/P12_CarrierThreadConcept.java)

### 95. Why does a virtual-thread service still need a connection limit?

Two permits model two checked-out database connections. A virtual thread waiting for a permit still holds request state. 

**Try it.** Model two database connections. Acquire a slot for each query. Release after the simulated response. [P15_DatabaseConnectionLimitSimulation](module16_virtualthreads/P15_DatabaseConnectionLimitSimulation.java)

### 96. How did monitor pinning change between Java 21 and Java 24?

On Java 21 blocking while holding a monitor can pin a virtual thread to its carrier. Java 24 JEP 491 removes monitor-related pinning in ordinary synchronized code. Native frames can still pin. Use JFR or JDK-specific diagnostics for evidence. Thread names do not reveal mounting or pinning.

**Try it.** Enter a monitor on a virtual thread. Simulate a blocking operation. Interpret the behavior for the running JDK. [P19_VirtualThreadPinningConcept](module16_virtualthreads/P19_VirtualThreadPinningConcept.java)

## 17. Performance and monitoring

### 97. Where should CPU pool sizing experiments start?

CPU-heavy tasks need runnable cores. Start testing near available processor count and cap the demonstration at four. 

**Try it.** Choose a core-aware worker bound. Submit CPU reductions. Collect their results. [P02_CPUIntensiveThreadPool](module17_performance/P02_CPUIntensiveThreadPool.java)

### 98. How do waiting time and computing time affect a sizing estimate?

Threads approximately equal cores times target utilization times one plus the wait-to-compute ratio. Measure real waits and validate under load before choosing capacity. 

**Try it.** Read JVM-visible processors. Apply the wait-to-compute estimate. Compare it with downstream permits. [P04_ThreadPoolSizingExample](module17_performance/P04_ThreadPoolSizingExample.java)

### 99. Why measure queue delay separately from execution time?

Queue wait contributes to response time before service begins. A larger backlog under fixed throughput increases latency. 

**Try it.** Gate the only worker. Timestamp a queued task. Measure submission-to-start delay. [P07_QueueSizePerformanceImpact](module17_performance/P07_QueueSizePerformanceImpact.java)

### 100. What does getActiveCount actually measure?

It estimates how many workers are executing a task at the instant of observation. A worker blocked inside its task still counts. Compare this metric with CPU, queue age and worker stacks to understand utilization. 

**Try it.** Wait for both workers to enter. Sample active count. Release the workers. [P09_ActiveThreadMonitoring](module17_performance/P09_ActiveThreadMonitoring.java)

### 101. How do you calculate observed throughput?

Throughput divides completed work by elapsed seconds. Record failures and tail latency as well in production. 

**Try it.** Complete a known number of calls. Measure batch elapsed time. Divide completions by elapsed seconds. [P11_ThreadPoolThroughput](module17_performance/P11_ThreadPoolThroughput.java)

### 102. Why can queued tasks retain much more heap than the queue nodes?

Each waiting lambda retains its captured array. Payload bytes exclude object headers, tasks, stacks and queue nodes. 

**Try it.** Queue jobs that capture known byte arrays. Count them before release. Estimate retained payload bytes. [P13_MemoryConsumptionConcept](module17_performance/P13_MemoryConsumptionConcept.java)

## 18. Microservice scenarios

### 103. How can an API reduce latency when assembling product details?

Fan out product, inventory and price lookups, then assemble their values in a stable response order. 

**Try it.** Submit product, inventory and price. Wait on the typed handles. Assemble the fields in response order. [P02_ProductInventoryPricingAggregation](module18_realtime/P02_ProductInventoryPricingAggregation.java)

### 104. How should repeated payment requests share a result?

A shared idempotency key coalesces duplicate local payments. Real payment systems require durable deduplication across restarts. 

**Try it.** Submit two calls with the same order ID. Compute its receipt once. Count distinct simulated payments. [P05_PaymentProcessingSimulation](module18_realtime/P05_PaymentProcessingSimulation.java)

### 105. Where should an external call deadline be enforced?

A request deadline bounds local waiting. Cancel outstanding work and configure real client I/O deadlines too. 

**Try it.** Block an external call. Expire the caller's wait. Cancel the outstanding request and release its gate. [P09_ExternalApiTimeoutHandling](module18_realtime/P09_ExternalApiTimeoutHandling.java)

### 106. How do separate pools protect a critical request path?

Separate worker budgets isolate slow background calls from latency-sensitive work. Shared downstream dependencies may still bottleneck. 

**Try it.** Occupy the background executor. Issue a query on the critical pool. Release the background gate after receiving the answer. [P13_MultipleExecutorBulkheadPattern](module18_realtime/P13_MultipleExecutorBulkheadPattern.java)

### 107. Can an asynchronous in-process audit guarantee delivery after a crash?

Enqueuing an audit event decouples request latency from local writing. A process crash can lose in-memory events. Kafka or a durable outbox can persist required events. 

**Try it.** Submit an audit write. Allow request processing to continue. Observe completion of the local write. [P17_AsynchronousAuditLogging](module18_realtime/P17_AsynchronousAuditLogging.java)

### 108. How do you propagate a request ID without leaking it?

Capture context at submission and install it around worker execution. Clean up both ends to avoid cross-request leakage. 

**Try it.** Capture request context on main. Install it on the worker for one task. Remove it on both threads. [P19_ThreadLocalContextPropagation](module18_realtime/P19_ThreadLocalContextPropagation.java)

## 19. Production problems and solutions

### 109. What small experiment reveals unbounded backlog growth?

Twenty queued jobs model backlog growth safely. Heap samples and rising queue age expose retained payloads. 

**Try it.** Hold a worker. Submit twenty waiting jobs. Measure retained work before releasing it. [P01_UnboundedQueueMemoryProblem](module19_productionissues/P01_UnboundedQueueMemoryProblem.java)

### 110. How can you detect platform-thread growth before hitting OS limits?

Cached-pool handoffs expand the worker count under blocking load. Eight submissions safely show growth. Monitor live platform threads and native stack memory. 

**Try it.** Keep eight platform tasks occupied. Wait until all eight enter. Read the expanded pool size. [P03_TooManyPlatformThreadsProblem](module19_productionissues/P03_TooManyPlatformThreadsProblem.java)

### 111. How can you diagnose an indefinitely waiting Future.get?

A plain get cannot return a result while its producer is gated. An external observer bounds the demonstration. Inspect stacks for Future.get. 

**Try it.** Wait on a gated result from a second task. Use a timed external observer. Release the gate to end the reproduction. [P05_FutureGetIndefiniteWaitProblem](module19_productionissues/P05_FutureGetIndefiniteWaitProblem.java)

### 112. Why can a healthy worker hide a failed business operation?

The ignored exception stays inside FutureTask. A healthy worker and a completed Future can coexist with lost business work. 

**Try it.** Fail a submitted job without getting its result. Run a healthy probe on the same worker. Check the failed handle's done flag. [P11_SilentTaskExceptionProblem](module19_productionissues/P11_SilentTaskExceptionProblem.java)

### 113. Which metrics distinguish exhausted connections from insufficient workers?

Compare active and idle connection counts, checkout timeouts, checkout latency and query duration with executor queue wait and worker stacks. Workers blocked in checkout while all connections are in use point to downstream capacity. More workers can increase contention. 

**Try it.** Reserve the only simulated connection. Attempt a timed checkout. Observe failure and release the reservation. [P15_DatabaseExhaustionProblem](module19_productionissues/P15_DatabaseExhaustionProblem.java)

### 114. Where should overload rejection be handled?

A full queue with no worker capacity rejects the next task. Surface the failure at the request boundary. 

**Try it.** Fill a bounded queue and its worker. Attempt a new task. Observe rejection at submission. [P19_TaskRejectionProblem](module19_productionissues/P19_TaskRejectionProblem.java)

## 20. Interview coding exercises

### 115. How would you run 100 jobs with at most five workers?

A five-worker pool bounds simultaneous execution. A latch counts tasks independently of worker count. Alternative: invokeAll and inspect each result.

**Try it.** Submit one hundred tasks to five workers. Count every completion. List the participating threads. [P02_Execute100TasksUsing5Threads](module20_interview/P02_Execute100TasksUsing5Threads.java)

### 116. How can you find a maximum across independent partitions?

Independent partitions compute local maxima. The maximum of the partial answers is the global maximum. Alternative: parallel stream reduction. Define an empty-input policy.

**Try it.** Find the maximum in each half. Read both Futures. Choose the larger answer. [P04_FindMaximumUsingMultipleThreads](module20_interview/P04_FindMaximumUsingMultipleThreads.java)

### 117. How does first completion differ from first success?

A completion service returns the first completed Future, which may hold a failure. Alternative: CompletableFuture.anyOf.

**Try it.** Gate the first submission. Read from the completion queue. Release and collect the slower task. [P07_FirstCompletedTaskResult](module20_interview/P07_FirstCompletedTaskResult.java)

### 118. How would you print odd and even numbers in strict order?

Alternating permits transfer the turn between two workers. Only the permitted parity prints. Alternative: one monitor and a condition loop.

**Try it.** Give the odd worker the initial permit. Hand the turn to the other parity after printing. Join both tasks. [P12_OddEvenNumberUsingThreads](module20_interview/P12_OddEvenNumberUsingThreads.java)

### 119. Which parts of a production executor are missing from a two-worker teaching pool?

Educational pool only. A bounded FIFO, two worker loops and one stop token per worker illustrate dispatch and shutdown. This lacks production failure recovery and lifecycle coordination. Alternative: use ThreadPoolExecutor in production.

**Try it.** Start two worker loops. Put jobs followed by one stop token per worker. Join both workers after draining. [P14_CustomThreadPoolImplementation](module20_interview/P14_CustomThreadPoolImplementation.java)

### 120. How can you bound downstream calls without pooling virtual threads?

A semaphore caps simultaneous downstream calls even when the executor can create many virtual threads. Alternative: bound admission using a connection pool or a bounded request queue.

**Try it.** Start virtual threads for independent calls. Limit resource access with two permits. Verify peak use. [P20_VirtualThreadConcurrencyLimit](module20_interview/P20_VirtualThreadConcurrencyLimit.java)
