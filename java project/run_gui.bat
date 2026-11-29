@echo off
cd /d "%~dp0"
if not exist out (
    echo Compiling...
    javac -d out src\TrieNode.java src\Trie.java src\DictionaryEntry.java src\Dictionary.java src\DictionaryGUI.java
)
echo Launching Dictionary GUI...
java -cp out DictionaryGUI

