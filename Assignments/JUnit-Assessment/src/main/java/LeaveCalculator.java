public class LeaveCalculator {

    private final int annualAllowance;

    public LeaveCalculator(int annualAllowance) {
        if (annualAllowance < 0) {
            throw new IllegalArgumentException(
                    "The annual allowance cannot be negative."
            );
        }
        this.annualAllowance = annualAllowance;
    }

    public int calculateRemainingLeave(int daysTaken) {
        if (daysTaken < 0) {
            throw new IllegalArgumentException(
                    "Days taken cannot be negative"
            );
        }

        if (daysTaken > annualAllowance) {
            throw new IllegalArgumentException(
                    "Leave exceeds annual allowance"
            );
        }

        return annualAllowance - daysTaken;
    }

    public boolean isEligibleForCarryForward(int daysRemaining) {
        if (daysRemaining < 0) {
            throw new IllegalArgumentException(
                    "Days remaining cannot be negative."
            );
        }
        return daysRemaining > 5;
    }
}