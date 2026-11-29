# From submission to termination

## Contracts and implementations

```text
Executor                        execute(Runnable)
  |
  +-- ExecutorService           submit, invokeAll, invokeAny, shutdown, close
        |
        +-- ScheduledExecutorService       [interface extends ExecutorService]
        |     ^
        |     | implements
        |     ScheduledThreadPoolExecutor
        |                  |
        |                  +-- extends ThreadPoolExecutor
        |
        +-- implemented by AbstractExecutorService
                 |
                 +-- ThreadPoolExecutor
                 +-- ForkJoinPool

Executors -- static factory methods --> configured executor or delegating wrapper
```

Read the vertical lines from general contract toward specialization. AbstractExecutorService supplies a reusable submission algorithm. Subclasses still supply execution and lifecycle policies. ScheduledThreadPoolExecutor adds delayed and periodic execution. ForkJoinPool manages worker deques and helps workers find other available tasks. Executors is an independent factory class.

## Who owns each operation?

Follow module02 P12 alongside this diagram. The program constructs its components explicitly so you can see the ownership. Calling the OpenJDK 21 fixed-pool factory performs several of these construction steps for the caller.

```text
application
    +-- new ArrayBlockingQueue(capacity)
    +-- define ThreadFactory
    +-- new ThreadPoolExecutor(core, max, keepAlive, queue, factory)
    |
    +-- execute(first) ------> pool adds Worker(first)
                                |
                                +-- factory.newThread(worker)
                                |       returns an unstarted Thread
                                +-- pool starts Thread
                                           |
                                     Worker.run
                                           |
                                runWorker: firstTask.run()
                                           |
                        +--> getTask: queue.take or timed poll
                        |                  |
                        +----------- nextTask.run()
```

1. The application asks Executors for a service or constructs the implementation. The declared variable can be an ExecutorService either way.
2. For newFixedThreadPool the factory constructs a ThreadPoolExecutor with equal core and maximum sizes.
3. The fixed factory creates a LinkedBlockingQueue. P12 supplies its own bounded queue so waiting capacity is explicit.
4. A default constructor path obtains Executors.defaultThreadFactory(). P12 creates a naming factory instead.
5. On admission the pool's internal addWorker path constructs its private Worker object.
6. Worker construction asks the configured factory to create a Thread with the Worker as its Runnable.
7. The pool registers the worker and starts its thread. A factory should return the unstarted thread.
8. Application code calls execute or submit. Creation and submission can occur on different threads.
9. A successful work-queue offer stores a waiting task. A worker's first task can bypass the queue.
10. The worker loop calls getTask, which uses blocking take or timed poll according to idle policy.
11. The actual worker thread calls run on the Runnable. A FutureTask then calls its wrapped Callable.
12. After one task returns, the worker loops to get another. An escaping unchecked failure can end a worker. Pool state and demand determine replacement.
13. The lifecycle owner initiates shutdown. When state, queue and worker-count conditions permit, the pool runs its termination hook and signals waiters.

Worker and runWorker describe the OpenJDK implementation. Public metrics, a ThreadFactory, task logs and lifecycle hooks expose observable behavior without private reflection.

## Admission and overload

```text
execute(command)
   | below core? ---------- yes --> try new worker(command)
   | open and offer succeeds? ----> recheck state after enqueue
   |                               remove/reject if shutdown won race
   |                               ensure some worker can drain queue
   | queue refused? --------------> try worker(command) up to maximum
   | no capacity or closed? ------> rejection handler
```

In module09 P15 the gate keeps four assigned tasks from finishing. With core 2, max 4 and three FIFO slots, tasks 1–2 start workers, 3–5 wait, 6–7 start extra workers and 8 reaches AbortPolicy. Tasks 6–7 can start before 3–5. FIFO describes queue removal order, not global start order. Core workers are normally lazy. Prestarting removes initial thread creation from the first submission's path.

## Dispatch, results and failures

```text
execute(Runnable) -> ThreadPoolExecutor -> Worker -> Runnable.run()
                                                    |
                                           escaping failure
                                                    v
                                       uncaught exception handler

submit(Callable) -> AbstractExecutorService.submit
                        |
                   newTaskFor(callable)
                        |
                     FutureTask -------------> handle returned to caller
                        |                                  |
                     execute(wrapper)                      get()
                        |                                  |
                     worker.run -> FutureTask.run -> call -> store outcome
                                                          -> wake waiters
```

execute has a void dispatch contract. submit adds a result holder. A successful plain Runnable submission stores null. FutureTask records either a result or an exception and coordinates waiters and cancellation. A failed get throws ExecutionException with the task error as its cause. Cancellation is terminal for the handle. Interrupting a runner is a cooperative request. The runner can still be executing cleanup after isDone becomes true.

## Lifecycle

```text
 RUNNING -- shutdown ------> SHUTDOWN (drain accepted work)
    |                            |
    +------ shutdownNow ------> STOP (interrupt, drain waiting work)
                                 |
 SHUTDOWN + empty queue           |
          +----------------------+-- no workers --> TIDYING
                                                      |
                                                terminated() hook
                                                      |
                                                  TERMINATED
```

shutdown returns promptly. awaitTermination waits up to its caller's deadline. shutdownNow returns never-started Runnables. If they are submitted FutureTasks, the owner may need to cancel their handles. close performs orderly shutdown and waits. If interrupted while waiting, it attempts an immediate stop, continues waiting and restores interruption before returning. Uncooperative tasks can still delay return.

## Scheduled work and work stealing

```text
scheduler -> delay-ordered heap -> eligible head -> core worker
periodic completion -> compute next deadline -> reinsert same series

external submission -> ForkJoinPool -> worker A deque [left half]
                                           |                |
                                     computes right     worker B steals
                                           +------ join ----+
```

Fixed rate advances the previous target time. Fixed delay advances from the previous finish. Successive executions of one periodic series never overlap. A thrown exception ends that series. A ForkJoinTask should split only above a useful leaf threshold. Compute one half locally while the other can be stolen.

## Virtual threads

```text
service -> per-task executor -> virtual thread per request
                                     |
                                JVM scheduler
                                     |
                            carrier platform threads
                                     |
                                  OS / CPU

supported blocking wait -> park/unmount -> carrier can run another task
readiness -> eligible virtual thread -> mount on an available carrier
```

Virtual threads retain sequential stacks and local variables while parked. Carrier identity may change across a wait. Thread.currentThread returns the virtual thread. Its name does not reveal a mount or unmount. Java 21 can pin carriers when blocking inside synchronized code. JDK 24 changed monitor handling through JEP 491. Native and foreign-function interactions can still require a carrier. A database connection, memory budget and downstream throughput remain finite regardless of thread type.

Consult the [Java 21 concurrency package](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/package-summary.html), [ThreadPoolExecutor specification](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html), [OpenJDK 21 implementation](https://github.com/openjdk/jdk21u/blob/master/src/java.base/share/classes/java/util/concurrent/ThreadPoolExecutor.java) and [JEP 491](https://openjdk.org/jeps/491).
