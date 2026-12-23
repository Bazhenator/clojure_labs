#!/bin/sh
#   ./run.sh task1   — демо задачи 1
#   ./run.sh test    — all tests
#   ./run.sh repl    — REPL
cd "$(dirname "$0")"
CP="src:test:lib/clojure-1.12.0.jar:lib/spec.alpha-0.5.238.jar:lib/core.specs.alpha-0.4.74.jar"
case "$1" in
  task1) java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$CP" clojure.main -m labs.task1 ;;
  task2) java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$CP" clojure.main -m labs.task2 ;;
  task3) java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$CP" clojure.main -m labs.task3 ;;
  task4) java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$CP" clojure.main -m labs.task4 ;;
  task5) java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$CP" clojure.main -m labs.task5 ;;
  test)  java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$CP" clojure.main -e "(require 'labs.task1-test 'labs.task2-test 'labs.task3-test) (let [r (clojure.test/run-tests 'labs.task1-test 'labs.task2-test 'labs.task3-test)] (System/exit (if (zero? (+ (:fail r) (:error r))) 0 1)))" ;;
  *)     java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$CP" clojure.main ;;
esac
