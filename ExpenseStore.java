package expensetracker;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class ExpenseStore {
    private final Path FILE = Path.of("C:\\Users\\Ankit\\Desktop\\jlox\\expensetracker\\Expense.csv");

    public List<String> load(){
        try {
            return Files.readAllLines(FILE);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void append(String data) throws IOException{
        Files.write(FILE, List.of(data), StandardOpenOption.APPEND);
    }
    
    public void save(List<String> lines) throws IOException{
        Files.write(FILE, lines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
}
