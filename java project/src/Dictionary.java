import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Core Dictionary class.
 *
 * <ul>
 *   <li>HashMap for O(1) word lookup and definition retrieval</li>
 *   <li>Trie for prefix-based suggestions and alphabetical ordering</li>
 * </ul>
 */
public class Dictionary {

    // ── Storage ──────────────────────────────────────────────────────────────
    private final Map<String, DictionaryEntry> map;   // word → entry
    private final Trie trie;

    // ── CSV column separator ──────────────────────────────────────────────────
    private static final String CSV_SEP = "||";

    // ── Constructor ───────────────────────────────────────────────────────────
    public Dictionary() {
        map  = new HashMap<>();
        trie = new Trie();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Add / Update
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Adds a new word or updates the definition of an existing word.
     *
     * @param word       the word to add/update
     * @param definition its definition
     * @return true if the word was newly added; false if only updated
     */
    public boolean addWord(String word, String definition) {
        word = normalise(word);
        if (word.isEmpty()) throw new IllegalArgumentException("Word cannot be blank.");

        boolean isNew = !map.containsKey(word);
        if (isNew) {
            map.put(word, new DictionaryEntry(word, definition));
            trie.insert(word);
        } else {
            map.get(word).setDefinition(definition);
        }
        return isNew;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Remove
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Removes a word from the dictionary.
     *
     * @param word word to remove
     * @return true if removed; false if not found
     */
    public boolean removeWord(String word) {
        word = normalise(word);
        if (!map.containsKey(word)) return false;
        map.remove(word);
        trie.delete(word);
        return true;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Search
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Looks up a word using the HashMap (O(1)).
     *
     * @param word word to look up
     * @return the DictionaryEntry, or {@code null} if not found
     */
    public DictionaryEntry search(String word) {
        return map.get(normalise(word));
    }

    /**
     * Returns prefix-based word suggestions from the Trie.
     *
     * @param prefix prefix to search with
     * @return alphabetically sorted list of matching words
     */
    public List<String> getSuggestions(String prefix) {
        return trie.getSuggestions(prefix);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Listing
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Returns all entries sorted alphabetically by word.
     */
    public List<DictionaryEntry> getAllSorted() {
        List<String> sortedWords = trie.getAllWordsSorted();
        List<DictionaryEntry> entries = new ArrayList<>();
        for (String w : sortedWords) {
            DictionaryEntry e = map.get(w);
            if (e != null) entries.add(e);
        }
        return entries;
    }

    /** Total number of entries in the dictionary. */
    public int size() { return map.size(); }

    /** Returns true if the dictionary contains the given word. */
    public boolean contains(String word) { return map.containsKey(normalise(word)); }

    // ─────────────────────────────────────────────────────────────────────────
    //  Import / Export
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Exports the dictionary to a plain-text file (one entry per line).
     * Format: {@code word||definition}
     *
     * @param filePath destination file path
     * @throws IOException on write error
     */
    public void exportToFile(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        List<String> lines = new ArrayList<>();
        lines.add("# Dictionary Export – " + new Date());
        lines.add("# Format: word" + CSV_SEP + "definition");
        lines.add("");
        for (DictionaryEntry entry : getAllSorted()) {
            lines.add(entry.getWord() + CSV_SEP + entry.getDefinition());
        }
        Files.write(path, lines, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    /**
     * Imports entries from a previously exported file.
     * Lines starting with {@code #} and blank lines are skipped.
     *
     * @param filePath source file path
     * @return number of entries successfully imported
     * @throws IOException on read error
     */
    public int importFromFile(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) throw new FileNotFoundException("File not found: " + filePath);

        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        int count = 0;
        for (String line : lines) {
            line = line.trim();
            if (line.isBlank() || line.startsWith("#")) continue;
            int idx = line.indexOf(CSV_SEP);
            if (idx < 0) continue; // malformed line – skip
            String word = line.substring(0, idx).trim();
            String def  = line.substring(idx + CSV_SEP.length()).trim();
            if (!word.isBlank() && !def.isBlank()) {
                addWord(word, def);
                count++;
            }
        }
        return count;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Utility
    // ─────────────────────────────────────────────────────────────────────────

    private String normalise(String word) {
        return (word == null) ? "" : word.toLowerCase().trim();
    }
}

