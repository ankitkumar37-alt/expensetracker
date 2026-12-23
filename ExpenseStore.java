package expensetracker;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class ExpenseStore {
    private static final Path FILE = Path.of("Expense.csv");

    public ExpenseStore() {
        try {
            if (!Files.exists(FILE)) {
                Files.createFile(FILE);
            }
        } catch (IOException e){
            throw new UncheckedIOException("Could not create " + FILE, e);
        }
    }

    public List<Expense> load(){
        List<Expense> expenses = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(FILE)){
                if (line.isBlank()) continue;
                expenses.add(Expense.fromCSV(line));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read" + FILE,e);
        }
        return expenses;
    }

    public void append(Expense expense) throws IOException{
        Files.write(FILE, List.of(expense.toCSV()),
                     StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
    
    public void save(List<Expense> expenses) throws IOException{
        Files.write(FILE, expenses.stream().map(Expense::toCSV).toList(), 
             StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
}
