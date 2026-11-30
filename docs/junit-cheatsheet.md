# JUnit 5 Cheat Sheet

Syntax reference only. The examples below are about a made-up `Calculator`
class on purpose, so you still have to decide what to test in your own area.

## A plain test

```java
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Test
@DisplayName("adds two positive numbers")
void addsPositiveNumbers() {
    assertEquals(5, Calculator.add(2, 3));
}
```

The third argument of any assertion is an optional message shown when the test
fails. Use it to say what the assertion was proving:

```java
assertEquals(5, Calculator.add(2, 3), "2 + 3 must be 5");
```

## Common assertions

| Assertion | Use |
| --- | --- |
| `assertEquals(expected, actual)` | a value must equal something |
| `assertTrue(condition)` / `assertFalse(condition)` | a boolean result |
| `assertNull(x)` / `assertNotNull(x)` | presence of a value |
| `assertThrows(Type.class, () -> ...)` | the call must throw |
| `assertDoesNotThrow(() -> ...)` | the call must not throw |

Note the argument order: **expected first, actual second**. Getting it backwards
does not fail the test but makes the failure message misleading.

## Shared setup

A method annotated `@BeforeEach` runs before every single test, so each test
starts from a clean state:

```java
private Calculator calculator;

@BeforeEach
void setUp() {
    calculator = new Calculator();
}
```

## Parameterized test (required at least once in the project)

Runs the same test body once per row. Each row counts as a separate invocation
in the JUnit report.

```java
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ParameterizedTest(name = "{0} + {1} = {2}")
@CsvSource({
        "1, 1, 2",
        "2, 3, 5",
        "0, 0, 0"
})
void addsNumbers(int a, int b, int expected) {
    assertEquals(expected, Calculator.add(a, b));
}
```

Other sources you may find useful:

```java
@ParameterizedTest
@ValueSource(strings = {"", " ", "abc"})
void rejectsBadInput(String input) { ... }

@ParameterizedTest
@NullSource
void handlesNull(String input) { ... }
```

A `@CsvSource` row maps to the method parameters in order, and JUnit converts
the text for you - including `String` to `int`, `double`, `boolean` and enum
constants.

## Exception assertion (required at least once in the project)

```java
import static org.junit.jupiter.api.Assertions.assertThrows;

@Test
void divisionByZeroThrows() {
    ArithmeticException thrown = assertThrows(
            ArithmeticException.class,
            () -> Calculator.divide(1, 0));

    assertTrue(thrown.getMessage().contains("zero"));
}
```

`assertThrows` returns the exception, so you can go on to check its message.

Test the opposite too. A method that threw for every input would still pass the
test above, so add one that proves it stays silent for valid input:

```java
@Test
void validDivisionDoesNotThrow() {
    assertDoesNotThrow(() -> Calculator.divide(6, 2));
}
```

## Grouping and naming

```java
@Nested
@DisplayName("Division")
class Division {
    // related tests go here
}
```

`@DisplayName` sets the text shown in the JUnit panel. Write it as a sentence
about the behaviour, not the method name.

```java
@Tag("regression")   // marks a test so it can be filtered later
```

## How to run

- **Eclipse:** right-click the project > Run As > JUnit Test
- **Coverage:** right-click the project > Coverage As > JUnit Test
- **Terminal:** `mvn test`, then open `target/site/jacoco/index.html`

## Two habits worth keeping

**Assert the state, not only the return value.** A method can return the right
answer and still leave the system wrong. If the operation changes something,
check that it changed - and that a rejected operation changed nothing.

**Write down why you chose each input.** One line of comment is enough. You
will be asked this in the presentation, and reconstructing your reasoning two
days later is harder than it sounds.
