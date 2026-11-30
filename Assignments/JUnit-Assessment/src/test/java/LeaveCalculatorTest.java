import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

public class LeaveCalculatorTest {

    private LeaveCalculator calc;

    @BeforeEach
    void setUp() {
        calc = new LeaveCalculator(20);
    }

    // Task 1 & 3: Test remaining leave calculations

    @ParameterizedTest
    @CsvSource({
            "20, 0, 20",
            "20, 5, 15",
            "20, 20, 0",
            "25, 10, 15",
            "30, 12, 18"
    })
    void calculateRemainingLeaveReturnsExpectedValue(
            int annualAllowance,
            int daysTaken,
            int expectedRemaining) {

        LeaveCalculator calculator =
                new LeaveCalculator(annualAllowance);

        int actualRemaining =
                calculator.calculateRemainingLeave(daysTaken);

        assertEquals(expectedRemaining, actualRemaining);
    }

    // Task 2: Test exceptions for invalid leave calculations

    @Test
    void calculateRemainingLeaveThrowsExceptionForNegativeDaysTaken() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calc.calculateRemainingLeave(-1)
        );

        assertEquals(
                "Days taken cannot be negative",
                exception.getMessage()
        );
    }

    @Test
    void calculateRemainingLeaveThrowsExceptionWhenAllowanceIsExceeded() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calc.calculateRemainingLeave(21)
        );

        assertEquals(
                "Leave exceeds annual allowance",
                exception.getMessage()
        );
    }

    // Task 4: Test carry-forward eligibility

    @ParameterizedTest
    @CsvSource({
            "0, false",
            "4, false",
            "5, false",
            "6, true",
            "10, true"
    })
    void isEligibleForCarryForwardReturnsExpectedResult(
            int daysRemaining,
            boolean expectedEligibility) {

        boolean actualEligibility =
                calc.isEligibleForCarryForward(daysRemaining);

        assertEquals(expectedEligibility, actualEligibility);
    }

    // Task 6: Test constructor validation

    @Test
    void constructorThrowsExceptionForNegativeAnnualAllowance() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new LeaveCalculator(-10)
        );
    }

    // Task 6: Test negative remaining leave

    @Test
    void isEligibleForCarryForwardThrowsExceptionForNegativeDays() {
        assertThrows(
                IllegalArgumentException.class,
                () -> calc.isEligibleForCarryForward(-1)
        );
    }
}