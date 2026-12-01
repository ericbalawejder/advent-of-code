package aoc.year2026.day1;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DustyShed {

  static void main() {
    final String path = "src/main/java/aoc/year2026/day1/containerIDs.txt";
    final Map<Integer, Integer> countById = countOccurrences(path);

    final long mostFrequent = productOfIds(countById, 3, Map.Entry.comparingByValue(Comparator.reverseOrder()));
    IO.println(mostFrequent);

    final long leastFrequent = productOfIds(countById, 3, Map.Entry.comparingByValue());
    IO.println(leastFrequent);
  }

  /**
   * No tie rule is defined, so ties are not broken.
   * e.g. order.thenComparing(Map.Entry.comparingByKey()) would prefer the smaller key if desired.
   */
  static long productOfIds(Map<Integer, Integer> countById, int limit, Comparator<Map.Entry<Integer, Integer>> order) {
    if (limit <= 0 || limit > countById.size()) {
      throw new IllegalArgumentException("limit " + limit + " is invalid for size " + countById.size());
    }
    return countById.entrySet()
        .stream()
        .sorted(order)
        .limit(limit)
        .mapToLong(Map.Entry::getKey)
        .reduce(1L, Math::multiplyExact);
  }

  private static Map<Integer, Integer> countOccurrences(String path) {
    try (Stream<String> stream = Files.lines(Path.of(path))) {
      return stream.map(String::trim)
          .filter(line -> !line.isEmpty())
          .map(Integer::parseInt)
          .collect(Collectors.groupingBy(Function.identity(), Collectors.summingInt(_ -> 1)));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

}
