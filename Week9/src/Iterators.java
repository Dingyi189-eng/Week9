import java.io.*;
import java.util.*;

public class Iterators {

    // characters(filename)
    static Iterable<Character> characters(String filename) {
        return () -> new Iterator<Character>() {
            BufferedReader br;
            String line = null;
            int index = 0;

            {
                try { br = new BufferedReader(new FileReader(filename)); }
                catch (Exception e) { e.printStackTrace(); }
            }

            @Override
            public boolean hasNext() {
                try {
                    if (line == null || index >= line.length()) {
                        line = br.readLine();
                        index = 0;
                        if (line == null) return false;
                        line += "\n"; // match Python iteration behavior
                    }
                    return true;
                } catch (IOException e) { return false; }
            }

            @Override
            public Character next() {
                return line.charAt(index++);
            }
        };
    }

    // all_words(filename)
    static Iterable<String> allWords(String filename) {
        return () -> new Iterator<String>() {

            Iterator<Character> it = characters(filename).iterator();
            boolean startChar = true;
            StringBuilder word = new StringBuilder();

            String nextWord = null;

            @Override
            public boolean hasNext() {
                if (nextWord != null) return true;

                while (it.hasNext()) {
                    char c = it.next();

                    if (startChar) {
                        word.setLength(0); // reset
                        if (Character.isLetterOrDigit(c)) {
                            word.append(Character.toLowerCase(c));
                            startChar = false;
                        }
                    } else {
                        if (Character.isLetterOrDigit(c)) {
                            word.append(Character.toLowerCase(c));
                        } else {
                            // end of word
                            startChar = true;
                            nextWord = word.toString();
                            return true;
                        }
                    }
                }
                return false;
            }

            @Override
            public String next() {
                if (hasNext()) {
                    String w = nextWord;
                    nextWord = null;
                    return w;
                }
                return null;
            }
        };
    }

    // non_stop_words(filename)
    static Set<String> loadStopWords() {
        Set<String> set = new HashSet<>();
        try {
            String text = new BufferedReader(new FileReader("../stop_words.txt"))
                    .readLine();
            for (String s : text.split(",")) set.add(s);

            // add all lowercase letters
            for (char c = 'a'; c <= 'z'; c++) set.add(String.valueOf(c));

        } catch (Exception e) { e.printStackTrace(); }
        return set;
    }

    static Iterable<String> nonStopWords(String filename) {
        Set<String> stopwords = loadStopWords();
        return () -> new Iterator<String>() {
            Iterator<String> it = allWords(filename).iterator();
            String nextWord = null;

            @Override
            public boolean hasNext() {
                if (nextWord != null) return true;

                while (it.hasNext()) {
                    String w = it.next();
                    if (!stopwords.contains(w)) {
                        nextWord = w;
                        return true;
                    }
                }
                return false;
            }

            @Override
            public String next() {
                if (hasNext()) {
                    String w = nextWord;
                    nextWord = null;
                    return w;
                }
                return null;
            }
        };
    }

    // count_and_sort(filename)
    public static Iterable<List<Map.Entry<String, Integer>>> countAndSort(String filename) {
        return () -> new Iterator<List<Map.Entry<String, Integer>>>() {

            Iterator<String> it = nonStopWords(filename).iterator();
            Map<String, Integer> freqs = new HashMap<>();
            int i = 1;
            List<Map.Entry<String, Integer>> nextList = null;

            void emitIfNeeded() {
                List<Map.Entry<String, Integer>> sorted =
                        new ArrayList<>(freqs.entrySet());
                sorted.sort((a, b) -> b.getValue() - a.getValue());
                nextList = sorted;
            }

            @Override
            public boolean hasNext() {
                nextList = null;

                while (it.hasNext()) {
                    String w = it.next();
                    freqs.put(w, freqs.getOrDefault(w, 0) + 1);

                    if (i % 5000 == 0) {
                        emitIfNeeded();
                        i++;
                        return true;
                    }
                    i++;
                }

                // final emit
                if (!freqs.isEmpty() && nextList == null) {
                    emitIfNeeded();
                    freqs.clear();
                    return true;
                }

                return false;
            }

            @Override
            public List<Map.Entry<String, Integer>> next() {
                return nextList;
            }
        };
    }

    public static void main(String[] args) {
        String filename = args[0];
        for (List<Map.Entry<String, Integer>> wordFreqs : countAndSort(filename)) {
            System.out.println("-----------------------------");
            for (int i = 0; i < 25 && i < wordFreqs.size(); i++) {
                var e = wordFreqs.get(i);
                System.out.println(e.getKey() + " - " + e.getValue());
            }
        }
    }
}


