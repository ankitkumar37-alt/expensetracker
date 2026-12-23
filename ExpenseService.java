package expensetracker;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import expensetracker.ExpenseStore;

public class ExpenseService {
    private final ExpenseStore store;
    private final List<Expense> expenses;
    private final String today;
    
    ExpenseService(ExpenseStore store) {
        this.store = store;
        this.expenses = store.load();
        this.today = LocalDate.now().toString();
    }

    List<Expense> list() {
        return expenses;
    }

    Map<String, Integer> summary() {
        Map<String, Integer> totals = new HashMap<>();

        for (Expense expense : expenses){
            totals.merge(expense.description(), expense.amount(), Integer::sum);
        }
        return totals;
    }

    void update(String description, int amount) throws IOException {
        for (int i = 0; i < expenses.size(); i++) {
            Expense expense = expenses.get(i);
            if (expense.matches(today, description)){
                expenses.set(i, new Expense(today,description,amount));
                store.save(expenses);
                return;
            }
        }
        throw new IllegalArgumentException("No Entry For Today.");
    }

    boolean add(String description, int amount) throws IOException {
        boolean exists = expenses.stream()
                                 .anyMatch(expense -> expense.matches(today, description));

        if (exists) {
            update(description, amount);
            return false;
        }
        Expense expense = new Expense(today, description, amount);
        expenses.add(expense);
        store.append(expense);
        return true;
    }

    void delete(String description) throws IOException {
        for (int i = 0; i < expenses.size(); i++){
            Expense expense = expenses.get(i);
            if (expense.matches(today, description)) {
                expenses.remove(i);
                store.save(expenses);
                return ;
            }
        }
        throw new IllegalArgumentException("No such entry today.");
    }
    
}
