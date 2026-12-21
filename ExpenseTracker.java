package expensetracker;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExpenseTracker {
    public static String description;
    public static String amount;
    private static ExpenseStore store = new ExpenseStore();
    private static List<String> lines = store.load();
    
    static Map<String, Integer> features;
    static{
        features = new HashMap<>();
        features.put("list", 1);
        features.put("add", 3);
        features.put("update", 3);
        features.put("delete", 2);
    }
    public static void main(String[] args) throws IOException {
        if (args.length == 0 ||
            !features.containsKey(args[0]) ||
            args.length != features.get(args[0])){
            System.out.println("Usage: list | add <description> <amount> | update <description> <amount> | delete <description>");
            System.exit(1);
        }

        if (args.length > 1) description = args[1];
        if (args.length > 2) amount = args[2];
        if (args.length >2 && !isNumber(amount)){
            System.out.print("Amount must be non-negative.");
            System.exit(1);
        }         
        performOperation(args[0]);
    }
    private static void performOperation(String operation) throws IOException {
        String date = getDate();
        switch (operation) {
            case "list": listExpense(); break;
            case "add" : addExpense(date,description,amount); break;
            case "update" : updateExpense(date,description,amount); break;
            case "delete": deleteExpense(description);break;
        }
    }

    private static void deleteExpense(String description2) throws IOException {
        if (isMissing(description2)){
            System.out.println("Item not found.");
            return ;
        }
        lines.removeIf(line -> line.split(",")[0].equalsIgnoreCase(description2));
        store.save(lines);
    }

    private static void updateExpense(String date, String description2, String amount) throws IOException {
        if (isMissing(description2)) {
            System.out.println("Item not Found.");
            return ;
        }
        lines.replaceAll(line -> 
            line.split(",")[0].equalsIgnoreCase(description2) ?
            date + "," + description2 + "," + amount :
            line
        );
        store.save(lines);
    }

    private static void addExpense(String date, String description2, String amount) throws IOException {
        if (isMissing(description2)) {
            String newexpense = date + "," + description2 + "," + amount;
            store.append(newexpense);
        } else {
            System.out.println("Item already present - updating entry.");
            updateExpense(date, description2, amount);
        }
    }

    private static void listExpense() throws IOException {
        int index = 0;
        for(String line : lines){
            index++;
            String[] words = line.split(",");
            System.out.printf("\n%-2d %-11s  %-12s %-5s",
                            index,words[0],words[1],words[2]);
        }
    }

    private static boolean isMissing(String description2) {
        boolean missing = false;
        missing = lines.stream()
                        .noneMatch(line -> line.split(",")[0].equalsIgnoreCase(description2));
        return missing;
    }

    private static boolean isNumber(String amount2) {
        try {
            return (Integer.parseInt(amount2) >= 0);
        } catch (NumberFormatException e){
            return false;
        }
    }

    private static String getDate(){
        return LocalDate.now().toString();
    }
}
