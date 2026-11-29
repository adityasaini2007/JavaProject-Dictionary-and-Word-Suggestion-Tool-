/**
 * Immutable record representing a single dictionary entry.
 */
public class DictionaryEntry {

    private final String word;
    private String definition;

    public DictionaryEntry(String word, String definition) {
        this.word       = word.toLowerCase().trim();
        this.definition = definition.trim();
    }

    public String getWord()       { return word; }
    public String getDefinition() { return definition; }

    public void setDefinition(String definition) {
        this.definition = definition.trim();
    }

    @Override
    public String toString() {
        return String.format("%-20s : %s", word, definition);
    }
}

