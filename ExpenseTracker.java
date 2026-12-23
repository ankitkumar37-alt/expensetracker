package expensetracker;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExpenseTracker {
    static Map<String, Integer> features;
    static{
        features = new HashMap<>();
        features.put("list", 1);
        features.put("add", 3);
        features.put("update", 3);
        features.put("delete", 2);
        features.put("summary", 1);
    }
    public static void main(String[] args) throws IOException{
        try {
            ExpenseService service = new ExpenseService(new ExpenseStore());
            run(service,args);
        } catch (NumberFormatException e) {
            System.out.println("Amount must be Non Negative.");
            System.exit(1);
        } catch (IllegalArgumentException | UncheckedIOException e) {
            System.out.println(e.getMessage());
            System.exit(1);
        }
    }

    private static void run(ExpenseService service, String[] args) throws IOException{
        if (args.length == 0
                || !features.containsKey(args[0])
                || args.length != features.get(args[0])){
            System.out.println("Usage: list | add <description> <amount> | update <description> <amount> | delete <description> | summary");
            System.exit(1);
        }

        switch (args[0]) {
            case "list" -> {
                int index = 0; 
                for (Expense expense : service.list()){
                    index ++;
                    System.out.printf("%-2d %-11s %-15s %-5d\n",
                                        index,expense.date(),expense.description(),expense.amount());
                }
            } 

            case "summary" -> {
                int index = 0;
                Map<String, Integer> totals = service.summary();
                for (Map.Entry<String, Integer> entry : totals.entrySet()) {
                    index++;
                    System.out.printf("%-2d %-15s %-5d\n", 
                                    index, entry.getKey(), entry.getValue());
                }

                int total = totals.values().stream()
                                           .reduce(0,Integer::sum);
                System.out.print("-".repeat(25) + "\n");
                System.out.printf("%-2s %-15s %-5d%n", "", "Total", total);
            }

            case "add" -> {
                boolean added = service.add(args[1],Integer.parseInt(args[2]));
                if (!added) System.out.println("Already Exists - Updating.");
            }

            case "update" -> {
                service.update(args[1],Integer.parseInt(args[2]));
            }

            case "delete" -> {
                service.delete(args[1]);
            }
        }
    }
}
