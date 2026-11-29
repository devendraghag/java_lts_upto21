# Java ExecutorService practical lab

Work through 296 executable lessons in 20 modules. The first ten programs move from starting a thread to reusing one worker for several tasks. Later modules use the same ideas to explain overload, failed tasks and service deadlines.

## Running a program

Use a JDK 21 installation with the project's Maven wrapper. The existing POM compiles with release 21. This lets every example use try-with-resources for executor ownership. The virtual-thread and per-task factories are final APIs in this release. No preview flags, external services or third-party libraries are required.

From the project root in PowerShell:

```powershell
.\mvnw.cmd -B compile
$base = 'com.example.example.executorservice'
java -cp target/classes "$base.module01_basics.P01_TraditionalThreadExample"
```

For any entry below, replace the package suffix and class name with the linked folder and filename, dropping `.java`. In an IDE, import the Maven project, select JDK 21 and run the class's `main` method. Each launch starts a separate process. Names, interleavings, metric estimates and elapsed times may vary. Sample output is illustrative.

## Learning order

Log prefixes show the executing thread. For an unnamed virtual thread, the examples print `virtual-<id>` using its Java thread ID. This display label identifies the task thread, not its carrier.

1. **Modules 01–05.** Trace a task from its definition to the thread that executes it. Compare the two submission methods and identify who observes their failures.
2. **Modules 06–08.** Predict which thread waits, what a timeout changes, and when a pool can terminate.
3. **Modules 09–13.** Draw the queue after each submission. Predict which tasks run when capacity runs out. Follow with scheduling, visibility and locking.
4. **Modules 14–17.** Express dependencies as stages, divide CPU work, overlap blocking calls with virtual threads and measure the differences.
5. **Modules 18–20.** Run each service scenario, diagnose the production issue, then solve the corresponding interview exercise before reading its implementation.

The labels describe the lesson, so the beginner Runnable and Callable exercises follow an intermediate look inside the executor. There are 33 beginner, 92 intermediate and 171 advanced programs.

[Architecture](ARCHITECTURE.md) · [Cheat sheet](CHEAT_SHEET.md) · [Interview questions](INTERVIEW_QUESTIONS.md) · [Production practices](PRODUCTION_BEST_PRACTICES.md) · [Learning tracker](LEARNING_TRACKER.md)

## Program index

### module01_basics — Multithreading fundamentals

Beginner · 10 programs

- [P01_TraditionalThreadExample](module01_basics/P01_TraditionalThreadExample.java)
- [P02_MultipleThreadsExample](module01_basics/P02_MultipleThreadsExample.java)
- [P03_RunnableInterfaceExample](module01_basics/P03_RunnableInterfaceExample.java)
- [P04_RunnableUsingLambda](module01_basics/P04_RunnableUsingLambda.java)
- [P05_ThreadCreationOverhead](module01_basics/P05_ThreadCreationOverhead.java)
- [P06_SequentialVsConcurrentExecution](module01_basics/P06_SequentialVsConcurrentExecution.java)
- [P07_ThreadVsExecutorService](module01_basics/P07_ThreadVsExecutorService.java)
- [P08_FirstExecutorServiceExample](module01_basics/P08_FirstExecutorServiceExample.java)
- [P09_ThreadReuseExample](module01_basics/P09_ThreadReuseExample.java)
- [P10_TaskVsThreadExample](module01_basics/P10_TaskVsThreadExample.java)

### module02_architecture — ExecutorService hierarchy and architecture

Intermediate · 12 programs

- [P01_ExecutorInterfaceExample](module02_architecture/P01_ExecutorInterfaceExample.java)
- [P02_ExecutorServiceInterfaceExample](module02_architecture/P02_ExecutorServiceInterfaceExample.java)
- [P03_ExecutorsUtilityClassExample](module02_architecture/P03_ExecutorsUtilityClassExample.java)
- [P04_AbstractExecutorServiceExample](module02_architecture/P04_AbstractExecutorServiceExample.java)
- [P05_ThreadPoolExecutorImplementation](module02_architecture/P05_ThreadPoolExecutorImplementation.java)
- [P06_ExecutorRuntimeClassExample](module02_architecture/P06_ExecutorRuntimeClassExample.java)
- [P07_CustomThreadFactoryExample](module02_architecture/P07_CustomThreadFactoryExample.java)
- [P08_LazyThreadCreationExample](module02_architecture/P08_LazyThreadCreationExample.java)
- [P09_PrestartCoreThreadExample](module02_architecture/P09_PrestartCoreThreadExample.java)
- [P10_WorkerThreadReuseExample](module02_architecture/P10_WorkerThreadReuseExample.java)
- [P11_InternalTaskQueueExample](module02_architecture/P11_InternalTaskQueueExample.java)
- [P12_CompleteExecutorArchitectureExample](module02_architecture/P12_CompleteExecutorArchitectureExample.java)

### module03_threadpools — Types of thread pools

Intermediate · 17 programs

- [P01_FixedThreadPoolBasic](module03_threadpools/P01_FixedThreadPoolBasic.java)
- [P02_FixedThreadPoolMultipleTasks](module03_threadpools/P02_FixedThreadPoolMultipleTasks.java)
- [P03_FixedThreadPoolQueueBehaviour](module03_threadpools/P03_FixedThreadPoolQueueBehaviour.java)
- [P04_SingleThreadExecutorBasic](module03_threadpools/P04_SingleThreadExecutorBasic.java)
- [P05_SingleThreadExecutorTaskOrdering](module03_threadpools/P05_SingleThreadExecutorTaskOrdering.java)
- [P06_CachedThreadPoolBasic](module03_threadpools/P06_CachedThreadPoolBasic.java)
- [P07_CachedThreadPoolThreadReuse](module03_threadpools/P07_CachedThreadPoolThreadReuse.java)
- [P08_CachedThreadPoolIdleTimeout](module03_threadpools/P08_CachedThreadPoolIdleTimeout.java)
- [P09_ScheduledThreadPoolBasic](module03_threadpools/P09_ScheduledThreadPoolBasic.java)
- [P10_DelayedTaskExecution](module03_threadpools/P10_DelayedTaskExecution.java)
- [P11_ScheduleAtFixedRate](module03_threadpools/P11_ScheduleAtFixedRate.java)
- [P12_ScheduleWithFixedDelay](module03_threadpools/P12_ScheduleWithFixedDelay.java)
- [P13_FixedRateVsFixedDelay](module03_threadpools/P13_FixedRateVsFixedDelay.java)
- [P14_WorkStealingPoolExample](module03_threadpools/P14_WorkStealingPoolExample.java)
- [P15_ThreadPerTaskExecutorExample](module03_threadpools/P15_ThreadPerTaskExecutorExample.java)
- [P16_VirtualThreadPerTaskExecutor](module03_threadpools/P16_VirtualThreadPerTaskExecutor.java)
- [P17_AllThreadPoolsComparison](module03_threadpools/P17_AllThreadPoolsComparison.java)

### module04_tasksubmission — execute() and submit()

Beginner · 11 programs

- [P01_ExecuteRunnableExample](module04_tasksubmission/P01_ExecuteRunnableExample.java)
- [P02_SubmitRunnableExample](module04_tasksubmission/P02_SubmitRunnableExample.java)
- [P03_SubmitCallableExample](module04_tasksubmission/P03_SubmitCallableExample.java)
- [P04_SubmitRunnableWithResult](module04_tasksubmission/P04_SubmitRunnableWithResult.java)
- [P05_ExecuteVsSubmit](module04_tasksubmission/P05_ExecuteVsSubmit.java)
- [P06_ExecuteExceptionHandling](module04_tasksubmission/P06_ExecuteExceptionHandling.java)
- [P07_SubmitExceptionHandling](module04_tasksubmission/P07_SubmitExceptionHandling.java)
- [P08_UncaughtExceptionHandlerExample](module04_tasksubmission/P08_UncaughtExceptionHandlerExample.java)
- [P09_FutureTaskInternalExample](module04_tasksubmission/P09_FutureTaskInternalExample.java)
- [P10_AbstractExecutorServiceSubmitFlow](module04_tasksubmission/P10_AbstractExecutorServiceSubmitFlow.java)
- [P11_ExecuteVsSubmitPerformanceExample](module04_tasksubmission/P11_ExecuteVsSubmitPerformanceExample.java)

### module05_runnable_callable — Runnable and Callable

Beginner · 12 programs

- [P01_RunnableBasicExample](module05_runnable_callable/P01_RunnableBasicExample.java)
- [P02_RunnableLambdaExample](module05_runnable_callable/P02_RunnableLambdaExample.java)
- [P03_RunnableMultipleTasks](module05_runnable_callable/P03_RunnableMultipleTasks.java)
- [P04_RunnableCheckedExceptionHandling](module05_runnable_callable/P04_RunnableCheckedExceptionHandling.java)
- [P05_CallableBasicExample](module05_runnable_callable/P05_CallableBasicExample.java)
- [P06_CallableReturningString](module05_runnable_callable/P06_CallableReturningString.java)
- [P07_CallableReturningInteger](module05_runnable_callable/P07_CallableReturningInteger.java)
- [P08_CallableReturningCustomObject](module05_runnable_callable/P08_CallableReturningCustomObject.java)
- [P09_CallableCheckedException](module05_runnable_callable/P09_CallableCheckedException.java)
- [P10_MultipleCallableTasks](module05_runnable_callable/P10_MultipleCallableTasks.java)
- [P11_RunnableVsCallable](module05_runnable_callable/P11_RunnableVsCallable.java)
- [P12_RunnableToCallableConversion](module05_runnable_callable/P12_RunnableToCallableConversion.java)

### module06_future — Future and FutureTask

Intermediate · 15 programs

- [P01_FutureBasicExample](module06_future/P01_FutureBasicExample.java)
- [P02_FutureGetExample](module06_future/P02_FutureGetExample.java)
- [P03_FutureBlockingBehaviour](module06_future/P03_FutureBlockingBehaviour.java)
- [P04_FutureNonBlockingCheck](module06_future/P04_FutureNonBlockingCheck.java)
- [P05_FutureIsDoneExample](module06_future/P05_FutureIsDoneExample.java)
- [P06_FutureTimeoutExample](module06_future/P06_FutureTimeoutExample.java)
- [P07_FutureCancelExample](module06_future/P07_FutureCancelExample.java)
- [P08_FutureIsCancelledExample](module06_future/P08_FutureIsCancelledExample.java)
- [P09_FutureCancellationWithInterruption](module06_future/P09_FutureCancellationWithInterruption.java)
- [P10_FutureExecutionException](module06_future/P10_FutureExecutionException.java)
- [P11_FutureInterruptedException](module06_future/P11_FutureInterruptedException.java)
- [P12_FutureTaskWithRunnable](module06_future/P12_FutureTaskWithRunnable.java)
- [P13_FutureTaskWithCallable](module06_future/P13_FutureTaskWithCallable.java)
- [P14_MultipleFutureResults](module06_future/P14_MultipleFutureResults.java)
- [P15_FutureLimitations](module06_future/P15_FutureLimitations.java)

### module07_bulktasks — Bulk task execution

Intermediate · 12 programs

- [P01_InvokeAllBasicExample](module07_bulktasks/P01_InvokeAllBasicExample.java)
- [P02_InvokeAllMultipleResults](module07_bulktasks/P02_InvokeAllMultipleResults.java)
- [P03_InvokeAllWithTimeout](module07_bulktasks/P03_InvokeAllWithTimeout.java)
- [P04_InvokeAllExceptionHandling](module07_bulktasks/P04_InvokeAllExceptionHandling.java)
- [P05_InvokeAnyBasicExample](module07_bulktasks/P05_InvokeAnyBasicExample.java)
- [P06_InvokeAnyWithTimeout](module07_bulktasks/P06_InvokeAnyWithTimeout.java)
- [P07_InvokeAnyFailedTasksExample](module07_bulktasks/P07_InvokeAnyFailedTasksExample.java)
- [P08_InvokeAllVsInvokeAny](module07_bulktasks/P08_InvokeAllVsInvokeAny.java)
- [P09_MultipleFutureVsInvokeAll](module07_bulktasks/P09_MultipleFutureVsInvokeAll.java)
- [P10_ExecutorCompletionServiceBasic](module07_bulktasks/P10_ExecutorCompletionServiceBasic.java)
- [P11_CompletionOrderVsSubmissionOrder](module07_bulktasks/P11_CompletionOrderVsSubmissionOrder.java)
- [P12_FirstSuccessfulServiceResponse](module07_bulktasks/P12_FirstSuccessfulServiceResponse.java)

### module08_lifecycle — Executor lifecycle and shutdown

Intermediate · 12 programs

- [P01_ExecutorWithoutShutdown](module08_lifecycle/P01_ExecutorWithoutShutdown.java)
- [P02_ShutdownExample](module08_lifecycle/P02_ShutdownExample.java)
- [P03_ShutdownNowExample](module08_lifecycle/P03_ShutdownNowExample.java)
- [P04_AwaitTerminationExample](module08_lifecycle/P04_AwaitTerminationExample.java)
- [P05_IsShutdownExample](module08_lifecycle/P05_IsShutdownExample.java)
- [P06_IsTerminatedExample](module08_lifecycle/P06_IsTerminatedExample.java)
- [P07_GracefulShutdownExample](module08_lifecycle/P07_GracefulShutdownExample.java)
- [P08_ShutdownWithRunningTasks](module08_lifecycle/P08_ShutdownWithRunningTasks.java)
- [P09_ShutdownWithQueuedTasks](module08_lifecycle/P09_ShutdownWithQueuedTasks.java)
- [P10_SubmitTaskAfterShutdown](module08_lifecycle/P10_SubmitTaskAfterShutdown.java)
- [P11_TryWithResourcesExecutor](module08_lifecycle/P11_TryWithResourcesExecutor.java)
- [P12_CompleteLifecycleExample](module08_lifecycle/P12_CompleteLifecycleExample.java)

### module09_threadpoolexecutor — ThreadPoolExecutor configuration

Advanced · 15 programs

- [P01_CustomThreadPoolExecutor](module09_threadpoolexecutor/P01_CustomThreadPoolExecutor.java)
- [P02_CorePoolSizeExample](module09_threadpoolexecutor/P02_CorePoolSizeExample.java)
- [P03_MaximumPoolSizeExample](module09_threadpoolexecutor/P03_MaximumPoolSizeExample.java)
- [P04_KeepAliveTimeExample](module09_threadpoolexecutor/P04_KeepAliveTimeExample.java)
- [P05_AllowCoreThreadTimeout](module09_threadpoolexecutor/P05_AllowCoreThreadTimeout.java)
- [P06_BoundedQueueExample](module09_threadpoolexecutor/P06_BoundedQueueExample.java)
- [P07_UnboundedQueueExample](module09_threadpoolexecutor/P07_UnboundedQueueExample.java)
- [P08_DynamicThreadCreation](module09_threadpoolexecutor/P08_DynamicThreadCreation.java)
- [P09_ThreadPoolSaturation](module09_threadpoolexecutor/P09_ThreadPoolSaturation.java)
- [P10_DynamicPoolSizeModification](module09_threadpoolexecutor/P10_DynamicPoolSizeModification.java)
- [P11_CustomThreadFactory](module09_threadpoolexecutor/P11_CustomThreadFactory.java)
- [P12_BeforeExecuteHook](module09_threadpoolexecutor/P12_BeforeExecuteHook.java)
- [P13_AfterExecuteHook](module09_threadpoolexecutor/P13_AfterExecuteHook.java)
- [P14_TerminatedHook](module09_threadpoolexecutor/P14_TerminatedHook.java)
- [P15_CompleteCustomThreadPool](module09_threadpoolexecutor/P15_CompleteCustomThreadPool.java)

### module10_blockingqueue — Blocking queues and task management

Intermediate · 12 programs

- [P01_BlockingQueueBasic](module10_blockingqueue/P01_BlockingQueueBasic.java)
- [P02_ArrayBlockingQueueExample](module10_blockingqueue/P02_ArrayBlockingQueueExample.java)
- [P03_LinkedBlockingQueueExample](module10_blockingqueue/P03_LinkedBlockingQueueExample.java)
- [P04_SynchronousQueueExample](module10_blockingqueue/P04_SynchronousQueueExample.java)
- [P05_PriorityBlockingQueueExample](module10_blockingqueue/P05_PriorityBlockingQueueExample.java)
- [P06_DelayQueueExample](module10_blockingqueue/P06_DelayQueueExample.java)
- [P07_BoundedVsUnboundedQueue](module10_blockingqueue/P07_BoundedVsUnboundedQueue.java)
- [P08_ProducerConsumerExample](module10_blockingqueue/P08_ProducerConsumerExample.java)
- [P09_QueueFullScenario](module10_blockingqueue/P09_QueueFullScenario.java)
- [P10_TaskQueueMonitoring](module10_blockingqueue/P10_TaskQueueMonitoring.java)
- [P11_ThreadPoolWithPriorityTasks](module10_blockingqueue/P11_ThreadPoolWithPriorityTasks.java)
- [P12_ThreadPoolQueueComparison](module10_blockingqueue/P12_ThreadPoolQueueComparison.java)

### module11_rejectionpolicy — Rejection and backpressure

Advanced · 10 programs

- [P01_AbortPolicyExample](module11_rejectionpolicy/P01_AbortPolicyExample.java)
- [P02_CallerRunsPolicyExample](module11_rejectionpolicy/P02_CallerRunsPolicyExample.java)
- [P03_DiscardPolicyExample](module11_rejectionpolicy/P03_DiscardPolicyExample.java)
- [P04_DiscardOldestPolicyExample](module11_rejectionpolicy/P04_DiscardOldestPolicyExample.java)
- [P05_CustomRejectionHandler](module11_rejectionpolicy/P05_CustomRejectionHandler.java)
- [P06_RejectedExecutionException](module11_rejectionpolicy/P06_RejectedExecutionException.java)
- [P07_ThreadPoolBackpressure](module11_rejectionpolicy/P07_ThreadPoolBackpressure.java)
- [P08_RejectionPolicyAfterShutdown](module11_rejectionpolicy/P08_RejectionPolicyAfterShutdown.java)
- [P09_SilentDiscardWithFutureProblem](module11_rejectionpolicy/P09_SilentDiscardWithFutureProblem.java)
- [P10_AllRejectionPoliciesComparison](module11_rejectionpolicy/P10_AllRejectionPoliciesComparison.java)

### module12_scheduling — Scheduled execution

Intermediate · 12 programs

- [P01_ScheduledExecutorBasic](module12_scheduling/P01_ScheduledExecutorBasic.java)
- [P02_OneTimeDelayedTask](module12_scheduling/P02_OneTimeDelayedTask.java)
- [P03_PeriodicTaskExample](module12_scheduling/P03_PeriodicTaskExample.java)
- [P04_FixedRateScheduling](module12_scheduling/P04_FixedRateScheduling.java)
- [P05_FixedDelayScheduling](module12_scheduling/P05_FixedDelayScheduling.java)
- [P06_LongRunningScheduledTask](module12_scheduling/P06_LongRunningScheduledTask.java)
- [P07_ScheduledTaskCancellation](module12_scheduling/P07_ScheduledTaskCancellation.java)
- [P08_ScheduledTaskExceptionHandling](module12_scheduling/P08_ScheduledTaskExceptionHandling.java)
- [P09_MultipleScheduledTasks](module12_scheduling/P09_MultipleScheduledTasks.java)
- [P10_HealthCheckScheduler](module12_scheduling/P10_HealthCheckScheduler.java)
- [P11_CacheRefreshScheduler](module12_scheduling/P11_CacheRefreshScheduler.java)
- [P12_ScheduledReportGeneration](module12_scheduling/P12_ScheduledReportGeneration.java)

### module13_threadsafety — Thread safety and concurrency issues

Advanced · 18 programs

- [P01_SharedVariableProblem](module13_threadsafety/P01_SharedVariableProblem.java)
- [P02_RaceConditionExample](module13_threadsafety/P02_RaceConditionExample.java)
- [P03_SynchronizedSolution](module13_threadsafety/P03_SynchronizedSolution.java)
- [P04_AtomicIntegerSolution](module13_threadsafety/P04_AtomicIntegerSolution.java)
- [P05_ReentrantLockExample](module13_threadsafety/P05_ReentrantLockExample.java)
- [P06_ConcurrentHashMapExample](module13_threadsafety/P06_ConcurrentHashMapExample.java)
- [P07_ThreadSafeCollectionExample](module13_threadsafety/P07_ThreadSafeCollectionExample.java)
- [P08_DeadlockProblem](module13_threadsafety/P08_DeadlockProblem.java)
- [P09_DeadlockPrevention](module13_threadsafety/P09_DeadlockPrevention.java)
- [P10_ThreadStarvationProblem](module13_threadsafety/P10_ThreadStarvationProblem.java)
- [P11_ThreadPoolStarvationDeadlock](module13_threadsafety/P11_ThreadPoolStarvationDeadlock.java)
- [P12_ThreadPoolStarvationSolution](module13_threadsafety/P12_ThreadPoolStarvationSolution.java)
- [P13_SemaphoreExample](module13_threadsafety/P13_SemaphoreExample.java)
- [P14_CountDownLatchExample](module13_threadsafety/P14_CountDownLatchExample.java)
- [P15_CyclicBarrierExample](module13_threadsafety/P15_CyclicBarrierExample.java)
- [P16_ThreadLocalExample](module13_threadsafety/P16_ThreadLocalExample.java)
- [P17_ThreadLocalMemoryLeakPrevention](module13_threadsafety/P17_ThreadLocalMemoryLeakPrevention.java)
- [P18_VisibilityAndVolatileExample](module13_threadsafety/P18_VisibilityAndVolatileExample.java)

### module14_completablefuture — CompletableFuture with ExecutorService

Advanced · 20 programs

- [P01_FutureVsCompletableFuture](module14_completablefuture/P01_FutureVsCompletableFuture.java)
- [P02_RunAsyncExample](module14_completablefuture/P02_RunAsyncExample.java)
- [P03_SupplyAsyncExample](module14_completablefuture/P03_SupplyAsyncExample.java)
- [P04_ThenApplyExample](module14_completablefuture/P04_ThenApplyExample.java)
- [P05_ThenAcceptExample](module14_completablefuture/P05_ThenAcceptExample.java)
- [P06_ThenRunExample](module14_completablefuture/P06_ThenRunExample.java)
- [P07_ThenComposeExample](module14_completablefuture/P07_ThenComposeExample.java)
- [P08_ThenCombineExample](module14_completablefuture/P08_ThenCombineExample.java)
- [P09_AllOfExample](module14_completablefuture/P09_AllOfExample.java)
- [P10_AnyOfExample](module14_completablefuture/P10_AnyOfExample.java)
- [P11_ExceptionallyExample](module14_completablefuture/P11_ExceptionallyExample.java)
- [P12_HandleExample](module14_completablefuture/P12_HandleExample.java)
- [P13_WhenCompleteExample](module14_completablefuture/P13_WhenCompleteExample.java)
- [P14_CustomExecutorExample](module14_completablefuture/P14_CustomExecutorExample.java)
- [P15_CommonPoolVsCustomExecutor](module14_completablefuture/P15_CommonPoolVsCustomExecutor.java)
- [P16_CompletableFutureTimeout](module14_completablefuture/P16_CompletableFutureTimeout.java)
- [P17_CompleteOnTimeoutExample](module14_completablefuture/P17_CompleteOnTimeoutExample.java)
- [P18_AsyncVsNonAsyncMethods](module14_completablefuture/P18_AsyncVsNonAsyncMethods.java)
- [P19_ParallelMicroserviceCalls](module14_completablefuture/P19_ParallelMicroserviceCalls.java)
- [P20_CompleteAsyncWorkflow](module14_completablefuture/P20_CompleteAsyncWorkflow.java)

### module15_forkjoin — ForkJoinPool and work stealing

Advanced · 12 programs

- [P01_ForkJoinPoolBasic](module15_forkjoin/P01_ForkJoinPoolBasic.java)
- [P02_RecursiveTaskExample](module15_forkjoin/P02_RecursiveTaskExample.java)
- [P03_RecursiveActionExample](module15_forkjoin/P03_RecursiveActionExample.java)
- [P04_DivideAndConquerExample](module15_forkjoin/P04_DivideAndConquerExample.java)
- [P05_WorkStealingConcept](module15_forkjoin/P05_WorkStealingConcept.java)
- [P06_CommonForkJoinPool](module15_forkjoin/P06_CommonForkJoinPool.java)
- [P07_CustomForkJoinPool](module15_forkjoin/P07_CustomForkJoinPool.java)
- [P08_ForkJoinPoolVsFixedThreadPool](module15_forkjoin/P08_ForkJoinPoolVsFixedThreadPool.java)
- [P09_ParallelStreamVsExecutorService](module15_forkjoin/P09_ParallelStreamVsExecutorService.java)
- [P10_ForkJoinPerformanceComparison](module15_forkjoin/P10_ForkJoinPerformanceComparison.java)
- [P11_ParallelSumCalculation](module15_forkjoin/P11_ParallelSumCalculation.java)
- [P12_ForkJoinBlockingProblem](module15_forkjoin/P12_ForkJoinBlockingProblem.java)

### module16_virtualthreads — Virtual threads

Advanced · 20 programs

- [P01_PlatformThreadBasic](module16_virtualthreads/P01_PlatformThreadBasic.java)
- [P02_VirtualThreadBasic](module16_virtualthreads/P02_VirtualThreadBasic.java)
- [P03_ThreadOfVirtualExample](module16_virtualthreads/P03_ThreadOfVirtualExample.java)
- [P04_ThreadStartVirtualThread](module16_virtualthreads/P04_ThreadStartVirtualThread.java)
- [P05_VirtualThreadFactory](module16_virtualthreads/P05_VirtualThreadFactory.java)
- [P06_VirtualThreadExecutorService](module16_virtualthreads/P06_VirtualThreadExecutorService.java)
- [P07_PlatformVsVirtualThreads](module16_virtualthreads/P07_PlatformVsVirtualThreads.java)
- [P08_FixedPoolVsVirtualThreadExecutor](module16_virtualthreads/P08_FixedPoolVsVirtualThreadExecutor.java)
- [P09_ThousandVirtualThreads](module16_virtualthreads/P09_ThousandVirtualThreads.java)
- [P10_BlockingIOWithVirtualThreads](module16_virtualthreads/P10_BlockingIOWithVirtualThreads.java)
- [P11_CPUIntensiveVirtualThreadExample](module16_virtualthreads/P11_CPUIntensiveVirtualThreadExample.java)
- [P12_CarrierThreadConcept](module16_virtualthreads/P12_CarrierThreadConcept.java)
- [P13_VirtualThreadMountUnmountConcept](module16_virtualthreads/P13_VirtualThreadMountUnmountConcept.java)
- [P14_VirtualThreadSemaphore](module16_virtualthreads/P14_VirtualThreadSemaphore.java)
- [P15_DatabaseConnectionLimitSimulation](module16_virtualthreads/P15_DatabaseConnectionLimitSimulation.java)
- [P16_VirtualThreadExceptionHandling](module16_virtualthreads/P16_VirtualThreadExceptionHandling.java)
- [P17_VirtualThreadThreadLocalExample](module16_virtualthreads/P17_VirtualThreadThreadLocalExample.java)
- [P18_VirtualThreadCancellation](module16_virtualthreads/P18_VirtualThreadCancellation.java)
- [P19_VirtualThreadPinningConcept](module16_virtualthreads/P19_VirtualThreadPinningConcept.java)
- [P20_VirtualThreadMicroserviceExample](module16_virtualthreads/P20_VirtualThreadMicroserviceExample.java)

### module17_performance — Performance and monitoring

Advanced · 15 programs

- [P01_SequentialVsParallelBenchmark](module17_performance/P01_SequentialVsParallelBenchmark.java)
- [P02_CPUIntensiveThreadPool](module17_performance/P02_CPUIntensiveThreadPool.java)
- [P03_IOIntensiveThreadPool](module17_performance/P03_IOIntensiveThreadPool.java)
- [P04_ThreadPoolSizingExample](module17_performance/P04_ThreadPoolSizingExample.java)
- [P05_RuntimeAvailableProcessors](module17_performance/P05_RuntimeAvailableProcessors.java)
- [P06_ThreadCreationOverhead](module17_performance/P06_ThreadCreationOverhead.java)
- [P07_QueueSizePerformanceImpact](module17_performance/P07_QueueSizePerformanceImpact.java)
- [P08_ThreadPoolMonitoring](module17_performance/P08_ThreadPoolMonitoring.java)
- [P09_ActiveThreadMonitoring](module17_performance/P09_ActiveThreadMonitoring.java)
- [P10_TaskExecutionTimeMonitoring](module17_performance/P10_TaskExecutionTimeMonitoring.java)
- [P11_ThreadPoolThroughput](module17_performance/P11_ThreadPoolThroughput.java)
- [P12_ThreadPoolSaturationMonitoring](module17_performance/P12_ThreadPoolSaturationMonitoring.java)
- [P13_MemoryConsumptionConcept](module17_performance/P13_MemoryConsumptionConcept.java)
- [P14_PlatformVsVirtualPerformance](module17_performance/P14_PlatformVsVirtualPerformance.java)
- [P15_CompletePerformanceDashboardConsole](module17_performance/P15_CompletePerformanceDashboardConsole.java)

### module18_realtime — Microservice scenarios

Advanced · 21 programs

- [P01_ParallelProductServiceCalls](module18_realtime/P01_ParallelProductServiceCalls.java)
- [P02_ProductInventoryPricingAggregation](module18_realtime/P02_ProductInventoryPricingAggregation.java)
- [P03_ParallelEmailSmsPushNotification](module18_realtime/P03_ParallelEmailSmsPushNotification.java)
- [P04_OrderProcessingExecutor](module18_realtime/P04_OrderProcessingExecutor.java)
- [P05_PaymentProcessingSimulation](module18_realtime/P05_PaymentProcessingSimulation.java)
- [P06_ConcurrentFileProcessing](module18_realtime/P06_ConcurrentFileProcessing.java)
- [P07_BatchEmployeeProcessing](module18_realtime/P07_BatchEmployeeProcessing.java)
- [P08_MultipleDatabaseQuerySimulation](module18_realtime/P08_MultipleDatabaseQuerySimulation.java)
- [P09_ExternalApiTimeoutHandling](module18_realtime/P09_ExternalApiTimeoutHandling.java)
- [P10_ExternalApiFallbackHandling](module18_realtime/P10_ExternalApiFallbackHandling.java)
- [P11_DatabaseConnectionPoolSimulation](module18_realtime/P11_DatabaseConnectionPoolSimulation.java)
- [P12_ThirdPartyApiConcurrencyLimit](module18_realtime/P12_ThirdPartyApiConcurrencyLimit.java)
- [P13_MultipleExecutorBulkheadPattern](module18_realtime/P13_MultipleExecutorBulkheadPattern.java)
- [P14_SlowDownstreamServiceHandling](module18_realtime/P14_SlowDownstreamServiceHandling.java)
- [P15_GracefulApplicationShutdown](module18_realtime/P15_GracefulApplicationShutdown.java)
- [P16_ThreadPoolOverloadProtection](module18_realtime/P16_ThreadPoolOverloadProtection.java)
- [P17_AsynchronousAuditLogging](module18_realtime/P17_AsynchronousAuditLogging.java)
- [P18_RetryWithBackoffExample](module18_realtime/P18_RetryWithBackoffExample.java)
- [P19_ThreadLocalContextPropagation](module18_realtime/P19_ThreadLocalContextPropagation.java)
- [P20_VirtualThreadBasedMicroservice](module18_realtime/P20_VirtualThreadBasedMicroservice.java)
- [P21_CompleteProductAggregationWorkflow](module18_realtime/P21_CompleteProductAggregationWorkflow.java)

### module19_productionissues — Production problems and solutions

Advanced · 20 programs

- [P01_UnboundedQueueMemoryProblem](module19_productionissues/P01_UnboundedQueueMemoryProblem.java)
- [P02_UnboundedQueueSolution](module19_productionissues/P02_UnboundedQueueSolution.java)
- [P03_TooManyPlatformThreadsProblem](module19_productionissues/P03_TooManyPlatformThreadsProblem.java)
- [P04_TooManyPlatformThreadsSolution](module19_productionissues/P04_TooManyPlatformThreadsSolution.java)
- [P05_FutureGetIndefiniteWaitProblem](module19_productionissues/P05_FutureGetIndefiniteWaitProblem.java)
- [P06_FutureTimeoutSolution](module19_productionissues/P06_FutureTimeoutSolution.java)
- [P07_MissingShutdownProblem](module19_productionissues/P07_MissingShutdownProblem.java)
- [P08_GracefulShutdownSolution](module19_productionissues/P08_GracefulShutdownSolution.java)
- [P09_ThreadPoolStarvationProblem](module19_productionissues/P09_ThreadPoolStarvationProblem.java)
- [P10_ThreadPoolStarvationSolution](module19_productionissues/P10_ThreadPoolStarvationSolution.java)
- [P11_SilentTaskExceptionProblem](module19_productionissues/P11_SilentTaskExceptionProblem.java)
- [P12_TaskExceptionHandlingSolution](module19_productionissues/P12_TaskExceptionHandlingSolution.java)
- [P13_SharedExecutorOverloadProblem](module19_productionissues/P13_SharedExecutorOverloadProblem.java)
- [P14_SeparateExecutorBulkheadSolution](module19_productionissues/P14_SeparateExecutorBulkheadSolution.java)
- [P15_DatabaseExhaustionProblem](module19_productionissues/P15_DatabaseExhaustionProblem.java)
- [P16_DatabaseConcurrencyLimitSolution](module19_productionissues/P16_DatabaseConcurrencyLimitSolution.java)
- [P17_ThreadLocalDataLeakProblem](module19_productionissues/P17_ThreadLocalDataLeakProblem.java)
- [P18_ThreadLocalCleanupSolution](module19_productionissues/P18_ThreadLocalCleanupSolution.java)
- [P19_TaskRejectionProblem](module19_productionissues/P19_TaskRejectionProblem.java)
- [P20_BackpressureSolution](module19_productionissues/P20_BackpressureSolution.java)

### module20_interview — Interview coding exercises

Advanced · 20 programs

- [P01_PrintNumbersUsingExecutorService](module20_interview/P01_PrintNumbersUsingExecutorService.java)
- [P02_Execute100TasksUsing5Threads](module20_interview/P02_Execute100TasksUsing5Threads.java)
- [P03_FindSumUsingCallable](module20_interview/P03_FindSumUsingCallable.java)
- [P04_FindMaximumUsingMultipleThreads](module20_interview/P04_FindMaximumUsingMultipleThreads.java)
- [P05_ParallelListProcessing](module20_interview/P05_ParallelListProcessing.java)
- [P06_CollectResultsFromMultipleTasks](module20_interview/P06_CollectResultsFromMultipleTasks.java)
- [P07_FirstCompletedTaskResult](module20_interview/P07_FirstCompletedTaskResult.java)
- [P08_FirstSuccessfulTaskResult](module20_interview/P08_FirstSuccessfulTaskResult.java)
- [P09_CancelLongRunningTask](module20_interview/P09_CancelLongRunningTask.java)
- [P10_ExecuteTaskWithTimeout](module20_interview/P10_ExecuteTaskWithTimeout.java)
- [P11_ProducerConsumerUsingExecutor](module20_interview/P11_ProducerConsumerUsingExecutor.java)
- [P12_OddEvenNumberUsingThreads](module20_interview/P12_OddEvenNumberUsingThreads.java)
- [P13_ThreadSafeCounter](module20_interview/P13_ThreadSafeCounter.java)
- [P14_CustomThreadPoolImplementation](module20_interview/P14_CustomThreadPoolImplementation.java)
- [P15_ThreadPoolRejectionScenario](module20_interview/P15_ThreadPoolRejectionScenario.java)
- [P16_ExecuteDependentTasks](module20_interview/P16_ExecuteDependentTasks.java)
- [P17_ExecuteIndependentTasks](module20_interview/P17_ExecuteIndependentTasks.java)
- [P18_ParallelApiAggregation](module20_interview/P18_ParallelApiAggregation.java)
- [P19_DetectThreadStarvation](module20_interview/P19_DetectThreadStarvation.java)
- [P20_VirtualThreadConcurrencyLimit](module20_interview/P20_VirtualThreadConcurrencyLimit.java)

## Validation

The project Maven wrapper compiled the source tree with release 21 on Oracle JDK 21.0.12.1. All 296 main classes were launched as separate JVM processes with a 15-second per-program timeout. The sample logs in each class come from a local run and may be abbreviated. These checks exercise the finite teaching workloads. They do not establish performance under production load.
