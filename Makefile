JAVAC ?= javac
JAVA ?= java
OUT ?= out
SRC := $(wildcard src/*.java)
SAMPLES := samples/source.txt samples/variables.txt samples/grammar.txt

.PHONY: build run run-sample clean

build: $(SRC)
	mkdir -p $(OUT)
	$(JAVAC) -d $(OUT) $(SRC)

run: build
	$(JAVA) -cp $(OUT) Compiler $(ARGS)

run-sample: ARGS="$(SAMPLES)"
run-sample: run

clean:
	rm -rf $(OUT)
