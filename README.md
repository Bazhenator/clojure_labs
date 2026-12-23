# Functional Programming Labs in Clojure

Solutions to the lab assignments of the course *Functional Aspects of Data Processing*.

## Labs

| # | Topic | Code | Tests |
|---|---|---|---|
| 1 | Mini λ-calculus interpreter: free variables, naive and capture-avoiding substitution | `src/labs/task1.clj` | `test/labs/task1_test.clj` |
| 2 | Generating strings with no equal adjacent characters (tail recursion and higher-order functions); infix expression → S-expression → `eval` | `src/labs/task2.clj` | `test/labs/task2_test.clj` |
| 3 | Numerical integration with the trapezoidal rule: naive, memoized and lazy-sequence versions | `src/labs/task3.clj` | `test/labs/task3_test.clj` |

## Results

**Lab 1.** Terms are vectors `[:var x]`, `[:lambda x body]`, `[:app f x]`. Implemented `free-vars`, `naive-substitute` and, as a bonus, capture-avoiding `substitute` with α-renaming: `(λy.x)[x := y]` gives `λy1.y` instead of the captured `λy.y`.

**Lab 2.** All strings without equal adjacent characters, generated twice: with `loop`/`recur` only (depth-first traversal with an explicit stack) and with higher-order functions (`reduce` + `mapcat`). An infix list like `(1 + 4 * 3 - 5 / 2)` is folded by precedence into `(- (+ 1 (* 4 3)) (/ 5 2))` and evaluated with `eval` → `21/2`.

**Lab 3.** Trapezoidal rule for F(x) = ∫₀ˣ f(t) dt in three versions: naive, memoized sums at grid nodes, and a lazy infinite sequence of partial sums. Off-grid x is handled by adding the remainder trapezoid, so the method stays second order. For 100 calls of F while plotting, `f` is called 101 200 times naively vs about 2 200 times with memoization or laziness.

## Running labs 1–3

Only Java is required: Clojure is bundled in `lib/`.

```sh
sh run.sh task1   # demo of lab 1
sh run.sh task2   # demo of lab 2
sh run.sh task3   # demo of lab 3
sh run.sh test    # tests of labs 1–3
sh run.sh         # REPL
```

On Windows use `run.bat` instead of `sh run.sh`. With the Clojure CLI installed you can also run `clojure -M -m labs.task1`.

Lecture notes for labs 1–2 (in Russian): [`docs/notes-labs-1-2.md`](docs/notes-labs-1-2.md).
