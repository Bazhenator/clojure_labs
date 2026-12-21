@echo off
cd /d "%~dp0"
set CP=src;test;lib\clojure-1.12.0.jar;lib\spec.alpha-0.5.238.jar;lib\core.specs.alpha-0.4.74.jar
set J=java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp "%CP%" clojure.main
%J%
