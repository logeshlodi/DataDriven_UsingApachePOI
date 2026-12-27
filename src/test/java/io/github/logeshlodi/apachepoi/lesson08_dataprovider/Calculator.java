package io.github.logeshlodi.apachepoi.lesson08_dataprovider;

/** A tiny class under test, so lesson 8 can focus on feeding tests from Excel. */
public final class Calculator {

    private Calculator() {
    }

    public static long calculate(long firstOperand, long secondOperand, String operation) {
        return switch (operation.trim().toLowerCase()) {
            case "add" -> firstOperand + secondOperand;
            case "subtract" -> firstOperand - secondOperand;
            case "multiply" -> firstOperand * secondOperand;
            case "divide" -> firstOperand / secondOperand;
            default -> throw new IllegalArgumentException("Unknown operation: " + operation);
        };
    }
}
