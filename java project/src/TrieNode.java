import java.util.HashMap;
import java.util.Map;

/**
 * Represents a single node in the Trie data structure.
 */
public class TrieNode {

    /** Children nodes mapped by character. */
    public Map<Character, TrieNode> children;

    /** True if this node marks the end of a complete word. */
    public boolean isEndOfWord;

    public TrieNode() {
        children = new HashMap<>();
        isEndOfWord = false;
    }
}

