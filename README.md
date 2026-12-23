# Functional Programming Labs in Clojure

Solutions to the lab assignments of the course *Functional Aspects of Data Processing*.

## Labs

| # | Topic | Code | Tests |
|---|---|---|---|
| 1 | Mini λ-calculus interpreter: free variables, naive and capture-avoiding substitution | `src/labs/task1.clj` | `test/labs/task1_test.clj` |
| 2 | Generating strings with no equal adjacent characters (tail recursion and higher-order functions); infix expression → S-expression → `eval` | `src/labs/task2.clj` | `test/labs/task2_test.clj` |
| 3 | Numerical integration with the trapezoidal rule: naive, memoized and lazy-sequence versions | `src/labs/task3.clj` | `test/labs/task3_test.clj` |
| 4 | Infix arithmetic expressions: evaluation with variables via `eval` and an `infix` macro | `src/labs/task4.clj` | demo in `-main` |
| 5 | Parallel `filter` with `future` and its lazy variant | `src/labs/task5.clj` | demo in `-main` |
| 6 | Concurrent flight booking with STM (`ref`, `dosync`, `alter`, `commute`) and property-based tests | `task6-flight-booking/` | `task6-flight-booking/test/` |

## Results

**Lab 1.** Terms are vectors `[:var x]`, `[:lambda x body]`, `[:app f x]`. Implemented `free-vars`, `naive-substitute` and, as a bonus, capture-avoiding `substitute` with α-renaming: `(λy.x)[x := y]` gives `λy1.y` instead of the captured `λy.y`.

**Lab 2.** All strings without equal adjacent characters, generated twice: with `loop`/`recur` only (depth-first traversal with an explicit stack) and with higher-order functions (`reduce` + `mapcat`). An infix list like `(1 + 4 * 3 - 5 / 2)` is folded by precedence into `(- (+ 1 (* 4 3)) (/ 5 2))` and evaluated with `eval` → `21/2`.

**Lab 3.** Trapezoidal rule for F(x) = ∫₀ˣ f(t) dt in three versions: naive, memoized sums at grid nodes, and a lazy infinite sequence of partial sums. Off-grid x is handled by adding the remainder trapezoid, so the method stays second order. For 100 calls of F while plotting, `f` is called 101 200 times naively vs about 2 200 times with memoization or laziness.

**Lab 4.** One shared function `infix->prefix` converts infix lists to prefix forms. 4a wraps the form in a `let` built from the `bindings` map and evaluates it with `eval`, reporting missing variables. 4b is the `infix` macro that expands to the same form at compile time and works with local variables: `(macroexpand-1 '(infix (x + 4 * y - 5 / 2)))` → `(- (+ x (* 4 y)) (/ 5 2))`.

**Lab 5.** `parallel-filter` splits the input into blocks with `take`/`drop` and filters each block in its own `future`; `lazy-parallel-filter` keeps a bounded window of futures (one per CPU core) and works on infinite sequences. With a slow predicate (5 ms per element) on 4 cores: 2066 ms → 134 ms for 400 elements, and 1027 ms → 258 ms for the first 100 matches of `(range)`.

**Lab 6.** Group flight booking on Clojure STM: one `ref` per segment, the snapshot, Dijkstra search and ticket decrement run in a single `dosync`. A `commute`-based variant relies on the ref validator and explicit retries. Both pass the same property-based tests (100 random series each) for result/request correspondence, route validity and per-segment ticket conservation; experiments compare attempts and retries of `alter` vs `commute` under different load.

## Running labs 1–5

Only Java is required: Clojure is bundled in `lib/`.

```sh
sh run.sh task1   # demo of lab 1
sh run.sh task2   # demo of lab 2
sh run.sh task3   # demo of lab 3
sh run.sh task4   # demo of lab 4
sh run.sh task5   # demo of lab 5
sh run.sh test    # tests of labs 1–3
sh run.sh         # REPL
```

On Windows use `run.bat` instead of `sh run.sh`. With the Clojure CLI installed you can also run `clojure -M -m labs.task1`.

Lecture notes for labs 1–2 (in Russian): [`docs/notes-labs-1-2.md`](docs/notes-labs-1-2.md).

## Running lab 6

Requires the Clojure CLI (on macOS: `brew install clojure/tools/clojure`).

```sh
cd task6-flight-booking
clojure -M:test              # all tests (15 tests, 5 of them property-based with 100 series each)
clojure -M:test a            # only part A (also b, c, or several: a c)
clojure -M -m booking.core   # experiments: alter vs commute
```
