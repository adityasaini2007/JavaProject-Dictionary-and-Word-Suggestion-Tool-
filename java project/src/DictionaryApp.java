import java.io.IOException;
import java.util.List;
import java.util.Scanner;

/**
 * Command-line interface for the Dictionary and Word Suggestion Tool.
 *
 * Features
 * ────────
 *  1. Add / update a word and its definition
 *  2. Remove a word
 *  3. Search for a word  (HashMap – O(1))
 *  4. Prefix suggestions (Trie)
 *  5. Display all words  (Trie – alphabetical)
 *  6. Export dictionary  to a text file
 *  7. Import dictionary  from a text file
 *  8. Exit
 */
public class DictionaryApp {

    // ── ANSI colour codes (fall back gracefully on Windows without ANSI) ──────
    private static final String RESET  = "\u001B[0m";
    private static final String BOLD   = "\u001B[1m";
    private static final String CYAN   = "\u001B[36m";
    private static final String GREEN  = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED    = "\u001B[31m";
    private static final String BLUE   = "\u001B[34m";

    private final Dictionary dictionary;
    private final Scanner     scanner;

    public DictionaryApp() {
        dictionary = new Dictionary();
        scanner    = new Scanner(System.in);
        seedDefaultWords();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Entry point
    // ─────────────────────────────────────────────────────────────────────────

    public static void main(String[] args) {
        new DictionaryApp().run();
    }

    public void run() {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Enter your choice").trim();
            System.out.println();
            switch (choice) {
                case "1" -> handleAdd();
                case "2" -> handleRemove();
                case "3" -> handleSearch();
                case "4" -> handleSuggestions();
                case "5" -> handleDisplayAll();
                case "6" -> handleExport();
                case "7" -> handleImport();
                case "8" -> { running = false; goodbye(); }
                default  -> warn("Invalid option. Please enter a number between 1 and 8.");
            }
        }
        scanner.close();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Handlers
    // ─────────────────────────────────────────────────────────────────────────

    private void handleAdd() {
        printHeader("Add / Update Word");
        String word = prompt("Word");
        if (word.isBlank()) { warn("Word cannot be blank."); return; }
        String def = prompt("Definition");
        if (def.isBlank()) { warn("Definition cannot be blank."); return; }

        try {
            boolean isNew = dictionary.addWord(word, def);
            if (isNew) {
                ok("Word \"" + word.toLowerCase() + "\" added successfully.");
            } else {
                ok("Definition of \"" + word.toLowerCase() + "\" updated.");
            }
        } catch (IllegalArgumentException e) {
            warn(e.getMessage());
        }
    }

    private void handleRemove() {
        printHeader("Remove Word");
        String word = prompt("Word to remove");
        if (word.isBlank()) { warn("Word cannot be blank."); return; }
        if (dictionary.removeWord(word)) {
            ok("\"" + word.toLowerCase() + "\" removed from the dictionary.");
        } else {
            warn("\"" + word.toLowerCase() + "\" not found in the dictionary.");
        }
    }

    private void handleSearch() {
        printHeader("Search Word  [HashMap – O(1)]");
        String word = prompt("Word to search");
        if (word.isBlank()) { warn("Word cannot be blank."); return; }
        DictionaryEntry entry = dictionary.search(word);
        if (entry != null) {
            System.out.println();
            System.out.println(BOLD + CYAN + "  Word       : " + RESET + entry.getWord());
            System.out.println(BOLD + CYAN + "  Definition : " + RESET + entry.getDefinition());
        } else {
            warn("\"" + word.toLowerCase() + "\" not found.");
            // Offer suggestions
            List<String> suggestions = dictionary.getSuggestions(word.substring(0, Math.min(2, word.length())));
            if (!suggestions.isEmpty()) {
                System.out.println(YELLOW + "  Did you mean? " + RESET + String.join(", ", suggestions.subList(0, Math.min(5, suggestions.size()))));
            }
        }
    }

    private void handleSuggestions() {
        printHeader("Prefix Suggestions  [Trie]");
        String prefix = prompt("Enter prefix");
        if (prefix.isBlank()) { warn("Prefix cannot be blank."); return; }
        List<String> suggestions = dictionary.getSuggestions(prefix);
        if (suggestions.isEmpty()) {
            warn("No words found with prefix \"" + prefix.toLowerCase() + "\".");
        } else {
            System.out.println(GREEN + "  Found " + suggestions.size() + " suggestion(s) for prefix \"" + prefix.toLowerCase() + "\":" + RESET);
            int idx = 1;
            for (String w : suggestions) {
                DictionaryEntry e = dictionary.search(w);
                String def = (e != null) ? e.getDefinition() : "";
                System.out.printf("  %3d. %-20s  %s%n", idx++, w, dim(def));
            }
        }
    }

    private void handleDisplayAll() {
        printHeader("All Words – Alphabetical  [Trie DFS]");
        List<DictionaryEntry> entries = dictionary.getAllSorted();
        if (entries.isEmpty()) {
            warn("Dictionary is empty.");
            return;
        }
        System.out.printf("  %s%-3s  %-22s  %s%s%n", BOLD, "#", "WORD", "DEFINITION", RESET);
        System.out.println("  " + "─".repeat(70));
        int idx = 1;
        for (DictionaryEntry e : entries) {
            System.out.printf("  %-3d  %-22s  %s%n", idx++, e.getWord(), e.getDefinition());
        }
        System.out.println("  " + "─".repeat(70));
        System.out.println("  Total: " + entries.size() + " word(s)");
    }

    private void handleExport() {
        printHeader("Export Dictionary");
        String path = prompt("File path (e.g. dictionary.txt)");
        if (path.isBlank()) { warn("Path cannot be blank."); return; }
        try {
            dictionary.exportToFile(path);
            ok("Dictionary exported to: " + path + "  (" + dictionary.size() + " entries)");
        } catch (IOException e) {
            warn("Export failed: " + e.getMessage());
        }
    }

    private void handleImport() {
        printHeader("Import Dictionary");
        String path = prompt("File path (e.g. dictionary.txt)");
        if (path.isBlank()) { warn("Path cannot be blank."); return; }
        try {
            int count = dictionary.importFromFile(path);
            ok("Imported " + count + " entry/entries from: " + path);
        } catch (IOException e) {
            warn("Import failed: " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Seed data
    // ─────────────────────────────────────────────────────────────────────────

    private void seedDefaultWords() {
        String[][] words = {
            {"algorithm",   "A step-by-step procedure for solving a problem."},
            {"array",       "A data structure storing elements at contiguous memory locations."},
            {"binary",      "Relating to a system of numerical notation with base 2."},
            {"cache",       "A hardware or software component that stores data for fast access."},
            {"class",       "A blueprint for creating objects in OOP."},
            {"compile",     "To translate source code into machine code."},
            {"data",        "Raw, unprocessed facts, figures, symbols, or values (numbers, text, images, etc.) that a computer collects, stores, and processes to produce meaningful information."},
            {"database",    "An organized collection of structured information."},
            {"debug",       "To identify and fix errors in source code."},
            {"exception",   "An error event that disrupts normal program execution."},
            {"framework",   "A platform for developing software applications."},
            {"function",    "A reusable block of code that performs a specific task."},
            {"graph",       "A data structure of nodes connected by edges."},
            {"hashmap",     "A key-value data structure providing O(1) average lookup."},
            {"heap",        "A specialized tree-based data structure satisfying the heap property."},
            {"inheritance", "An OOP mechanism where a class acquires properties of another class."},
            {"interface",   "A reference type in Java specifying a contract of methods."},
            {"iterator",    "An object for traversing a collection sequentially."},
            {"java",        "A high-level, class-based, object-oriented programming language."},
            {"lambda",      "An anonymous function used as a value."},
            {"library",     "A collection of pre-written code for reuse."},
            {"linked list", "A sequence of nodes where each node points to the next."},
            {"loop",        "A control structure that repeats a block of code."},
            {"method",      "A function defined inside a class in Java."},
            {"node",        "A basic unit of a data structure such as a tree or list."},
            {"object",      "An instance of a class containing state and behaviour."},
            {"package",     "A namespace that organises related classes and interfaces."},
            {"polymorphism","The ability of different objects to respond to the same interface."},
            {"queue",       "A FIFO data structure where elements are added at rear and removed from front."},
            {"recursion",   "A technique where a function calls itself to solve sub-problems."},
            {"stack",       "A LIFO data structure where elements are pushed and popped from the top."},
            {"string",      "A sequence of characters treated as a single data item."},
            {"syntax",      "The set of rules that define the structure of a programming language."},
            {"thread",      "The smallest unit of execution within a process."},
            {"tree",        "A hierarchical data structure with a root and subtrees of children."},
            {"trie",        "A tree-like data structure for efficient prefix-based string retrieval."},
            {"variable",    "A named storage location in memory that holds a value."},
        };
        for (String[] pair : words) {
            dictionary.addWord(pair[0], pair[1]);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  UI helpers
    // ─────────────────────────────────────────────────────────────────────────

    private void printBanner() {
        System.out.println();
        System.out.println(BOLD + BLUE + "╔══════════════════════════════════════════════════════╗" + RESET);
        System.out.println(BOLD + BLUE + "║      DICTIONARY & WORD SUGGESTION TOOL  (Trie)       ║" + RESET);
        System.out.println(BOLD + BLUE + "╚══════════════════════════════════════════════════════╝" + RESET);
        System.out.println();
    }

    private void printMenu() {
        System.out.println();
        System.out.println(BOLD + CYAN + "┌─────────────────────────────────┐" + RESET);
        System.out.println(BOLD + CYAN + "│           MAIN  MENU            │" + RESET);
        System.out.println(BOLD + CYAN + "├─────────────────────────────────┤" + RESET);
        System.out.println(BOLD + CYAN + "│" + RESET + "  1. Add / Update Word           " + BOLD + CYAN + "│" + RESET);
        System.out.println(BOLD + CYAN + "│" + RESET + "  2. Remove Word                 " + BOLD + CYAN + "│" + RESET);
        System.out.println(BOLD + CYAN + "│" + RESET + "  3. Search Word  [HashMap]      " + BOLD + CYAN + "│" + RESET);
        System.out.println(BOLD + CYAN + "│" + RESET + "  4. Prefix Suggestions [Trie]   " + BOLD + CYAN + "│" + RESET);
        System.out.println(BOLD + CYAN + "│" + RESET + "  5. Display All (Alphabetical)  " + BOLD + CYAN + "│" + RESET);
        System.out.println(BOLD + CYAN + "│" + RESET + "  6. Export Dictionary           " + BOLD + CYAN + "│" + RESET);
        System.out.println(BOLD + CYAN + "│" + RESET + "  7. Import Dictionary           " + BOLD + CYAN + "│" + RESET);
        System.out.println(BOLD + CYAN + "│" + RESET + "  8. Exit                        " + BOLD + CYAN + "│" + RESET);
        System.out.println(BOLD + CYAN + "└─────────────────────────────────┘" + RESET);
    }

    private void printHeader(String title) {
        System.out.println();
        System.out.println(BOLD + GREEN + "── " + title + " ──" + RESET);
        System.out.println();
    }

    private String prompt(String label) {
        System.out.print(YELLOW + "  " + label + ": " + RESET);
        return scanner.nextLine();
    }

    private void ok(String message) {
        System.out.println();
        System.out.println(GREEN + "  ✔ " + message + RESET);
    }

    private void warn(String message) {
        System.out.println();
        System.out.println(RED + "  ✘ " + message + RESET);
    }

    private String dim(String text) {
        int max = 60;
        if (text.length() > max) return text.substring(0, max) + "…";
        return text;
    }

    private void goodbye() {
        System.out.println();
        System.out.println(BOLD + BLUE + "  Goodbye! Happy learning. 👋" + RESET);
        System.out.println();
    }
}

