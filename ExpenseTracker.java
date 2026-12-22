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
        features.put("summary", 1);
    }
    public static void main(String[] args) throws IOException {
        if (args.length == 0 ||
            !features.containsKey(args[0]) ||
            args.length != features.get(args[0])){
            System.out.println("Usage: list | add <description> <amount> | update <description> <amount> | delete <description> | summary");
            System.exit(1);
        }

        if (args.length > 1) description = args[1];
        if (args.length > 2) amount = args[2];
        if (args.length > 2 && !isNumber(amount)){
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
            case "delete": deleteExpense(description); break;
            case "summary" : summary(); break;
        }
    }

    private static void deleteExpense(String description2) throws IOException {
        boolean isMissing = lines.stream().noneMatch(line -> 
                line.split(",")[1].equalsIgnoreCase(description2));
        
        if (isMissing){
            System.out.println("Item not found.");
            return ;
        }
        lines.removeIf(line -> line.split(",")[1].equalsIgnoreCase(description2));
        store.save(lines);
    }

    private static void updateExpense(String date, String description2, String amount) throws IOException {
        if (similarData(date,description2)) {
            lines.replaceAll(line -> {
                String[] words = line.split(",");
                return words[0].equalsIgnoreCase(date) 
                && words[1].equalsIgnoreCase(description2) ?
                date + "," + description2 + "," + amount :
                line;
            });
            store.save(lines);
        } else {
            System.out.println("No Such Entry Today.");
        }
    }

    private static void addExpense(String date, String description2, String amount) throws IOException {
        boolean addedToday = similarData(date,description2); //For Readability
        if (addedToday) {
            System.out.println("Added Today - Modifying " + description2);
            updateExpense(date, description2, amount);
        } else {
            String data = String.join(",",date, description2, amount);
            store.append(data);
        }
    }

    private static void summary() {
        Map<String,Integer> uniqueEntries = new HashMap<>();
        for(String line: lines) {
            String[] words = line.split(",");
            if (words.length != 3) continue;

            if (uniqueEntries.containsKey(words[1])) {
                int totalPrice = uniqueEntries.get(words[1]);
                totalPrice += Integer.parseInt(words[2]);
                uniqueEntries.replace(words[1], totalPrice);
            } else {
                uniqueEntries.put(words[1], Integer.parseInt(words[2]));
            }
        }

        int index = 0;
        for (String uniqueDesc : uniqueEntries.keySet()){
            index++;
            System.out.printf("\n%-2d %-12s %-5d",
                            index, uniqueDesc, uniqueEntries.get(uniqueDesc));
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

    private static boolean similarData(String date, String description2){
        return lines.stream().anyMatch(line -> 
            {
                String[] words = line.split(",");
                return words[0].equalsIgnoreCase(date) && words[1].equalsIgnoreCase(description2);
            });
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
