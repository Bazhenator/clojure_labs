# Functional Programming Labs in Clojure

Solutions to the lab assignments of the course *Functional Aspects of Data Processing*.

## Labs

| # | Topic | Code | Tests |
|---|---|---|---|
| 1 | Mini λ-calculus interpreter: free variables, naive and capture-avoiding substitution | `src/labs/task1.clj` | `test/labs/task1_test.clj` |

## Results

**Lab 1.** Terms are vectors `[:var x]`, `[:lambda x body]`, `[:app f x]`. Implemented `free-vars`, `naive-substitute` and, as a bonus, capture-avoiding `substitute` with α-renaming: `(λy.x)[x := y]` gives `λy1.y` instead of the captured `λy.y`.

## Running lab 1

Only Java is required: Clojure is bundled in `lib/`.

```sh
sh run.sh task1   # demo of lab 1
sh run.sh test    # tests of lab 1
sh run.sh         # REPL
```

On Windows use `run.bat` instead of `sh run.sh`. With the Clojure CLI installed you can also run `clojure -M -m labs.task1`.
