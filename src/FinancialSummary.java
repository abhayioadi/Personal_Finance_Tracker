public class FinancialSummary {
    private final double totalIncome;
    private final double totalExpense;

    public FinancialSummary(double totalIncome, double totalExpense) {
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
    }

    public double getTotalIncome() {
        return totalIncome;
    }

    public double getTotalExpense() {
        return totalExpense;
    }

    public double getBalance() {
        return totalIncome - totalExpense;
    }
}
