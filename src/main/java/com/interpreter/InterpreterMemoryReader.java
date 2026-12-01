package com.interpreter;

import com.interpreterNodes.FunctionNode;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Formats the contents of an {@link InterpreterMemory} to stdout.
 * It reports globals and the function table.
 */
public class InterpreterMemoryReader {

    InterpreterMemory memory;

    public InterpreterMemoryReader(InterpreterMemory memory) {
        this.memory = memory;
    }

    /**
     * Prints every global variable as {@code "name: value"}, one per line, or a
     * single notice line when no globals have been assigned.
     */
    public void printGlobalVariables() {


        if (memory.globalVariablesToValues.isEmpty()) {
            System.out.println("No global variables declared");

        } else {
            for (Map.Entry<String, Object> entry : memory.globalVariablesToValues.entrySet()) {

                String key = entry.getKey();
                Integer value = (Integer) entry.getValue();
                System.out.println(key + ": " + value);
            }
        }
    }

    /**
     * Prints every declared function as {@code "name: body"}.
     * <p>The body is rendered by joining the {@code toString} of each statement
     * node with commas
     */
    public void printFunctions() {

        if (memory.variablesToFunctions.isEmpty()) {
            System.out.println("No functions declared\n");

        } else {
            for (Map.Entry<String, FunctionNode> entry : memory.variablesToFunctions.entrySet()) {

                String functionName = entry.getKey();
                String body = entry.getValue().body
                        .stream()
                        .map(Object::toString)
                        .collect(Collectors.joining(", "));

                System.out.println(functionName + ": " + body);
            }
        }
    }

    /**
     * Prints the whole reportable memory: the global variables, then the
     * declared functions.
     */
    public void printMemory() {
        System.out.println("Variables:");
        printGlobalVariables();
        System.out.println("-----------");
        System.out.println("Functions:");
        printFunctions();
    }
}
