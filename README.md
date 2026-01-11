# Compiler

Course project: a lightweight handwritten scanner and LL(1) parser built around table-driven grammar files. It now ships with a single canonical sample set under `samples/` to demonstrate tokenization and parse table construction.

## Requirements
- Java 11+ JDK

## Layout
- `src/` — compiler sources
- `samples/source.txt` — sample program
- `samples/variables.txt` — non-terminal list (one per line, upper case)
- `samples/grammar.txt` — whitespace-delimited productions; `null` denotes epsilon and `0` is used as a table terminator internally

## Usage
Run directly:
```
javac -d out src/*.java
java -cp out Compiler [sourceFile] [variablesFile] [grammarFile]
```

Or use `make`:
```
make run-sample         # build + run against bundled samples
make run ARGS="<src> <vars> <grammar>"
make clean
```
If no arguments are provided, defaults are the bundled files in `samples/`.
