# Java parallel stream practice

Work through 90 runnable Java programs in `com.example.example.parallelstrem`. Each program supplies its own example input and prints its result. Start by predicting the output, run the class, and distinguish guaranteed results from details that the runtime may change. The [interactive guide](parallel_stream_vs_spliterator.html) illustrates splitting and worker scheduling.

## Run a lesson

Use JDK 21 and the repository's existing Maven wrapper. From the project root in PowerShell:

```powershell
.\mvnw.cmd -B compile
$package = 'com.example.example.parallelstrem'
java -cp target/classes "$package.ParallelStream01CollectionFactoryDemo"
```

Replace the class name with any entry in the index. In an IDE, import the Maven project, select JDK 21 and run that class's main method. The examples use core Java. PracticeEmployee supplies immutable sample data and StreamTiming implements the common measurement procedure.

## Sequential and parallel evaluation

A stream describes a source, intermediate operations and a terminal operation. A sequential traversal usually evaluates independent inputs on the calling thread. A parallel pipeline permits multiple partitions to progress concurrently. For example, squares of [1, 2, 3, 4] can be calculated independently. An ordered toList still returns [1, 4, 9, 16] even when a worker computes 16 first.

| Question | Sequential stream | Parallel stream |
|---|---|---|
| How do I start? | collection.stream() | collection.parallelStream() or stream.parallel() |
| When is a pipeline evaluated? | A terminal operation requests a result | Same lazy model |
| How is a sum formed? | Accumulate over the traversal | Compute partial sums and combine them |
| What extra costs apply? | One traversal and pipeline stages | Splitting, scheduling, merging and sometimes coordination |
| What kind of work fits? | Small input, cheap operations, strict sequencing | Independent CPU work on a source that splits well |

## Splitting and scheduling

A Spliterator is a cursor with partitioning support. The returned cursor from a successful trySplit owns part of the previously remaining input. A parallel stream is a higher-level computation that can schedule those parts. You can use a Spliterator entirely on one thread, as lessons 37–39 do.

```text
ordered source [1,2,3,4]
         |
    spliterator.trySplit()
      /              \
prefix [1,2]       suffix [3,4]       <- disjoint traversal regions
      |              |
 local sum 3      local sum 7
       \            /
        combine -> 10
```

In OpenJDK, parallel evaluation commonly builds fork/join tasks. A worker can fork a partition and compute another locally. Available workers can steal outstanding tasks from other workers' deques. Splitting, scheduling and evaluation overlap; different terminals use different strategies.

```text
caller evaluates terminal operation
                |
          root computation
           /          \
    worker A deque    worker B deque
        |                 |
   compute local     steal ready work
        \                 /
        merge results if required
```

The calling thread can participate. Pool parallelism is a target, not a promise about participants. Submitting a terminal operation inside a custom ForkJoinPool is an implementation-specific technique. Use executor tasks when your design requires an explicit scheduling contract. Never close the common pool. The exercises close privately owned pools after their tasks complete.

## Roadmap and class index

### Easy

| Program | Practice objective |
|---|---|
| [ParallelStream01CollectionFactoryDemo](ParallelStream01CollectionFactoryDemo.java) | Create a parallel pipeline directly from a collection. A terminal operation requests its elements. |
| [ParallelStream02ParallelModeDemo](ParallelStream02ParallelModeDemo.java) | Switch a numeric stream to parallel execution so independent ranges can contribute subtotals. |
| [ParallelStream03SequentialVsParallelDemo](ParallelStream03SequentialVsParallelDemo.java) | Compare the same associative sum in both modes. Partitions can be added in different groupings. |
| [ParallelStream04IsParallelDemo](ParallelStream04IsParallelDemo.java) | Inspect the pipeline execution mode before using a terminal operation. |
| [ParallelStream05BackToSequentialDemo](ParallelStream05BackToSequentialDemo.java) | Set the whole pipeline to sequential mode before traversal. |
| [ParallelStream06PrintElementsDemo](ParallelStream06PrintElementsDemo.java) | Print each input from the task that visits it. The same word appears twice because the source contains it twice. |
| [ParallelStream07ThreadNamesDemo](ParallelStream07ThreadNamesDemo.java) | Read the thread name inside the action to see who actually visits each value. |
| [ParallelStream08ForEachDemo](ParallelStream08ForEachDemo.java) | Apply a terminal action independently to each even input. |
| [ParallelStream09ForEachOrderedDemo](ParallelStream09ForEachOrderedDemo.java) | Compare free callback order with ordered delivery from the same list. |
| [ParallelStream10EvenAndOddDemo](ParallelStream10EvenAndOddDemo.java) | Filter each number independently and collect both groups in list order. |
| [ParallelStream11SquareNumbersDemo](ParallelStream11SquareNumbersDemo.java) | Map each input to one square without updating the source list. |
| [ParallelStream12UppercaseDemo](ParallelStream12UppercaseDemo.java) | Convert each immutable string independently using a stable locale. |
| [ParallelStream13CountElementsDemo](ParallelStream13CountElementsDemo.java) | Count matching elements by merging partition counts. |
| [ParallelStream14MinimumMaximumDemo](ParallelStream14MinimumMaximumDemo.java) | Compare local candidates to find the smallest and largest values. |
| [ParallelStream15SumAndAverageDemo](ParallelStream15SumAndAverageDemo.java) | Merge partial statistics to obtain sum and average in one pass. |

### Intermediate

| Program | Practice objective |
|---|---|
| [ParallelStream16FilterMapCollectDemo](ParallelStream16FilterMapCollectDemo.java) | Filter qualifying words, transform them and gather partition results into one list. |
| [ParallelStream17ReduceDemo](ParallelStream17ReduceDemo.java) | Multiply local products and merge them using the same operation. |
| [ParallelStream18SortBothWaysDemo](ParallelStream18SortBothWaysDemo.java) | Sort using natural order, then repeat using the reversed comparator. |
| [ParallelStream19DistinctDemo](ParallelStream19DistinctDemo.java) | Keep the first encounter of each equal word in an ordered pipeline. |
| [ParallelStream20SkipAndLimitDemo](ParallelStream20SkipAndLimitDemo.java) | Discard the first element and keep the next three in encounter order. |
| [ParallelStream21FindFirstAndAnyDemo](ParallelStream21FindFirstAndAnyDemo.java) | Search for an even value with either an encounter-order requirement or freedom to return any match. |
| [ParallelStream22MatchPredicatesDemo](ParallelStream22MatchPredicatesDemo.java) | Combine boolean tests and allow the traversal to end once its answer is known. |
| [ParallelStream23JoiningDemo](ParallelStream23JoiningDemo.java) | Combine partition text using a delimiter while preserving list order. |
| [ParallelStream24ListToSetDemo](ParallelStream24ListToSetDemo.java) | Collect unique words into a set. Sort only the displayed copy so output is easy to check. |
| [ParallelStream25ListToMapDemo](ParallelStream25ListToMapDemo.java) | Index each word by itself and resolve duplicate keys with a merge function. |
| [ParallelStream26GroupingByDemo](ParallelStream26GroupingByDemo.java) | Classify words by length and combine the local maps produced by partitions. |
| [ParallelStream27GroupingByConcurrentDemo](ParallelStream27GroupingByConcurrentDemo.java) | Let a concurrent collector accumulate counts by key in a concurrent map. |
| [ParallelStream28PartitioningByDemo](ParallelStream28PartitioningByDemo.java) | Use one parallel pass to form two groups with a boolean classifier. |
| [ParallelStream29FlattenListsDemo](ParallelStream29FlattenListsDemo.java) | Map each inner collection to a stream and flatten the values into one ordered sequence. |
| [ParallelStream30EmployeeProcessingDemo](ParallelStream30EmployeeProcessingDemo.java) | Evaluate salary criteria without changing the employee records. |
| [ParallelStream31EmployeesByDepartmentDemo](ParallelStream31EmployeesByDepartmentDemo.java) | Group records by department and project only employee names downstream. |
| [ParallelStream32HighestPaidPerDepartmentDemo](ParallelStream32HighestPaidPerDepartmentDemo.java) | Compare candidates for each department and keep the best record in that group. |
| [ParallelStream33AverageSalaryByDepartmentDemo](ParallelStream33AverageSalaryByDepartmentDemo.java) | Accumulate a sum and count per department, then divide after merging. |
| [ParallelStream34DuplicateFrequenciesDemo](ParallelStream34DuplicateFrequenciesDemo.java) | Count all occurrences before selecting keys with a count above one. |
| [ParallelStream35PrimitiveStreamsDemo](ParallelStream35PrimitiveStreamsDemo.java) | Use primitive pipelines for integer, long and decimal operations without boxing each element. |

### Advanced

| Program | Practice objective |
|---|---|
| [ParallelStream36SourceSpliteratorDemo](ParallelStream36SourceSpliteratorDemo.java) | Hand the list's traversal object to the parallel stream engine so it can split and process disjoint parts. |
| [ParallelStream37TrySplitDemo](ParallelStream37TrySplitDemo.java) | Split an array cursor and visit both pieces on main to expose the boundary used for parallel traversal. |
| [ParallelStream38TryAdvanceDemo](ParallelStream38TryAdvanceDemo.java) | Drive the element-at-a-time traversal that a source can supply to a stream. |
| [ParallelStream39ForEachRemainingDemo](ParallelStream39ForEachRemainingDemo.java) | Consume one element, then drain the rest of the same cursor in bulk. |
| [ParallelStream40SizeEstimatesDemo](ParallelStream40SizeEstimatesDemo.java) | Compare a sized source with an iterator adapter whose remaining size is unknown. |
| [ParallelStream41CharacteristicsDemo](ParallelStream41CharacteristicsDemo.java) | Read source guarantees from the cursor before choosing a traversal strategy. |
| [ParallelStream42StreamSupportDemo](ParallelStream42StreamSupportDemo.java) | Adapt an iterator-backed source into a parallel stream using the boolean mode argument. |
| [ParallelStream43ForkJoinPoolDemo](ParallelStream43ForkJoinPoolDemo.java) | Observe participants in parallel evaluation and compare them with the common pool target. |
| [ParallelStream44AvailableProcessorsDemo](ParallelStream44AvailableProcessorsDemo.java) | Read the processor count visible to the JVM when considering parallel workloads. |
| [ParallelStream45CommonParallelismDemo](ParallelStream45CommonParallelismDemo.java) | Compare a pool's target parallelism with the number of workers currently created. |
| [ParallelStream46ForkAndJoinDemo](ParallelStream46ForkAndJoinDemo.java) | Implement a divide-and-conquer sum explicitly to see the scheduling pattern behind parallel reduction. |
| [ParallelStream47WorkStealingDemo](ParallelStream47WorkStealingDemo.java) | Expose uneven partitions from one worker so peers can steal available work from its deque. |
| [ParallelStream48CustomForkJoinPoolDemo](ParallelStream48CustomForkJoinPoolDemo.java) | Invoke the terminal operation inside a private fork/join task and observe thread identities. |
| [ParallelStream49ThreadDistributionDemo](ParallelStream49ThreadDistributionDemo.java) | Count elements by the thread that classifies each input in a parallel collector. |
| [ParallelStream50EncounterOrderDemo](ParallelStream50EncounterOrderDemo.java) | Compare preserving list encounter order with allowing any result order. |
| [ParallelStream51StatelessAndStatefulDemo](ParallelStream51StatelessAndStatefulDemo.java) | Map each value using only that value. Then use distinct and sorted, which need information about other inputs. |
| [ParallelStream52LazyEvaluationDemo](ParallelStream52LazyEvaluationDemo.java) | Build a pipeline first and then request its mapped results with a terminal operation. |
| [ParallelStream53ShortCircuitDemo](ParallelStream53ShortCircuitDemo.java) | Count predicate invocations to see how anyMatch can stop after a decisive answer. |
| [ParallelStream54TraversalComparisonDemo](ParallelStream54TraversalComparisonDemo.java) | Traverse the same values using a pull cursor, a splittable traversal and a declarative reduction. |
| [ParallelStream55CustomSpliteratorDemo](ParallelStream55CustomSpliteratorDemo.java) | Implement a half-open integer range that hands a prefix to each split and retains the suffix. |

### Expert

| Program | Practice objective |
|---|---|
| [ParallelStream56UnsafeArrayListDemo](ParallelStream56UnsafeArrayListDemo.java) | Compare concurrent writes to one preallocated ArrayList with a collector that isolates mutable containers. |
| [ParallelStream57CollectWithoutSharedStateDemo](ParallelStream57CollectWithoutSharedStateDemo.java) | Supply fresh partial lists and merge them once workers finish their local additions. |
| [ParallelStream58CheckThenActRaceDemo](ParallelStream58CheckThenActRaceDemo.java) | Compare a compound read-modify-write sequence with one atomic per-key update. |
| [ParallelStream59SharedCounterDemo](ParallelStream59SharedCounterDemo.java) | Compare a raced external counter with local totals combined by a reduction. |
| [ParallelStream60AtomicCounterDemo](ParallelStream60AtomicCounterDemo.java) | Use an atomic increment for a shared count and compare it with the stream's direct count. |
| [ParallelStream61ConcurrentMapDemo](ParallelStream61ConcurrentMapDemo.java) | Use one atomic merge for each word in a concurrent frequency table. |
| [ParallelStream62SynchronizedListDemo](ParallelStream62SynchronizedListDemo.java) | Protect shared appends with one lock and compare append order with an ordered collector. |
| [ParallelStream63WrongReduceIdentityDemo](ParallelStream63WrongReduceIdentityDemo.java) | Show why an initial business offset does not belong in an additive reduction identity. |
| [ParallelStream64IdentityAccumulatorCombinerDemo](ParallelStream64IdentityAccumulatorCombinerDemo.java) | Use an integer identity, a word-to-subtotal accumulator and a combiner for two integer subtotals. |
| [ParallelStream65AssociativityDemo](ParallelStream65AssociativityDemo.java) | Test whether regrouping operands preserves the result before selecting a parallel reducer. |
| [ParallelStream66SubtractionReductionDemo](ParallelStream66SubtractionReductionDemo.java) | Subtracting partition results changes the arithmetic. Preserve the intended left-fold result by summing all deductions first. |
| [ParallelStream67SmallInputTimingDemo](ParallelStream67SmallInputTimingDemo.java) | On a tiny batch, splitting and merging can cost more than summing the elements. |
| [ParallelStream68LargeInputTimingDemo](ParallelStream68LargeInputTimingDemo.java) | A larger batch gives partitions more work, but memory bandwidth can limit the benefit. |
| [ParallelStream69CpuIntensiveTimingDemo](ParallelStream69CpuIntensiveTimingDemo.java) | Primality tests are independent and CPU-bound. Enough work per element can amortize scheduling overhead. |
| [ParallelStream70BlockingIoTimingDemo](ParallelStream70BlockingIoTimingDemo.java) | Simulate blocking reads and compare the elapsed time when waits can overlap. |
| [ParallelStream71ListSplittingTimingDemo](ParallelStream71ListSplittingTimingDemo.java) | Time partitioning the same values down to small leaves; sum leaf sizes to check coverage. Array cursors split index ranges while linked sources may copy batches. |
| [ParallelStream72CommonPoolContentionDemo](ParallelStream72CommonPoolContentionDemo.java) | Start a background CPU batch while the caller runs another parallel pipeline. Submit the background root to either the common pool or a private pool. |
| [ParallelStream73NestedParallelismDemo](ParallelStream73NestedParallelismDemo.java) | Parallelize independent outer groups, then repeat with the inner ranges also parallel to expose extra task management. |
| [ParallelStream74ExceptionHandlingDemo](ParallelStream74ExceptionHandlingDemo.java) | Compare failing the whole terminal operation with converting expected parse errors into per-record outcomes. |
| [ParallelStream75ThreadLocalContextDemo](ParallelStream75ThreadLocalContextDemo.java) | Read a caller's ThreadLocal inside a parallel callback and compare it with explicitly captured immutable context. |
| [ParallelStream76SideEffectsAndInterferenceDemo](ParallelStream76SideEffectsAndInterferenceDemo.java) | Compare a side effect in peek with an explicit output-producing transformation that leaves the source alone. |
| [ParallelStream77OrderedVsUnorderedDemo](ParallelStream77OrderedVsUnorderedDemo.java) | Compare an ordered prefix with any 200 matching values. The count is the same and is the intended result here. |
| [ParallelStream78CoordinationOverheadDemo](ParallelStream78CoordinationOverheadDemo.java) | Trace a cheap per-element calculation through two stateful stages. Maintaining distinctness and order can dominate useful work. |
| [ParallelStream79ExecutorServiceComparisonDemo](ParallelStream79ExecutorServiceComparisonDemo.java) | Compare a data-parallel map with explicit task admission and Future collection on two owned workers. |
| [ParallelStream80CompletableFutureComparisonDemo](ParallelStream80CompletableFutureComparisonDemo.java) | Compute the same list using a parallel map and per-item asynchronous stages. |

### Real-world scenarios

| Program | Practice objective |
|---|---|
| [ParallelStream81EmployeeBatchDemo](ParallelStream81EmployeeBatchDemo.java) | Generate ten thousand immutable records and count eligible employees per department in parallel. |
| [ParallelStream82ProductDiscountsDemo](ParallelStream82ProductDiscountsDemo.java) | Apply each product's independent discount and return new displayed prices in input order. |
| [ParallelStream83CustomerOrdersDemo](ParallelStream83CustomerOrdersDemo.java) | Calculate each line's value, then merge partial totals by customer. |
| [ParallelStream84TransactionAmountsDemo](ParallelStream84TransactionAmountsDemo.java) | Sum signed decimal transaction amounts without rounding partial totals. |
| [ParallelStream85DepartmentSalaryReportDemo](ParallelStream85DepartmentSalaryReportDemo.java) | Gather count, total, average and maximum salary per department in one parallel traversal. |
| [ParallelStream86LogAnalysisDemo](ParallelStream86LogAnalysisDemo.java) | Filter a finite in-memory log snapshot, then aggregate errors by service concurrently. |
| [ParallelStream87WordFrequencyDemo](ParallelStream87WordFrequencyDemo.java) | Tokenize each line independently and merge counts for identical normalized words. |
| [ParallelStream88IndependentCpuTasksDemo](ParallelStream88IndependentCpuTasksDemo.java) | Run four independent prime-count jobs across outer partitions and keep each job's inner loop sequential. |
| [ParallelStream89RestCallSimulationDemo](ParallelStream89RestCallSimulationDemo.java) | Compare overlapping simulated REST waits on stream workers with three dedicated client workers. Both produce the same response checksum. |
| [ParallelStream90ServicePoolContentionDemo](ParallelStream90ServicePoolContentionDemo.java) | Simulate four concurrent service handlers. In the first mode each launches a parallel CPU pipeline; in the second each delegates a sequential pipeline to a two-worker analytics pool. |

## Thread safety and reduction

Use input that stays stable throughout traversal. Prefer pure maps and filters. For a mutable output, supply fresh containers to a collector and let its combiner merge completed partitions. A synchronized shared list can protect individual adds while still introducing lock contention and schedule-dependent order. A concurrent map's separate get and put operations do not form an atomic increment; use merge for that invariant.

A valid parallel reduction requires a neutral identity, associative accumulation and a compatible combiner. Apply fixed fees after summing. For financial values, use a shared currency, exact amounts and an explicit rounding point. For approximate floating-point calculations, account for grouping-dependent rounding.

## Performance and production decisions

- Start with a sequential reference and verify the parallel answer. Use input representative of the operation, including skew and duplicates.
- Separate setup and printing from timing. StreamTiming warms both variants, runs five measured rounds per variant, alternates the order, consumes every result and compares the medians. OS scheduling, JIT, garbage collection and other common-pool users influence results. No fixed speedup follows from these demonstrations.
- Measure the complete operation. Splitting an ArrayList is cheap, but copying data into it may erase that advantage for a one-off job. Cheap arithmetic, ordering, small chunks or a hot grouping key can make parallel execution slower.
- Keep blocking calls away from latency-sensitive shared CPU work. Lesson 89 compares simulated REST waits with a three-worker executor. In a real service, also bound queued requests, connection usage, retries and deadlines.
- Treat per-record failures deliberately. A throwing parallel terminal can leave previously executed side effects visible. Prefer data transformations followed by a controlled delivery step when partial success matters.
- Use an explicit context value for request IDs. Worker-local state does not automatically carry the caller's context. Inspect lesson 90 for a finite Core Java simulation of several simultaneous request handlers.
- For performance decisions use a representative service load test or an appropriate benchmark harness. See [OpenJDK JMH](https://openjdk.org/projects/code-tools/jmh/).

## Interview questions and answers

**1. What does parallelStream() do?**

It requests a parallel execution mode for a collection pipeline. A terminal operation such as sum or collect starts evaluation.

**2. How does parallel() differ?**

It switches an existing stream into parallel mode. This works on generated primitive ranges as well as collection-backed streams.

**3. Does isParallel() tell you how many workers participated?**

It reads a pipeline mode flag. A tiny stream may finish using only the caller.

**4. Can one pipeline have an earlier parallel section and a later sequential section?**

Calling sequential or parallel changes the mode used to evaluate the pipeline. Materialize an intermediate result and start a new stream if you need two separate execution boundaries.

**5. Does parallel evaluation change a list's encounter order?**

An ordered source retains encounter order for operations whose contracts preserve it. Workers can still process its elements out of order.

**6. How do forEach and forEachOrdered differ?**

The former allows any action order. The latter delivers actions in encounter order for an ordered source, potentially adding coordination.

**7. Does unordered() shuffle the input?**

It allows the implementation to ignore encounter order. A particular run may still return elements in their original order.

**8. When can findAny help?**

When any matching candidate satisfies the caller. A partition that finds a match need not establish that every earlier partition lacks one.

**9. How do matching operations treat empty streams?**

anyMatch returns false. allMatch and noneMatch return true because an empty stream contains no counterexample.

**10. What does a Spliterator own?**

A remaining traversal region. tryAdvance visits one element, forEachRemaining drains the rest, and trySplit can transfer a disjoint part.

**11. What happens when trySplit returns null?**

The current cursor declines further splitting. Elements may remain available for sequential traversal.

**12. What does an ordered cursor return when it splits?**

A successful split covers a strict prefix of the remaining encounter sequence. The original cursor retains the suffix.

**13. How are SIZED and SUBSIZED different?**

SIZED promises an exact initial size under the characteristic's conditions. SUBSIZED extends the sizing guarantees to resulting splits.

**14. What does an unknown size look like?**

getExactSizeIfKnown returns -1 without SIZED. estimateSize can return Long.MAX_VALUE for an unknown or effectively unbounded source.

**15. Can Spliterator alone run work on several threads?**

Its methods partition and visit data. An execution engine must schedule the partitions for concurrent processing.

**16. Does the Stream API promise a particular ForkJoinPool?**

The interface offers execution modes but no executor parameter. OpenJDK commonly uses fork/join tasks, and the invoking thread can contribute.

**17. Can a task submitted to a custom ForkJoinPool evaluate a stream there?**

That behavior can be observed on OpenJDK when the terminal operation runs inside the task. Use explicit executor tasks if the API must guarantee the execution boundary.

**18. What is work stealing?**

An available worker can take pending work from another worker's deque. This helps balance unequal task sizes.

**19. Is pool parallelism the same as pool size?**

Parallelism is a target. Pool size counts workers currently created. Neither alone tells how many cores your stream actually used.

**20. Which stream operations need state across elements?**

Sorting needs a global ordering and distinct needs membership information. Both can introduce buffering or extra coordination.

**21. Why can peek have no observable effect before count?**

A sized stream can supply its count without traversing a size-preserving stage. Use an output-producing operation for required business work.

**22. Does short-circuiting mean the predicate runs a fixed number of times?**

A decisive result lets evaluation terminate early. Tasks already in flight can still examine other elements.

**23. Why does a shared ArrayList lose elements?**

Concurrent additions race on internal state such as size. Separate partial lists merged by a collector avoid concurrent ownership of one ArrayList.

**24. Why is ++ unsafe on a shared counter?**

Reading, adding and writing are separate actions. A worker can overwrite another worker's increment. Use a reduction or an atomic update.

**25. Does using a concurrent map make get followed by put atomic?**

Each call has its own concurrency contract. Use merge or compute for a single per-key update.

**26. What does synchronizedList protect?**

Individual list operations use a lock. Appending from many workers serializes those operations and append order depends on lock acquisition.

**27. What is a reduction identity?**

A neutral value when combined with any input. Zero works for addition, one for multiplication. An initial fee belongs outside a sum.

**28. Why must a reducer be associative?**

Different partitions can change parentheses. Addition of ordinary small integers preserves the result; subtraction does not.

**29. Can a parallel reduction preserve order without a commutative operator?**

Yes. String concatenation is associative and order-sensitive. An ordered stream can combine adjacent partitions in encounter order.

**30. What must a three-argument reduce combiner do?**

Combine partial results compatibly with the accumulator and identity. For word lengths, add a word's length to one subtotal and add subtotals together.

**31. Why is a mutable identity dangerous in reduce?**

Multiple partial reductions may start from the same identity object. Use collect with a supplier that creates a fresh container for each partition.

**32. How do groupingBy and groupingByConcurrent differ?**

Ordinary parallel grouping can build and merge partial maps. The concurrent collector permits concurrent accumulation and gives up encounter order within groups.

**33. What if toMap sees two employees with the same key?**

The overload without a merge function throws. Supply a deliberate duplicate policy such as choosing the higher salary with a defined tie breaker.

**34. Why can an ArrayList split more cheaply than a LinkedList?**

Array-backed cursors can divide an index range. A linked cursor can copy elements into temporary batches to enable splitting.

**35. When can increasing collection size fail to help?**

Memory bandwidth, global sorting, skew, boxing or extremely cheap per-element work can dominate. Measure the actual operation on its intended data.

**36. Why can blocking I/O interfere with unrelated requests?**

Several pipelines can share common workers. Workers waiting on a downstream dependency cannot simultaneously execute other ready work.

**37. Do nested streams provide extra processors?**

No. They can create more tasks competing for the same workers and CPU time. Try one parallel level and compare verified results.

**38. Why can ThreadLocal context disappear in a callback?**

A worker owns different thread-local values from the caller. Capture immutable request context and pass it with the data.

**39. What happens if one element throws?**

The terminal operation can propagate failure. Other partitions may already have executed. Convert expected per-record failures to values if partial success is required.

**40. How should you time two pipelines?**

Use identical prepared input, warm both variants, repeat, alternate order and consume and verify the results. Use JMH with JVM forks and suitable warm-up for microbenchmarking.

**41. When should a service use ExecutorService or CompletableFuture?**

Choose an owned executor for admission, task handles and lifecycle. Choose completion stages for dependent asynchronous calls. Parallel streams fit bulk transformations over independent data.

## API references

[Java 21 stream package](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/stream/package-summary.html) · [Spliterator](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Spliterator.html) · [ForkJoinPool](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ForkJoinPool.html)
