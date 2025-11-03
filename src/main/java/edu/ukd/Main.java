package edu.ukd;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.atomic.AtomicLong;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Map<Character, Integer> numberOfLetters = new ConcurrentHashMap<>();
        BlockingDeque<String> textLines = getTextLines();
        long totalLines = textLines.size();
        AtomicLong processed = new AtomicLong();

        long startTime = System.nanoTime();

        // BEGIN processing a line of text
        String line;
        while ((line = textLines.pollFirst()) != null) {
            Thread.sleep(5);
            line = line.toLowerCase();
            for (char character : line.toCharArray()) {
                if ((character >= 'a' && character <= 'z')) {
                    numberOfLetters.put(character, numberOfLetters.getOrDefault(character, 0) + 1);
                }
            }
            long done = processed.incrementAndGet();
            if (done % 10 == 0) {
                System.out.printf("\rProgress: %d%%", done * 100 / totalLines);
            }
        }
        // END processing a line of text

        long stopTime = System.nanoTime();

        System.out.println("\rNumber of letters:");
        numberOfLetters.forEach((character, count)
                -> System.out.println(character + " : " + count));

        System.out.println("\nExecution time: " + Duration.ofNanos(stopTime - startTime).toMillis() + " ms");
    }

    private static BlockingDeque<String> getTextLines() {
        BlockingDeque<String> lines = new LinkedBlockingDeque<>();
        try (var bufferedReader = new BufferedReader(
                new InputStreamReader(
                        Files.newInputStream(Path.of("src/main/resources/data.txt"))))) {
            for (String line; (line = bufferedReader.readLine()) != null; ) {
                lines.push(line);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return lines;
    }
}
