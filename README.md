# Expense Tracker

A small command-line expense tracker written in Java. Expenses are stored in a plain CSV file, so there is no database and no external library to install.

## Features

- Add an expense with a description and an amount
- List every expense with its date
- Update or delete today's expenses
- Summarise total spending per description, with a grand total
- Create the data file automatically on first run
- Validate input and print short error messages

## Requirements

- Java 16 or newer (the project uses records, `switch` arrows and `Stream.toList()`)

Check your version with `java -version`.

## Build and run

Run these from the project folder, the one that contains the `.java` files and `Expense.csv`.

```bash
# compile into an "out" folder
javac -d out *.java

# run a command
java -cp out expensetracker.ExpenseTracker list
```

On Windows the same two commands work in Command Prompt or PowerShell.

> The data file is looked up in the folder you run the command from. Always run from the project folder, or you will end up with a second, empty `Expense.csv` somewhere else.

## Usage

```
list
add <description> <amount>
update <description> <amount>
delete <description>
summary
```

| Command | What it does |
|---|---|
| `list` | Prints every expense with its row number, date, description and amount |
| `add` | Adds an expense dated today. If the description is already recorded today, that entry is updated instead |
| `update` | Changes the amount of today's entry for that description |
| `delete` | Removes today's entry for that description |
| `summary` | Prints the total per description and a grand total |

### Examples

```bash
java -cp out expensetracker.ExpenseTracker add Tea 15
java -cp out expensetracker.ExpenseTracker add "Chicken biryani" 320
java -cp out expensetracker.ExpenseTracker update Tea 20
java -cp out expensetracker.ExpenseTracker delete Tea
java -cp out expensetracker.ExpenseTracker list
java -cp out expensetracker.ExpenseTracker summary
```

Put a description in quotes if it has more than one word.

Sample `list` output:

```
1  2026-12-17  Tea              15   
2  2026-12-17  Lunch            140  
3  2026-12-17  Auto             60   
```

Sample `summary` output (the order of the rows is not guaranteed):

```
1  Lunch           905  
2  Tea             75   
-------------------------
   Total           980  
```

### Rules

- Amounts are whole numbers, 0 or more.
- A description cannot be empty and cannot contain a comma.
- Descriptions are matched without regard to capital letters, so `tea` and `Tea` are the same item.
- There is one entry per description per day.

## Data file

Expenses are stored in `Expense.csv`, one per line, as `date,description,amount`:

```
2026-12-17,Tea,15
2026-12-17,Lunch,140
```

- Dates use the `yyyy-MM-dd` format.
- Blank lines are ignored.
- A malformed row, such as a missing column or a non-numeric amount, stops the program with a "Bad row" message. Fix or remove that line in the CSV and run again.
- The `Expense.csv` that comes with the project holds sample data. Delete it to start with an empty tracker.

## Project structure

```
Expense.java          the data: one expense, with validation, CSV parsing and matching
ExpenseStore.java     file access: loads and saves expenses (the only class that knows about CSV)
ExpenseService.java   the rules: add, update, delete, list and summary
ExpenseTracker.java   the command line: reads arguments, calls the service, prints results
Expense.csv           the data file
```

Calls go one way, from left to right:

```
ExpenseTracker  ->  ExpenseService  ->  ExpenseStore  ->  Expense.csv
(arguments, output)     (rules)            (file access)
```

- `Expense` is an immutable record. Its constructor rejects empty descriptions, descriptions with commas, and negative amounts.
- `ExpenseService` never prints. It returns results or throws `IllegalArgumentException`, and `ExpenseTracker` turns those into messages.
- `ExpenseStore` returns and accepts `Expense` objects, so no other class sees raw CSV lines. Switching to JSON or a database would only change this class.

## Known limitations

- `update` and `delete` only reach today's entries. Older ones can only be changed by editing the CSV by hand.
- Decimal amounts such as `120.50` are not supported.
- Summary rows are not sorted.
- There are no automated tests yet.