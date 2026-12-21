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
    private static final Path FILE = Path.of("Expenses","Expense.csv");

    public ExpenseStore() {
        try {
            Files.createDirectories(FILE.getParent());
            if (!Files.exists(FILE)) {
                Files.createFile(FILE);
            }
        } catch (IOException e){
            throw new UncheckedIOException("Could not create " + FILE, e);
        }
    }

    public List<String> load(){
        try {
            return Files.readAllLines(FILE);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read" + FILE,e);
        }
    }

    public void append(String data) throws IOException{
        Files.write(FILE, List.of(data), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
    
    public void save(List<String> lines) throws IOException{
        Files.write(FILE, lines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
}
