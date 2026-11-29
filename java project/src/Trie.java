import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Trie (Prefix Tree) implementation for efficient prefix-based word lookup
 * and alphabetical traversal of dictionary words.
 */
public class Trie {

    private final TrieNode root;

    public Trie() {
        root = new TrieNode();
    }

    // ─────────────────────────────────────────────
    //  Core operations
    // ─────────────────────────────────────────────

    /**
     * Inserts a word into the Trie.
     *
     * @param word word to insert (case-insensitive, stored lowercase)
     */
    public void insert(String word) {
        if (word == null || word.isBlank()) return;
        word = word.toLowerCase().trim();
        TrieNode current = root;
        for (char ch : word.toCharArray()) {
            current.children.putIfAbsent(ch, new TrieNode());
            current = current.children.get(ch);
        }
        current.isEndOfWord = true;
    }

    /**
     * Searches for an exact word in the Trie.
     *
     * @param word word to search
     * @return true if the word exists
     */
    public boolean search(String word) {
        if (word == null || word.isBlank()) return false;
        word = word.toLowerCase().trim();
        TrieNode node = getNode(word);
        return node != null && node.isEndOfWord;
    }

    /**
     * Checks whether any word in the Trie starts with the given prefix.
     *
     * @param prefix prefix to check
     * @return true if at least one word starts with the prefix
     */
    public boolean startsWith(String prefix) {
        if (prefix == null || prefix.isBlank()) return false;
        return getNode(prefix.toLowerCase().trim()) != null;
    }

    /**
     * Removes a word from the Trie.
     *
     * @param word word to remove
     * @return true if the word was present and removed
     */
    public boolean delete(String word) {
        if (word == null || word.isBlank()) return false;
        word = word.toLowerCase().trim();
        return deleteHelper(root, word, 0);
    }

    // ─────────────────────────────────────────────
    //  Suggestion / auto-complete
    // ─────────────────────────────────────────────

    /**
     * Returns all words in the Trie that start with the given prefix,
     * sorted alphabetically.
     *
     * @param prefix prefix string
     * @return alphabetically sorted list of matching words
     */
    public List<String> getSuggestions(String prefix) {
        List<String> suggestions = new ArrayList<>();
        if (prefix == null || prefix.isBlank()) return suggestions;
        prefix = prefix.toLowerCase().trim();

        TrieNode node = getNode(prefix);
        if (node == null) return suggestions;

        collectWords(node, new StringBuilder(prefix), suggestions);
        Collections.sort(suggestions);
        return suggestions;
    }

    // ─────────────────────────────────────────────
    //  Alphabetical listing
    // ─────────────────────────────────────────────

    /**
     * Returns every word stored in the Trie in alphabetical order.
     *
     * @return sorted list of all words
     */
    public List<String> getAllWordsSorted() {
        List<String> words = new ArrayList<>();
        collectWords(root, new StringBuilder(), words);
        Collections.sort(words);
        return words;
    }

    // ─────────────────────────────────────────────
    //  Private helpers
    // ─────────────────────────────────────────────

    /** Navigates to the node corresponding to the last character of {@code key}. */
    private TrieNode getNode(String key) {
        TrieNode current = root;
        for (char ch : key.toCharArray()) {
            if (!current.children.containsKey(ch)) return null;
            current = current.children.get(ch);
        }
        return current;
    }

    /** Recursively collects all complete words reachable from {@code node}. */
    private void collectWords(TrieNode node, StringBuilder prefix, List<String> results) {
        if (node.isEndOfWord) {
            results.add(prefix.toString());
        }
        // Iterate in sorted character order so DFS naturally yields sorted output
        List<Character> sortedKeys = new ArrayList<>(node.children.keySet());
        Collections.sort(sortedKeys);
        for (char ch : sortedKeys) {
            prefix.append(ch);
            collectWords(node.children.get(ch), prefix, results);
            prefix.deleteCharAt(prefix.length() - 1);
        }
    }

    /**
     * Recursive delete helper.
     *
     * @param current current Trie node
     * @param word    word being deleted
     * @param depth   current character index
     * @return true if the current node should be removed from its parent
     */
    private boolean deleteHelper(TrieNode current, String word, int depth) {
        if (depth == word.length()) {
            if (!current.isEndOfWord) return false; // word not found
            current.isEndOfWord = false;
            return current.children.isEmpty(); // remove node if it has no children
        }

        char ch = word.charAt(depth);
        TrieNode child = current.children.get(ch);
        if (child == null) return false;

        boolean shouldDeleteChild = deleteHelper(child, word, depth + 1);
        if (shouldDeleteChild) {
            current.children.remove(ch);
            return current.children.isEmpty() && !current.isEndOfWord;
        }
        return false;
    }
}

