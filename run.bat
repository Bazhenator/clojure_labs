@echo off
cd /d "%~dp0"
set CP=src;test;lib\clojure-1.12.0.jar;lib\spec.alpha-0.5.238.jar;lib\core.specs.alpha-0.4.74.jar
set J=java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "%CP%" clojure.main
if "%1"=="task1" (%J% -m labs.task1 & goto :eof)
if "%1"=="task2" (%J% -m labs.task2 & goto :eof)
if "%1"=="task3" (%J% -m labs.task3 & goto :eof)
if "%1"=="task4" (%J% -m labs.task4 & goto :eof)
if "%1"=="task5" (%J% -m labs.task5 & goto :eof)
if "%1"=="test" (%J% -e "(require 'labs.task1-test 'labs.task2-test 'labs.task3-test) (clojure.test/run-tests 'labs.task1-test 'labs.task2-test 'labs.task3-test)" & goto :eof)
%J%
