package lesson08_dataprovider;

/** A tiny class under test, so lesson 8 can focus on feeding tests from Excel. */
public final class Calculator {

    private Calculator() {
    }

    public static long calculate(long a, long b, String operation) {
        return switch (operation.trim().toLowerCase()) {
            case "add" -> a + b;
            case "subtract" -> a - b;
            case "multiply" -> a * b;
            case "divide" -> a / b;
            default -> throw new IllegalArgumentException("Unknown operation: " + operation);
        };
    }
}
