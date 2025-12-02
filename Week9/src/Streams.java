import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.*;

public class Streams {

    public static void main(String[] args) throws IOException {
        String filename = args[0];

        // read stop words
        Set<String> stopWords = new HashSet<>(Arrays.asList(
            new String(Files.readAllBytes(Paths.get("../stop_words.txt")))
                .trim().split(",")
        ));
        // add single-letter words
        for (char c = 'a'; c <= 'z'; c++) stopWords.add(String.valueOf(c));

  
        Map<String, Long> freqs = new LinkedHashMap<>();
        AtomicInteger counter = new AtomicInteger(0);

        // read file lines, process as stream
        try (Stream<String> lines = Files.lines(Paths.get(filename))) {
            lines.flatMap(line -> Arrays.stream(line.split("[^a-zA-Z0-9]+")))
                .map(String::toLowerCase)
                .filter(w -> !w.isEmpty() && !stopWords.contains(w))
                .forEach(word -> {
                    freqs.put(word, freqs.getOrDefault(word, 0L) + 1);
                    // print snapshot every 5000 words
                    if (counter.incrementAndGet() % 5000 == 0) {
                        printTop25(freqs);
                    }
                });
        }

        // final complete output
        printTop25(freqs);
    }

    private static void printTop25(Map<String, Long> freqs) {
        System.out.println("-----------------------------");
        freqs.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
            .limit(25)
            .forEach(e -> System.out.println(e.getKey() + " - " + e.getValue()));
    }
}



