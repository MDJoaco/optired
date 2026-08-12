#!/bin/sh

clang -c src/main.c -o build/main.o
clang -c src/util.c -o build/util.o

clang build/main.o build/util.o -o build/data