package testcases;

import java.util.Map;

/**
 * One row of the STUDENT_DATA sheet as a Java object.
 *
 * <p>A record gives named fields ({@code student.email()}) instead of column numbers
 * ({@code getCellData(i, 2)}), so the test says what it means and the compiler catches typos.
 *
 * @param rowNumber the Excel row (0-based) the data came from, used to write the result back
 */
public record Student(int rowNumber, String firstName, String lastName, String email,
                      String mobile, String address, String gender) {

    /** Builds a student from a {@code header -> value} map read by {@code ExcelUtils.getRowData}. */
    public static Student fromRow(int rowNumber, Map<String, String> row) {
        return new Student(rowNumber,
                row.getOrDefault("firstName", ""),
                row.getOrDefault("lastName", ""),
                row.getOrDefault("email", ""),
                row.getOrDefault("mobile", ""),
                row.getOrDefault("address", ""),
                row.getOrDefault("gender", ""));
    }

    public String fullName() {
        return firstName + " " + lastName;
    }

    /** Shown by TestNG and in reports, so a failing row is easy to find in the sheet. */
    @Override
    public String toString() {
        return "row " + (rowNumber + 1) + ": " + fullName();
    }
}
