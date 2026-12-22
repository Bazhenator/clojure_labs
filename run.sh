#!/bin/sh
#   ./run.sh task1   — демо задачи 1
#   ./run.sh test    — all tests
#   ./run.sh repl    — REPL
cd "$(dirname "$0")"
CP="src:test:lib/clojure-1.12.0.jar:lib/spec.alpha-0.5.238.jar:lib/core.specs.alpha-0.4.74.jar"
case "$1" in
  task1) java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$CP" clojure.main -m labs.task1 ;;
  *)     java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "$CP" clojure.main ;;
esac
