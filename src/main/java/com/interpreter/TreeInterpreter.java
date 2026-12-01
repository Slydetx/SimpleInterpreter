package com.interpreter;

import com.interpreterNodes.*;

import java.util.*;

/**
 * Evaluates an Abstract Syntax Tree by recursively visiting each node via
 * evaluate().<br>
 * Runtime state (variables, functions, call stack) is managed by
 * InterpreterMemory.
 */
public class TreeInterpreter {

  public InterpreterMemory memory = new InterpreterMemory();

  /**
   * Evaluates a single AST node and returns its result.
   * Side-effect statements return null.
   * Value-producing nodes return an Integer.
   */
  public Object evaluate(InterpreterNode root) {

    switch (root) {
      case FunctionCallNode node -> {
        return evaluateFunctionCall(node);
      }
      case FunctionNode node -> {
        return evaluateFunction(node);
      }
      case WhileNode node -> {
        return evaluateWhile(node);
      }
      case IfNode node -> {
        return evaluateIf(node);
      }
      case AssignNode node -> {
        return evaluateAssign(node);
      }
      case BinaryOpNode node -> {
        return evaluateBinOp(node);
      }
      case ValueNode node -> {
        return evaluateValue(node);
      }
      case VariableNode node -> {
        return evaluateVariable(node);
      }
      default -> throw new InterpreterException("Unknown node type");
    }
  }

  /**
   * Resolves the function, evaluates arguments, pushes a stack frame, and
   * executes the body.
   */
  private Object evaluateFunctionCall(FunctionCallNode node) {

    FunctionNode functionNode = memory.getFunction(node.name);

    Map<String, Object> parametersToArguments = evaluatesArguments(functionNode, node);

    memory.pushStackFrame(parametersToArguments);
    Object evaluatedFunctionResult = executeFunction(functionNode);
    memory.popStackFrame();

    return evaluatedFunctionResult;
  }

  /** Evaluates each argument expression and maps it to its corresponding parameter name. */
  private Map<String, Object> evaluatesArguments(FunctionNode functionNode, FunctionCallNode callNode) {
    Map<String, Object> parametersToArguments = new HashMap<>();

    if (functionNode.parameters.size() != callNode.arguments.size()) {
      throw new InterpreterException("Invalid amount of arguments: Expected "
          + functionNode.parameters.size() + " but got " + callNode.arguments.size());
    }

    for (int i = 0; i < callNode.arguments.size(); i++) {
      VariableNode parameter = functionNode.parameters.get(i);
      InterpreterNode argument = callNode.arguments.get(i);

      parametersToArguments.put(parameter.getVariableName(), evaluate(argument));
    }

    return parametersToArguments;
  }

  /**
   * Executes the function body statement by statement.
   *
   * <p>Statements signal a {@code return} through their evaluated value: a
   * {@code null} result means the statement was a pure side effect (an
   * assignment, a nested definition, a loop that ran to completion), while a
   * non-null result means a {@code return} was reached. The first non-null
   * result therefore ends the body and becomes the function's value.
   *
   * <p>Assumes the caller has already pushed the stack frame for this call and
   * is responsible for popping it.
   *
   * @return the returned value, or {@code 0} if the body never returns
   */
  private Object executeFunction(FunctionNode functionNode) {

    for (InterpreterNode statement : functionNode.body) {
      Object statementResult = evaluate(statement);

      if (statementResult != null) {
        return statementResult;
      }
    }

    return 0;
  }

  /** Registers a function definition in memory. */
  private Object evaluateFunction(FunctionNode node) {
    memory.defineFunction(node);
    return null;
  }

  /**
   * Evaluates the condition and executes the appropriate branch, returning its
   * result.
   */
  private Object evaluateWhile(WhileNode node) {

    while (isTrue(evaluate(node.condition))) {
      for (InterpreterNode statement : node.body) {

        Object evaluatedStatement = evaluate(statement);

        // If the statementResult is null then it's a side effect statement
        // If not, then we return statement occurred

        if (evaluatedStatement != null) {
          return evaluatedStatement;
        }
      }
    }
    return null;
  }

  /**
   * Evaluates the condition and executes the appropriate branch, returning its
   * result.
   */
  private Object evaluateIf(IfNode node) {
    boolean isConditionTrue = isTrue(evaluate(node.condition));

    if (isConditionTrue) {
      return evaluate(node.thenExpression);
    } else {
      return evaluate(node.elseExpression);
    }

  }

  /** Evaluates the right-hand side and stores the result in memory. */
  private Void evaluateAssign(AssignNode node) {
    memory.setVariable(node.variable.getVariableName(), evaluate(node.variableValue));
    return null;
  }

  /** Evaluates both operands and applies the binary operator. */
  private int evaluateBinOp(BinaryOpNode node) {

    switch (node.operator) {
      case Operator.MULT -> {
        return (Integer) evaluate(node.left) * (Integer) evaluate(node.right);
      }

      case Operator.DIV -> {

        Integer divisor = (Integer) evaluate(node.right);

        if (divisor == 0) {
          throw new InterpreterException("Division by zero");
        }
        return (Integer) evaluate(node.left) / (Integer) evaluate(node.right);
      }

      case Operator.PLUS -> {
        return (Integer) evaluate(node.left) + (Integer) evaluate(node.right);
      }

      case Operator.MINUS -> {
        return (Integer) evaluate(node.left) - (Integer) evaluate(node.right);
      }

      case Operator.GT -> {
        boolean greaterThan = (Integer) evaluate(node.left) > (Integer) evaluate(node.right);
        return greaterThan ? 1 : 0;
      }

      case Operator.LT -> {
        boolean lessThan = (Integer) evaluate(node.left) < (Integer) evaluate(node.right);
        return lessThan ? 1 : 0;
      }

      case Operator.EQ -> {
        boolean equal = Objects.equals(evaluate(node.left), evaluate(node.right));
        return equal ? 1 : 0;
      }

      case Operator.LT_EQ -> {
        boolean lessThanEqual = (Integer) evaluate(node.left) <= (Integer) evaluate(node.right);
        return lessThanEqual ? 1 : 0;
      }

      case Operator.GT_EQ -> {
        boolean lessThanEqual = (Integer) evaluate(node.left) >= (Integer) evaluate(node.right);
        return lessThanEqual ? 1 : 0;
      }

      case Operator.NOT_EQ -> {
        boolean notEqual = !Objects.equals(evaluate(node.left), evaluate(node.right));
        return notEqual ? 1 : 0;
      }

      default -> throw new InterpreterException("Unknown operator");
    }
  }

  /** Returns the integer value stored in the node. */
  private Integer evaluateValue(ValueNode node) {
    return node.value;
  }

  /** Looks up the variable value in memory. */
  private Object evaluateVariable(VariableNode node) {

    String variableName = node.getVariableName();

    return memory.getVariableValue(variableName);
  }

  private boolean isTrue(Object value) {
    return ((int) value) != 0;
  }
}
