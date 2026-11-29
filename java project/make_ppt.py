"""
Generates: Dictionary_Word_Suggestion_Tool.pptx
15 slides covering every part of the project.
"""

from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN
from pptx.util import Inches, Pt
import copy

# ── Palette ───────────────────────────────────────────────────────────────────
C_BG        = RGBColor(0x0F, 0x11, 0x1A)   # dark navy
C_PANEL     = RGBColor(0x18, 0x1B, 0x28)
C_CARD      = RGBColor(0x20, 0x24, 0x36)
C_ACCENT    = RGBColor(0x63, 0x66, 0xF1)   # indigo
C_ACCENT2   = RGBColor(0x22, 0xC5, 0x5E)   # green
C_ACCENT3   = RGBColor(0xF5, 0x9E, 0x0B)   # amber
C_DANGER    = RGBColor(0xEF, 0x44, 0x44)   # red
C_WHITE     = RGBColor(0xFF, 0xFF, 0xFF)
C_TEXT      = RGBColor(0xE2, 0xE8, 0xF0)
C_MUTED     = RGBColor(0x94, 0xA3, 0xB8)
C_BORDER    = RGBColor(0x33, 0x41, 0x55)
C_TRIE_NODE = RGBColor(0x63, 0x66, 0xF1)
C_TRIE_END  = RGBColor(0xF5, 0x9E, 0x0B)

W  = Inches(13.33)
H  = Inches(7.5)

# ── Helpers ───────────────────────────────────────────────────────────────────

def new_prs():
    prs = Presentation()
    prs.slide_width  = W
    prs.slide_height = H
    return prs

def blank_slide(prs):
    blank = prs.slide_layouts[6]          # completely blank
    return prs.slides.add_slide(blank)

def bg(slide, color=C_BG):
    fill = slide.background.fill
    fill.solid()
    fill.fore_color.rgb = color

def rect(slide, x, y, w, h, fill_color, radius=False, border_color=None, border_pt=0):
    shape = slide.shapes.add_shape(
        1,  # MSO_SHAPE_TYPE.RECTANGLE
        Inches(x), Inches(y), Inches(w), Inches(h))
    shape.fill.solid()
    shape.fill.fore_color.rgb = fill_color
    if border_color:
        shape.line.color.rgb = border_color
        shape.line.width = Pt(border_pt)
    else:
        shape.line.fill.background()
    return shape

def txt(slide, text, x, y, w, h,
        size=16, bold=False, color=C_TEXT,
        align=PP_ALIGN.LEFT, italic=False, wrap=True):
    tb = slide.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    tf = tb.text_frame
    tf.word_wrap = wrap
    p  = tf.paragraphs[0]
    p.alignment = align
    run = p.add_run()
    run.text = text
    run.font.size  = Pt(size)
    run.font.bold  = bold
    run.font.color.rgb = color
    run.font.italic = italic
    return tb

def txt_box(slide, lines, x, y, w, h, bg_color, border_color=C_BORDER,
            size=13, title=None, title_color=C_ACCENT):
    """Draws a card with optional title and bullet lines."""
    rect(slide, x, y, w, h, bg_color, border_color=border_color, border_pt=1)
    top = y + 0.12
    if title:
        txt(slide, title, x+0.18, top, w-0.3, 0.35,
            size=12, bold=True, color=title_color)
        top += 0.38
    for line in lines:
        txt(slide, line, x+0.18, top, w-0.3, 0.38, size=size, color=C_TEXT)
        top += 0.33

def header_bar(slide, title, subtitle=None):
    """Top gradient-like header bar."""
    rect(slide, 0, 0, 13.33, 1.3, C_PANEL, border_color=C_ACCENT, border_pt=2)
    rect(slide, 0, 0, 0.08, 1.3, C_ACCENT)   # left accent stripe
    txt(slide, title,    0.25, 0.08, 10, 0.65, size=28, bold=True,  color=C_WHITE)
    if subtitle:
        txt(slide, subtitle, 0.25, 0.72, 11, 0.45, size=14, color=C_MUTED)

def footer(slide, note):
    rect(slide, 0, 7.15, 13.33, 0.35, C_PANEL)
    txt(slide, note, 0.3, 7.17, 12, 0.28, size=10, color=C_MUTED, italic=True)

def bullet_card(slide, x, y, w, h, title, bullets, t_color=C_ACCENT, icon="●"):
    rect(slide, x, y, w, h, C_CARD, border_color=C_BORDER, border_pt=1)
    txt(slide, title, x+0.18, y+0.12, w-0.3, 0.4, size=14, bold=True, color=t_color)
    top = y + 0.55
    for b in bullets:
        txt(slide, f"{icon}  {b}", x+0.18, top, w-0.3, 0.38, size=12, color=C_TEXT)
        top += 0.36

def code_box(slide, x, y, w, h, code_lines, title=None):
    rect(slide, x, y, w, h, RGBColor(0x0D, 0x11, 0x17), border_color=C_ACCENT, border_pt=1)
    top = y + 0.1
    if title:
        txt(slide, title, x+0.15, top, w-0.3, 0.3, size=11, bold=True,
            color=C_ACCENT, italic=False)
        top += 0.32
    for line in code_lines:
        color = C_ACCENT if line.strip().startswith("//") else \
                C_ACCENT2 if any(kw in line for kw in ["public","private","return","void","boolean","String","List","Map","if","for","new","class","import","true","false"]) else \
                C_TEXT
        txt(slide, line, x+0.15, top, w-0.3, 0.3,
            size=11, color=color,
            italic=line.strip().startswith("//"))
        top += 0.28

# ─────────────────────────────────────────────────────────────────────────────
#  Slides
# ─────────────────────────────────────────────────────────────────────────────

prs = new_prs()

# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 1 — Title
# ══════════════════════════════════════════════════════════════════════════════
sl = blank_slide(prs); bg(sl)
rect(sl, 0, 0, 13.33, 7.5, C_BG)
rect(sl, 0, 0,  0.12, 7.5, C_ACCENT)
rect(sl, 0, 7.1, 13.33, 0.4, C_PANEL)

# Large glowing title area
rect(sl, 0.3, 1.6, 12.73, 3.5, C_CARD, border_color=C_ACCENT, border_pt=2)
txt(sl, "📖", 5.5, 1.75, 2, 0.8, size=48, align=PP_ALIGN.CENTER)
txt(sl, "Dictionary & Word Suggestion Tool",
    0.5, 2.6, 12.3, 1.0, size=36, bold=True, color=C_WHITE, align=PP_ALIGN.CENTER)
txt(sl, "Powered by  Trie  +  HashMap  |  Java Swing GUI  +  CLI",
    0.5, 3.65, 12.3, 0.5, size=16, color=C_MUTED, align=PP_ALIGN.CENTER)

# Tag pills
for i, (label, col) in enumerate([
    ("Trie", C_ACCENT), ("HashMap", C_ACCENT2), ("Java Swing", C_ACCENT3),
    ("Import/Export", C_DANGER), ("CLI", C_MUTED)]):
    xpos = 1.5 + i * 2.1
    rect(sl, xpos, 5.4, 1.8, 0.45, col, border_color=col, border_pt=0)
    txt(sl, label, xpos, 5.4, 1.8, 0.45, size=13, bold=True,
        color=C_WHITE, align=PP_ALIGN.CENTER)

txt(sl, "Detailed Technical Presentation", 0.3, 6.6, 12.5, 0.4,
    size=12, color=C_MUTED, align=PP_ALIGN.CENTER, italic=True)

# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 2 — Project Overview
# ══════════════════════════════════════════════════════════════════════════════
sl = blank_slide(prs); bg(sl)
header_bar(sl, "Project Overview",
           "What the Dictionary & Word Suggestion Tool does")

txt(sl, "A full-featured dictionary application combining two data structures for blazing-fast "
        "search, smart prefix suggestions, and an intuitive GUI.",
    0.4, 1.45, 12.5, 0.55, size=14, color=C_MUTED)

features = [
    ("🔍  Word Search",        "O(1) lookup via HashMap — instant result"),
    ("💡  Prefix Suggestions", "Trie DFS returns all words matching a typed prefix"),
    ("🔤  Alphabetical List",  "Trie in-order traversal yields sorted word list"),
    ("➕  Add / Update",       "Adds new words or updates existing definitions"),
    ("➖  Remove",             "Deletes from both HashMap and Trie simultaneously"),
    ("📂  Import / Export",    "Read/write dictionary to plain-text file (word||def)"),
    ("🖥️  Swing GUI",          "Dark-themed GUI: search bar, chips, split-pane view"),
    ("💻  CLI Mode",           "Full ANSI-coloured terminal interface (8-option menu)"),
]

for i, (feat, desc) in enumerate(features):
    col  = i % 2
    row  = i // 2
    xpos = 0.3 + col * 6.55
    ypos = 2.1 + row * 1.22
    rect(sl, xpos, ypos, 6.3, 1.1, C_CARD, border_color=C_BORDER, border_pt=1)
    txt(sl, feat, xpos+0.18, ypos+0.1, 5.9, 0.42, size=13, bold=True, color=C_ACCENT)
    txt(sl, desc, xpos+0.18, ypos+0.52, 5.9, 0.46, size=12, color=C_TEXT)

footer(sl, "Slide 2 / 15  —  Project Overview")

# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 3 — Architecture Diagram
# ══════════════════════════════════════════════════════════════════════════════
sl = blank_slide(prs); bg(sl)
header_bar(sl, "System Architecture", "How all components connect")

# Layers
layers = [
    (C_ACCENT,  "PRESENTATION LAYER",  "DictionaryGUI.java  (Swing)   |   DictionaryApp.java  (CLI)"),
    (C_ACCENT2, "CORE LOGIC LAYER",    "Dictionary.java  —  orchestrates HashMap + Trie"),
    (C_ACCENT3, "DATA STRUCTURE LAYER","HashMap<String, DictionaryEntry>   +   Trie (TrieNode.java / Trie.java)"),
    (C_DANGER,  "MODEL LAYER",         "DictionaryEntry.java  —  word + definition POJO"),
    (C_MUTED,   "PERSISTENCE LAYER",   "File I/O  (importFromFile / exportToFile)  — plain .txt"),
]

for i, (col, name, detail) in enumerate(layers):
    ypos = 1.5 + i * 1.08
    rect(sl, 0.3,  ypos,       0.18, 0.75, col)
    rect(sl, 0.5,  ypos,       12.5, 0.75, C_CARD, border_color=col, border_pt=1)
    txt(sl, name,  0.65, ypos+0.04, 3.5, 0.32, size=11, bold=True, color=col)
    txt(sl, detail,4.2,  ypos+0.04, 8.6, 0.65, size=12, color=C_TEXT)
    # Arrow down (except last)
    if i < len(layers)-1:
        txt(sl, "▼", 6.5, ypos+0.78, 0.5, 0.25, size=14, color=C_BORDER, align=PP_ALIGN.CENTER)

footer(sl, "Slide 3 / 15  —  Architecture")

# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 4 — File Structure
# ══════════════════════════════════════════════════════════════════════════════
sl = blank_slide(prs); bg(sl)
header_bar(sl, "Project File Structure", "Every source file and its role")

files = [
    ("TrieNode.java",       C_ACCENT,  "Trie Node model — char children map + isEndOfWord flag"),
    ("Trie.java",           C_ACCENT,  "Prefix tree — insert, search, delete, getSuggestions, getAllWordsSorted"),
    ("DictionaryEntry.java",C_ACCENT2, "POJO — holds one word + its definition (mutable def)"),
    ("Dictionary.java",     C_ACCENT2, "Core engine — HashMap + Trie sync, add/remove/search, file I/O"),
    ("DictionaryApp.java",  C_ACCENT3, "CLI interface — Scanner-based 8-option ANSI menu"),
    ("DictionaryGUI.java",  C_ACCENT3, "Swing GUI — dark theme, live chips, split pane, file chooser"),
    ("run_gui.bat",         C_MUTED,   "One-click launcher for the GUI"),
    ("run_cli.bat",         C_MUTED,   "One-click launcher for the CLI"),
]

for i, (fname, col, desc) in enumerate(files):
    ypos = 1.55 + i * 0.69
    rect(sl, 0.3, ypos, 3.6, 0.58, C_CARD, border_color=col, border_pt=1)
    txt(sl, fname, 0.48, ypos+0.1, 3.3, 0.38, size=12, bold=True, color=col)
    rect(sl, 3.9, ypos, 9.1, 0.58, C_PANEL, border_color=C_BORDER, border_pt=1)
    txt(sl, desc,  4.08, ypos+0.1, 8.8, 0.38, size=12, color=C_TEXT)

footer(sl, "Slide 4 / 15  —  File Structure")

# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 5 — Trie Data Structure
# ══════════════════════════════════════════════════════════════════════════════
sl = blank_slide(prs); bg(sl)
header_bar(sl, "Trie (Prefix Tree) — Core Data Structure",
           "How the Trie powers suggestions and alphabetical ordering")

# Concept card
rect(sl, 0.3, 1.45, 5.8, 1.9, C_CARD, border_color=C_ACCENT, border_pt=1)
txt(sl, "What is a Trie?", 0.5, 1.52, 5.4, 0.4, size=14, bold=True, color=C_ACCENT)
txt(sl, "A tree-like data structure where each node represents\n"
        "a single character. Words are formed along root-to-leaf\n"
        "paths. Terminal nodes are marked with isEndOfWord = true.",
    0.5, 1.95, 5.5, 0.9, size=12, color=C_TEXT)

# Why Trie card
rect(sl, 6.3, 1.45, 6.7, 1.9, C_CARD, border_color=C_ACCENT2, border_pt=1)
txt(sl, "Why Trie over other structures?", 6.5, 1.52, 6.3, 0.4, size=14, bold=True, color=C_ACCENT2)
props = ["Prefix search in O(L) — L = prefix length",
         "No hashing collisions for string keys",
         "Natural alphabetical ordering via DFS",
         "Shared prefixes save memory"]
top = 1.95
for p in props:
    txt(sl, f"✓  {p}", 6.5, top, 6.3, 0.35, size=12, color=C_TEXT)
    top += 0.35

# Visual Trie diagram (words: bat, bar, cat)
txt(sl, "Example Trie storing: \"bat\", \"bar\", \"cat\"",
    0.3, 3.5, 12.5, 0.4, size=13, bold=True, color=C_MUTED)

# Root
rect(sl, 5.95, 3.95, 1.4, 0.55, C_TRIE_NODE, border_color=C_ACCENT, border_pt=1)
txt(sl, "root", 5.95, 3.95, 1.4, 0.55, size=12, bold=True, color=C_WHITE, align=PP_ALIGN.CENTER)

nodes = [
    # (label, x, y, end, parent_x, parent_y, edge_label)
    ("b",  3.0, 4.75, False, 6.3, 4.22, "b"),
    ("c",  8.9, 4.75, False, 6.95, 4.22, "c"),
    ("a",  3.0, 5.55, False, 3.4, 4.75+0.27, "a"),
    ("a",  8.9, 5.55, False, 9.3, 4.75+0.27, "a"),
    ("t",  2.0, 6.35, True,  3.4, 5.55+0.27, "t"),
    ("r",  4.0, 6.35, True,  3.4, 5.55+0.27, "r"),
    ("t",  8.9, 6.35, True,  9.3, 5.55+0.27, "t"),
]

for label, x, y, end, px, py, edge in nodes:
    col  = C_TRIE_END if end else C_TRIE_NODE
    rect(sl, x, y, 0.9, 0.5, col, border_color=C_WHITE, border_pt=1)
    txt(sl, label, x, y, 0.9, 0.5, size=13, bold=True, color=C_WHITE, align=PP_ALIGN.CENTER)
    if end:
        txt(sl, "★", x+0.65, y+0.02, 0.3, 0.3, size=10, color=C_TRIE_END)

txt(sl, "★ = end of word (isEndOfWord = true)", 9.5, 6.9, 3.5, 0.4, size=11, color=C_TRIE_END, italic=True)

footer(sl, "Slide 5 / 15  —  Trie Data Structure")

# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 6 — TrieNode.java
# ══════════════════════════════════════════════════════════════════════════════
sl = blank_slide(prs); bg(sl)
header_bar(sl, "TrieNode.java — Building Block of the Trie",
           "Every character in the Trie is stored as one TrieNode")

code_box(sl, 0.3, 1.45, 6.5, 4.6,
    ["import java.util.HashMap;",
     "import java.util.Map;",
     "",
     "public class TrieNode {",
     "",
     "    // Child nodes mapped by character",
     "    public Map<Character, TrieNode> children;",
     "",
     "    // Marks end of a complete word",
     "    public boolean isEndOfWord;",
     "",
     "    public TrieNode() {",
     "        children = new HashMap<>();",
     "        isEndOfWord = false;",
     "    }",
     "}"],
    title="TrieNode.java")

# Annotation cards
annots = [
    ("HashMap<Character, TrieNode>",
     ["Maps each next character to its child node.",
      "Allows up to 26 (a-z) or more children.",
      "HashMap gives O(1) child lookup."]),
    ("boolean isEndOfWord",
     ["Set to true when a complete word ends here.",
      "Allows prefix 'ca' and word 'cat' to coexist.",
      "Used by getSuggestions() and search()."]),
]
for i, (title, bullets) in enumerate(annots):
    ypos = 1.45 + i * 2.3
    bullet_card(sl, 7.0, ypos, 6.0, 2.1, title, bullets)

footer(sl, "Slide 6 / 15  —  TrieNode.java")

# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 7 — Trie.java  (Insert + Search)
# ══════════════════════════════════════════════════════════════════════════════
sl = blank_slide(prs); bg(sl)
header_bar(sl, "Trie.java — Insert & Search Operations",
           "How words are stored and found in O(L) time")

code_box(sl, 0.3, 1.45, 6.5, 2.75,
    ["public void insert(String word) {",
     "    word = word.toLowerCase().trim();",
     "    TrieNode current = root;",
     "    for (char ch : word.toCharArray()) {",
     "        current.children",
     "            .putIfAbsent(ch, new TrieNode());",
     "        current = current.children.get(ch);",
     "    }",
     "    current.isEndOfWord = true;",
     "}"],
    title="insert(word)")

code_box(sl, 0.3, 4.3, 6.5, 2.0,
    ["public boolean search(String word) {",
     "    TrieNode node = getNode(word);",
     "    return node != null && node.isEndOfWord;",
     "}",
     "",
     "// getNode() walks char-by-char from root"],
    title="search(word)")

# Step-by-step annotation
steps = [
    ("Insert  'cat'  step-by-step",
     ["1. Normalise → 'cat'",
      "2. root → c-node  (created if absent)",
      "3. c-node → a-node",
      "4. a-node → t-node",
      "5. t-node.isEndOfWord = true",
      "Time: O(L)  where L = word length"]),
    ("Search  'cat'  step-by-step",
     ["1. Walk root → c → a → t",
      "2. If any node missing → return false",
      "3. Check t-node.isEndOfWord == true",
      "4. Returns true ✓",
      "'ca' returns false (not a complete word)"]),
]
for i, (title, bullets) in enumerate(steps):
    ypos = 1.45 + i * 1.5
    bullet_card(sl, 7.1, ypos, 5.95, 2.6, title, bullets, icon="→")

footer(sl, "Slide 7 / 15  —  Trie Insert & Search")

# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 8 — Trie.java (Delete + getAllWordsSorted)
# ══════════════════════════════════════════════════════════════════════════════
sl = blank_slide(prs); bg(sl)
header_bar(sl, "Trie.java — Delete & Alphabetical Ordering",
           "Recursive deletion and sorted traversal")

code_box(sl, 0.3, 1.45, 6.5, 2.85,
    ["private boolean deleteHelper(",
     "        TrieNode cur, String word, int depth) {",
     "    if (depth == word.length()) {",
     "        if (!cur.isEndOfWord) return false;",
     "        cur.isEndOfWord = false;",
     "        return cur.children.isEmpty();",
     "    }",
     "    char ch = word.charAt(depth);",
     "    TrieNode child = cur.children.get(ch);",
     "    if (child == null) return false;",
     "    if (deleteHelper(child, word, depth+1))",
     "        cur.children.remove(ch);",
     "    return cur.children.isEmpty()",
     "        && !cur.isEndOfWord;",
     "}"],
    title="delete(word) — recursive helper")

code_box(sl, 0.3, 4.4, 6.5, 1.75,
    ["public List<String> getAllWordsSorted() {",
     "    List<String> words = new ArrayList<>();",
     "    collectWords(root, new StringBuilder(), words);",
     "    Collections.sort(words);",
     "    return words;",
     "}"],
    title="getAllWordsSorted()")

bullet_card(sl, 7.1, 1.45, 5.95, 2.5,
    "Delete Logic",
    ["Recurse to the last character of the word",
     "Unmark isEndOfWord = false",
     "If node has no children → signal parent to remove it",
     "Prunes dead branches; shared prefixes survive",
     "Example: deleting 'bat' keeps 'bar' intact"])

bullet_card(sl, 7.1, 4.1, 5.95, 2.1,
    "Sorted Traversal",
    ["DFS visits children in sorted char order",
     "Characters sorted before recursing → natural A-Z output",
     "Collections.sort() as final safety pass",
     "Powers both the GUI list and CLI display"])

footer(sl, "Slide 8 / 15  —  Trie Delete & Sort")

# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 9 — getSuggestions (Prefix / Auto-complete)
# ══════════════════════════════════════════════════════════════════════════════
sl = blank_slide(prs); bg(sl)
header_bar(sl, "Prefix Suggestions — Auto-complete with Trie",
           "getSuggestions(prefix) — the core feature")

code_box(sl, 0.3, 1.45, 6.6, 3.1,
    ["public List<String> getSuggestions(String prefix) {",
     "    List<String> suggestions = new ArrayList<>();",
     "    prefix = prefix.toLowerCase().trim();",
     "",
     "    // 1. Navigate to the last char of prefix",
     "    TrieNode node = getNode(prefix);",
     "    if (node == null) return suggestions;",
     "",
     "    // 2. DFS from that node, collect all words",
     "    collectWords(node,",
     "        new StringBuilder(prefix), suggestions);",
     "",
     "    // 3. Sort alphabetically",
     "    Collections.sort(suggestions);",
     "    return suggestions;",
     "}"],
    title="getSuggestions(prefix)")

# Flow diagram (text-based)
rect(sl, 7.0, 1.45, 6.0, 5.65, C_CARD, border_color=C_BORDER, border_pt=1)
txt(sl, "How it works for prefix  \"st\"", 7.15, 1.52, 5.7, 0.4, size=13, bold=True, color=C_ACCENT)

steps = [
    ("Step 1", "Walk root → s → t  (getNode)", C_ACCENT),
    ("Step 2", "t-node is found (prefix exists)", C_ACCENT2),
    ("Step 3", "DFS from t-node with prefix='st'", C_ACCENT3),
    ("Step 4", "Collect: stack, string, syntax…", C_ACCENT2),
    ("Step 5", "Sort → [stack, string, syntax]", C_ACCENT),
    ("Result", "Returned as chip buttons in GUI", C_DANGER),
]
top = 2.0
for label, detail, col in steps:
    rect(sl, 7.15, top, 1.3, 0.48, col)
    txt(sl, label, 7.15, top, 1.3, 0.48, size=11, bold=True, color=C_WHITE, align=PP_ALIGN.CENTER)
    txt(sl, detail, 8.55, top+0.08, 4.3, 0.35, size=12, color=C_TEXT)
    top += 0.6
    if top < 4.4:
        txt(sl, "↓", 7.7, top-0.18, 0.3, 0.2, size=10, color=C_MUTED, align=PP_ALIGN.CENTER)

txt(sl, "Complexity:  O(L + K)  where L = prefix length,\nK = total chars in all matching words",
    7.15, 5.5, 5.7, 0.55, size=12, color=C_MUTED, italic=True)

footer(sl, "Slide 9 / 15  —  Prefix Suggestions")

# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 10 — Dictionary.java (HashMap + sync)
# ══════════════════════════════════════════════════════════════════════════════
sl = blank_slide(prs); bg(sl)
header_bar(sl, "Dictionary.java — HashMap + Trie in Sync",
           "The core engine that orchestrates both data structures")

code_box(sl, 0.3, 1.45, 6.6, 2.75,
    ["public class Dictionary {",
     "    // O(1) average lookup",
     "    private final Map<String,",
     "        DictionaryEntry> map;",
     "    // Prefix search + sorted order",
     "    private final Trie trie;",
     "",
     "    public boolean addWord(",
     "            String word, String definition) {",
     "        boolean isNew = !map.containsKey(word);",
     "        if (isNew) {",
     "            map.put(word, new DictionaryEntry(..));",
     "            trie.insert(word);",
     "        } else {",
     "            map.get(word).setDefinition(def);",
     "        }",
     "        return isNew;",
     "    }"],
    title="Dictionary.java — addWord()")

code_box(sl, 0.3, 4.3, 6.6, 1.85,
    ["public boolean removeWord(String word) {",
     "    if (!map.containsKey(word)) return false;",
     "    map.remove(word);     // O(1)",
     "    trie.delete(word);    // O(L)",
     "    return true;",
     "}",
     "",
     "public DictionaryEntry search(String word) {",
     "    return map.get(word); // O(1) ← HashMap",
     "}"],
    title="removeWord() + search()")

bullet_card(sl, 7.1, 1.45, 6.0, 2.5, "Why BOTH structures?",
    ["HashMap → O(1) definition lookup by exact word",
     "Trie → prefix suggestions & alphabetical order",
     "HashMap alone can't do prefix search efficiently",
     "Trie alone has slower lookup than HashMap",
     "Together: best of both worlds"])

bullet_card(sl, 7.1, 4.05, 6.0, 2.15, "Sync contract",
    ["Every addWord() calls both map.put() AND trie.insert()",
     "Every removeWord() calls both map.remove() AND trie.delete()",
     "Guarantees consistency — no ghost entries",
     "importFromFile() also uses addWord() — always in sync"])

footer(sl, "Slide 10 / 15  —  Dictionary.java")

# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 11 — DictionaryEntry.java + Data Model
# ══════════════════════════════════════════════════════════════════════════════
sl = blank_slide(prs); bg(sl)
header_bar(sl, "DictionaryEntry.java — The Data Model",
           "POJO that stores a word–definition pair")

code_box(sl, 0.3, 1.45, 6.5, 3.5,
    ["public class DictionaryEntry {",
     "",
     "    private final String word;",
     "    private String definition;",
     "",
     "    public DictionaryEntry(",
     "            String word, String definition) {",
     "        this.word       = word.toLowerCase().trim();",
     "        this.definition = definition.trim();",
     "    }",
     "",
     "    // word is immutable — final",
     "    public String getWord()       { return word; }",
     "    public String getDefinition() { return definition; }",
     "",
     "    // definition can be updated in-place",
     "    public void setDefinition(String d) {",
     "        this.definition = d.trim();",
     "    }",
     "}"],
    title="DictionaryEntry.java")

rect(sl, 7.0, 1.45, 6.1, 5.6, C_CARD, border_color=C_BORDER, border_pt=1)
txt(sl, "Design Decisions", 7.18, 1.52, 5.8, 0.4, size=14, bold=True, color=C_ACCENT)

decisions = [
    ("word is final",
     "Words are stored as immutable keys; to 'rename' a word you must remove and re-add it, keeping HashMap and Trie consistent."),
    ("Auto-lowercase",
     "Both word and definition are normalised on construction — 'Java' and 'java' are the same key."),
    ("Mutable definition",
     "setDefinition() allows updating without touching the HashMap key or Trie, so edit is cheap O(1)."),
    ("Used as HashMap value",
     "Dictionary.map stores Map<String, DictionaryEntry>, giving O(1) full-entry retrieval including definition."),
]
top = 2.0
for title, detail in decisions:
    rect(sl, 7.15, top, 5.8, 0.98, C_PANEL, border_color=C_ACCENT, border_pt=1)
    txt(sl, title,  7.3, top+0.05, 5.5, 0.35, size=12, bold=True, color=C_ACCENT)
    txt(sl, detail, 7.3, top+0.4,  5.5, 0.52, size=11, color=C_TEXT)
    top += 1.1

footer(sl, "Slide 11 / 15  —  DictionaryEntry.java")

# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 12 — Import / Export
# ══════════════════════════════════════════════════════════════════════════════
sl = blank_slide(prs); bg(sl)
header_bar(sl, "Import & Export — Persistence Layer",
           "Read and write the dictionary to plain-text files")

code_box(sl, 0.3, 1.45, 6.5, 2.65,
    ["public void exportToFile(String path)",
     "        throws IOException {",
     "    List<String> lines = new ArrayList<>();",
     "    lines.add('# Dictionary Export – ' + new Date());",
     "    lines.add('# Format: word||definition');",
     "    for (DictionaryEntry e : getAllSorted()) {",
     "        lines.add(e.getWord() + '||'",
     "            + e.getDefinition());",
     "    }",
     "    Files.write(path, lines, UTF_8, CREATE);",
     "}"],
    title="exportToFile()")

code_box(sl, 0.3, 4.2, 6.5, 2.4,
    ["public int importFromFile(String path)",
     "        throws IOException {",
     "    int count = 0;",
     "    for (String line : Files.readAllLines(path)) {",
     "        if (line.startsWith('#')) continue;",
     "        int idx = line.indexOf('||');",
     "        String word = line.substring(0, idx);",
     "        String def  = line.substring(idx+2);",
     "        addWord(word, def);  count++;",
     "    }",
     "    return count;",
     "}"],
    title="importFromFile()")

# File format sample
rect(sl, 7.0, 1.45, 6.1, 2.4, RGBColor(0x0D, 0x11, 0x17), border_color=C_ACCENT2, border_pt=1)
txt(sl, "File Format (dictionary.txt)", 7.15, 1.52, 5.8, 0.38, size=13, bold=True, color=C_ACCENT2)
sample_lines = [
    "# Dictionary Export – Mon Nov 24 2026",
    "# Format: word||definition",
    "",
    "algorithm||A step-by-step procedure…",
    "array||A data structure storing…",
    "binary||Relating to base-2 notation…",
    "cache||A component storing fast data…",
]
top = 1.95
for line in sample_lines:
    col = C_MUTED if line.startswith("#") or line == "" else C_ACCENT2
    txt(sl, line, 7.15, top, 5.8, 0.28, size=10, color=col)
    top += 0.28

bullet_card(sl, 7.0, 3.95, 6.1, 2.65, "Key design choices",
    ["|| separator avoids commas inside definitions",
     "# comment lines skip on import — safe for headers",
     "Export always uses getAllSorted() — A-Z order in file",
     "importFromFile() calls addWord() → both structures updated",
     "GUI uses JFileChooser; CLI prompts for file path"])

footer(sl, "Slide 12 / 15  —  Import & Export")

# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 13 — CLI Interface
# ══════════════════════════════════════════════════════════════════════════════
sl = blank_slide(prs); bg(sl)
header_bar(sl, "DictionaryApp.java — CLI Interface",
           "Full ANSI-coloured terminal menu")

# Fake terminal screenshot
rect(sl, 0.3, 1.45, 5.9, 5.65, RGBColor(0x0C, 0x0C, 0x0C), border_color=C_ACCENT, border_pt=2)
txt(sl, "$ java -cp out DictionaryApp", 0.45, 1.52, 5.6, 0.32, size=11, color=C_ACCENT2)

terminal_lines = [
    ("╔══════════════════════════════════╗", C_ACCENT),
    ("║  DICTIONARY & WORD SUGGESTION   ║", C_ACCENT),
    ("╚══════════════════════════════════╝", C_ACCENT),
    ("", C_TEXT),
    ("┌──────────────────────────────┐", C_ACCENT),
    ("│         MAIN MENU            │", C_ACCENT),
    ("├──────────────────────────────┤", C_ACCENT),
    ("│  1. Add / Update Word        │", C_TEXT),
    ("│  2. Remove Word              │", C_TEXT),
    ("│  3. Search Word  [HashMap]   │", C_TEXT),
    ("│  4. Prefix Suggestions[Trie] │", C_TEXT),
    ("│  5. Display All (Alphabetical│", C_TEXT),
    ("│  6. Export Dictionary        │", C_TEXT),
    ("│  7. Import Dictionary        │", C_TEXT),
    ("│  8. Exit                     │", C_TEXT),
    ("└──────────────────────────────┘", C_ACCENT),
    ("  Enter your choice: 4", C_ACCENT2),
    ("  Enter prefix: st", C_ACCENT2),
    ("  Found 2 suggestions for 'st':", C_ACCENT2),
    ("    1. stack   A LIFO data structure…", C_TEXT),
    ("    2. string  A sequence of chars…", C_TEXT),
]
top = 1.9
for line, col in terminal_lines:
    txt(sl, line, 0.45, top, 5.6, 0.25, size=9, color=col)
    top += 0.24

# Options breakdown
rect(sl, 6.4, 1.45, 6.6, 5.65, C_CARD, border_color=C_BORDER, border_pt=1)
txt(sl, "8 Menu Options — What they do", 6.6, 1.52, 6.3, 0.4, size=13, bold=True, color=C_ACCENT)

options = [
    ("1", "Add / Update", "Prompts for word + definition; addWord() called"),
    ("2", "Remove",       "Prompts for word; removeWord() removes from HashMap + Trie"),
    ("3", "Search",       "HashMap.get() — O(1); shows 'Did you mean?' on miss"),
    ("4", "Suggestions",  "Trie.getSuggestions(prefix) — lists matching words"),
    ("5", "Display All",  "Trie.getAllWordsSorted() — A-Z full listing"),
    ("6", "Export",       "exportToFile() — prompts path, writes word||def file"),
    ("7", "Import",       "importFromFile() — reads file, syncs both structures"),
    ("8", "Exit",         "Closes Scanner and exits gracefully"),
]
top = 2.0
for num, name, desc in options:
    rect(sl, 6.55, top, 0.4, 0.42, C_ACCENT)
    txt(sl, num, 6.55, top, 0.4, 0.42, size=12, bold=True, color=C_WHITE, align=PP_ALIGN.CENTER)
    txt(sl, name, 7.05, top+0.02, 1.7, 0.38, size=11, bold=True, color=C_TEXT)
    txt(sl, desc, 8.85, top+0.02, 4.0, 0.38, size=10, color=C_MUTED)
    top += 0.52

footer(sl, "Slide 13 / 15  —  CLI Interface")

# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 14 — GUI Interface
# ══════════════════════════════════════════════════════════════════════════════
sl = blank_slide(prs); bg(sl)
header_bar(sl, "DictionaryGUI.java — Swing Front-End",
           "Dark-themed GUI with live Trie suggestions")

# Window mockup
rect(sl, 0.3, 1.45, 8.0, 5.65, RGBColor(0x18, 0x1B, 0x28), border_color=C_ACCENT, border_pt=2)

# Title bar of mockup
rect(sl, 0.3, 1.45, 8.0, 0.52, C_PANEL, border_color=C_ACCENT, border_pt=0)
txt(sl, "📖  Dictionary & Word Suggestion Tool", 0.5, 1.5, 6.0, 0.4, size=11, bold=True, color=C_WHITE)
txt(sl, "37 words", 7.6, 1.56, 0.6, 0.3, size=9, color=C_MUTED)

# Search bar
rect(sl, 0.5, 2.05, 5.5, 0.42, C_CARD, border_color=C_BORDER, border_pt=1)
txt(sl, "🔍  trie", 0.65, 2.1, 4.0, 0.3, size=11, color=C_TEXT)
rect(sl, 6.1, 2.05, 1.1, 0.42, C_ACCENT)
txt(sl, "Search", 6.1, 2.1, 1.1, 0.3, size=11, color=C_WHITE, align=PP_ALIGN.CENTER)

# Chips
for i, word in enumerate(["tree", "trie"]):
    rect(sl, 0.5 + i*1.3, 2.55, 1.15, 0.35, RGBColor(0x63, 0x66, 0xF1, ), border_color=C_ACCENT, border_pt=0)
    txt(sl, word, 0.5 + i*1.3, 2.55, 1.15, 0.35, size=10, color=C_WHITE, align=PP_ALIGN.CENTER)

# Word list
rect(sl, 0.5, 2.98, 2.3, 3.0, C_PANEL, border_color=C_BORDER, border_pt=1)
txt(sl, "WORDS", 0.6, 3.02, 2.0, 0.28, size=9, bold=True, color=C_MUTED)
for i, w in enumerate(["algorithm","array","binary","cache","class","compile","data","database","debug"]):
    bg2 = SEL = RGBColor(0x63, 0x66, 0xF1) if w == "trie" else (C_PANEL if i%2==0 else C_CARD)
    txt(sl, w, 0.6, 3.32+i*0.28, 2.1, 0.27, size=10,
        color=C_ACCENT if w!="trie" else C_WHITE)

# Definition panel
rect(sl, 2.9, 2.98, 5.2, 3.0, C_CARD, border_color=C_BORDER, border_pt=1)
txt(sl, "DEFINITION", 3.1, 3.02, 4.8, 0.28, size=9, bold=True, color=C_MUTED)
txt(sl, "trie", 3.1, 3.35, 4.8, 0.55, size=22, bold=True, color=C_ACCENT)
txt(sl, "A tree-like data structure for efficient\nprefix-based string retrieval.",
    3.1, 3.95, 4.8, 0.55, size=11, color=C_TEXT)
rect(sl, 3.1, 4.6, 1.5, 0.35, C_PANEL, border_color=C_BORDER, border_pt=1)
txt(sl, "✏  Edit", 3.1, 4.6, 1.5, 0.35, size=10, color=C_TEXT, align=PP_ALIGN.CENTER)
rect(sl, 4.7, 4.6, 1.5, 0.35, C_PANEL, border_color=RGBColor(0xEF,0x44,0x44), border_pt=1)
txt(sl, "🗑  Remove", 4.7, 4.6, 1.5, 0.35, size=10, color=C_DANGER, align=PP_ALIGN.CENTER)

# Toolbar
rect(sl, 0.3, 6.6, 8.0, 0.5, C_PANEL, border_color=C_BORDER, border_pt=0)
for i, (label, col) in enumerate([("＋ Add", C_ACCENT),("≡ All", C_CARD),("⬆ Export",C_CARD),("⬇ Import",C_CARD)]):
    rect(sl, 0.6+i*1.75, 6.68, 1.5, 0.33, col)
    txt(sl, label, 0.6+i*1.75, 6.68, 1.5, 0.33, size=10, color=C_WHITE, align=PP_ALIGN.CENTER)

# Annotation cards on the right
annots2 = [
    ("① Header",     "Title + live word-count badge"),
    ("② Search bar", "Live Trie chips appear as you type"),
    ("③ Word list",  "Trie DFS order — always A-Z"),
    ("④ Definition", "HashMap lookup + Edit/Remove"),
    ("⑤ Toolbar",    "Add, Show All, Export, Import"),
]
top = 1.45
for label, detail in annots2:
    rect(sl, 8.5, top, 4.65, 0.78, C_CARD, border_color=C_BORDER, border_pt=1)
    txt(sl, label,  8.65, top+0.06, 4.3, 0.33, size=12, bold=True, color=C_ACCENT)
    txt(sl, detail, 8.65, top+0.4,  4.3, 0.3,  size=11, color=C_TEXT)
    top += 0.9

footer(sl, "Slide 14 / 15  —  GUI Interface")

# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 15 — Complexity Summary + How to Run
# ══════════════════════════════════════════════════════════════════════════════
sl = blank_slide(prs); bg(sl)
header_bar(sl, "Complexity Analysis & How to Run",
           "Time complexities and launch commands")

# Complexity table
rect(sl, 0.3, 1.5, 7.9, 3.65, C_CARD, border_color=C_BORDER, border_pt=1)
txt(sl, "Time Complexity Summary", 0.5, 1.56, 7.6, 0.42, size=14, bold=True, color=C_ACCENT)

headers = ["Operation", "Data Structure", "Complexity"]
col_x   = [0.45, 2.85, 6.0]
col_w   = [2.3,  3.0,  2.1]

# Header row
for j, (h, x, w) in enumerate(zip(headers, col_x, col_w)):
    rect(sl, x, 2.05, w, 0.38, C_PANEL, border_color=C_BORDER, border_pt=0)
    txt(sl, h, x+0.08, 2.08, w-0.1, 0.3, size=11, bold=True, color=C_MUTED)

rows = [
    ("Search word",        "HashMap.get()",              "O(1) avg"),
    ("Add word",           "HashMap + Trie.insert()",    "O(L)"),
    ("Remove word",        "HashMap + Trie.delete()",    "O(L)"),
    ("Prefix suggestions", "Trie.getSuggestions()",      "O(L + K)"),
    ("List all sorted",    "Trie.getAllWordsSorted()",    "O(N·L)"),
    ("Import N words",     "importFromFile() → addWord()","O(N·L)"),
]
for i, (op, ds, cx) in enumerate(rows):
    ypos = 2.48 + i * 0.37
    bg_row = C_PANEL if i % 2 == 0 else C_CARD
    for j, (val, x, w) in enumerate(zip([op, ds, cx], col_x, col_w)):
        rect(sl, x, ypos, w, 0.35, bg_row)
        col = C_ACCENT2 if j==2 else C_TEXT
        txt(sl, val, x+0.08, ypos+0.04, w-0.1, 0.28, size=11, color=col)

txt(sl, "L = word/prefix length   N = total words   K = chars in all matching words",
    0.5, 4.78, 7.6, 0.3, size=10, color=C_MUTED, italic=True)

# How to run box
rect(sl, 8.4, 1.5, 4.65, 3.65, RGBColor(0x0D, 0x11, 0x17), border_color=C_ACCENT2, border_pt=1)
txt(sl, "How to Run", 8.6, 1.57, 4.3, 0.4, size=14, bold=True, color=C_ACCENT2)
run_lines = [
    "# 1. Compile",
    "javac -d out src\\*.java",
    "",
    "# 2a. Launch GUI",
    "java -cp out DictionaryGUI",
    "   — or double-click run_gui.bat",
    "",
    "# 2b. Launch CLI",
    "java -cp out DictionaryApp",
    "   — or double-click run_cli.bat",
    "",
    "# 3. Export from GUI",
    "File menu → Export Dictionary…",
]
top = 2.0
for line in run_lines:
    col = C_ACCENT if line.startswith("#") else \
          C_ACCENT2 if line.startswith("java") or "javac" in line else \
          C_MUTED
    txt(sl, line, 8.6, top, 4.3, 0.28, size=10, color=col)
    top += 0.27

# Key takeaways
rect(sl, 0.3, 5.3, 12.8, 1.8, C_CARD, border_color=C_ACCENT3, border_pt=2)
txt(sl, "🏆  Key Takeaways", 0.5, 5.37, 12.4, 0.42, size=14, bold=True, color=C_ACCENT3)
takeaways = [
    "HashMap provides O(1) word lookup — instant search even for 10,000+ words",
    "Trie enables prefix auto-complete and alphabetical listing without sorting on every access",
    "Both structures are always kept in sync via Dictionary.java — single source of truth",
    "Swing GUI + CLI share the same Dictionary backend — zero code duplication",
]
top = 5.85
for t in takeaways:
    txt(sl, f"✦  {t}", 0.5, top, 12.5, 0.32, size=12, color=C_TEXT)
    top += 0.34

footer(sl, "Slide 15 / 15  —  Complexity & How to Run")

# ── Save ──────────────────────────────────────────────────────────────────────
out_path = r"c:\Users\HP\Downloads\java project\Dictionary_Word_Suggestion_Tool.pptx"
prs.save(out_path)
print(f"Saved: {out_path}")
print(f"Slides: {len(prs.slides)}")
