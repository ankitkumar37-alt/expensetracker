package expensetracker;

public record Expense(String date, String description, int amount) {

    public Expense {
        if (description == null || description.contains(",") || description.isBlank()) {
            throw new IllegalArgumentException("description cannot be empty or conatin comma.");
        }
        if (amount < 0) {
            throw new IllegalArgumentException("Amount must be non-negative.");
        }
    }

    static Expense fromCSV(String line){
        String[] words = line.split(",");
        if (words.length != 3){
            throw new IllegalArgumentException("Bad row: " + line);
        }
        try {
            return new Expense(words[0], words[1], Integer.parseInt(words[2]));
        } catch (NumberFormatException e){
            throw new IllegalArgumentException("Bad amount in row: " + line);
        }
    }

    String toCSV(){
        return String.join(",", date, description, String.valueOf(amount));
    }

    boolean matches(String otherDate, String otherDescription) {
        return this.date.equals(otherDate) && this.description.equalsIgnoreCase(otherDescription);
    }
}
