package com;

import com.interpreter.InterpreterException;
import com.parser.ParseException;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static com.ProgramRunner.run;
import static org.junit.jupiter.api.Assertions.*;

/**
 * One test per fixed defect, named after its issue so a failure says what regressed.
 */
public class InterpreterRegressionTest {

  /**
   * Too few arguments left the parameter unbound, so the body resolved it to the
   * global of the same name and returned 100 instead of failing.
   */
  @Test
  void test_issue2_tooFewArguments_throws() {
    assertThrows(InterpreterException.class,
        () -> run("""
            b = 100
            fun f(a, b) { return b }
            r = f(1)
            """));
  }

  /** Too many arguments indexed past the parameter list: IndexOutOfBoundsException. */
  @Test
  void test_issue13_tooManyArguments_throws() {
    assertThrows(InterpreterException.class,
        () -> run("""
            fun f(a) { return a }
            r = f(1, 2)
            """));
  }

  @Test
  void test_issue15_functionWithoutReturn_yieldsZero() {
    Map<String, Object> variables = run("""
                fun v(a) { a = 1 }
                x = v(0)
            """);
    assertEquals(0, variables.get("x"));
  }

  @Test
  void test_issue15_functionWithoutReturn_usableInExpressions() {
    Map<String, Object> variables =run("""
                fun v(a) { a = 1 }
                x = v(0) + 1
                y = v(0) == 0
                z = v(0) == 1
            """);
    assertEquals(1, variables.get("x"));
    assertEquals(1, variables.get("y"));
    assertEquals(0, variables.get("z"));
  }

  @Test
  void test_issue16_functionWithoutReturn_usableInExpressions() {
    Map<String, Object> variables =run("""
                fun f(n) { return 1, n = 99, return 3 }
                r = f(0)
            """);
    assertEquals(1, variables.get("r"));
  }

  @Test
  void test_issue17_topLevelReturn_throws() {
    assertThrows(ParseException.class,
            () -> run("""
            return 5
            """));
  }

  @Test
  void test_issue17_returnInTopLevelLoop_throws() {
    assertThrows(ParseException.class,
            () -> run("""
            while 1 > 0 do return 5
            """));
  }

  @Test
  void test_issue17_returnInLoopInsideFunction_works() {
    Map<String, Object> variables =run("""
                fun f(n) { while 1 > 0 do return n }
                x = f(3)
            """);
    assertEquals(3, variables.get("x"));
  }


}
