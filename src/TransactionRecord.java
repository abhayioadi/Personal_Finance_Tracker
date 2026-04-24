public class TransactionRecord {
    private final int id;
    private final String type;
    private final String category;
    private final double amount;
    private final String note;
    private final String date;

    public TransactionRecord(int id, String type, String category, double amount, String note, String date) {
        this.id = id;
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.note = note;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    public String getNote() {
        return note;
    }

    public String getDate() {
        return date;
    }
}
