package aoc.year2024.day7;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Stream;

class BridgeRepair {

  static void main() {
    final String path = "src/main/java/aoc/year2024/day7/calibration-equations.txt";
    final List<Equation> calibrationEquations = readEquations(path);

    final long calibrationResult = getTotalCalibrationResult(calibrationEquations);
    System.out.println(calibrationResult);

    final long calibrationResult2 = getTotalCalibrationResultWithConcatenation(calibrationEquations);
    System.out.println(calibrationResult2);
  }

  static long getTotalCalibrationResultWithConcatenation(List<Equation> equations) {
    return equations.stream()
        .filter(BridgeRepair::isValidWithConcatenation)
        .mapToLong(Equation::testValue)
        .sum();
  }

  static long getTotalCalibrationResult(List<Equation> equations) {
    return equations.stream()
        .filter(BridgeRepair::isValid)
        .mapToLong(Equation::testValue)
        .sum();
  }

  private static boolean isValidWithConcatenation(Equation equation) {
    final Long target = equation.testValue();
    final List<Long> numbers = equation.numbers();

    if (numbers.size() == 1) {
      return Objects.equals(numbers.getFirst(), target);
    }

    final int binaryOperations = numbers.size() - 1;
    final int combinations = Math.powExact(3, binaryOperations);

    for (int combination = 0; combination < combinations; combination++) {
      long result = numbers.getFirst();
      int currentCombination = combination;
      boolean exceededTarget = false;

      for (int i = 0; i < binaryOperations; i++) {
        int operator = currentCombination % 3;
        currentCombination /= 3;

        long next = numbers.get(i + 1);
        if (operator == 0) {
          result += next;
        } else if (operator == 1) {
          result *= next;
        } else {
          result = concatenate(result, next);
        }
        if (result > target) {
          exceededTarget = true;
          break;
        }
      }
      if (!exceededTarget && result == target) {
        return true;
      }
    }
    return false;
  }

  private static long concatenate(long a, long b) {
    long factor = 10;
    while (factor <= b) {
      factor *= 10;
    }
    return a * factor + b;
  }

  private static boolean isValid(Equation equation) {
    final Long target = equation.testValue();
    final List<Long> numbers = equation.numbers();

    if (numbers.size() == 1) {
      return Objects.equals(numbers.getFirst(), target);
    }

    final int binaryOperations = numbers.size() - 1;
    final int combinations = Math.powExact(2, binaryOperations);

    for (int mask = 0; mask < combinations; mask++) {
      long result = numbers.getFirst();
      for (int i = 0; i < binaryOperations; i++) {
        if ((mask & (1 << i)) == 0) {
          result += numbers.get(i + 1);
        } else {
          result *= numbers.get(i + 1);
        }
      }
      if (result == target) return true;
    }
    return false;
  }

  private static List<Equation> readEquations(String path) {
    try (Stream<String> stream = Files.lines(Paths.get(path))) {
      return stream.map(line -> line.split(":"))
          .map(a -> new Equation(Long.valueOf(a[0]), getNumbers(a[1])))
          .toList();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  private static List<Long> getNumbers(String numbers) {
    return Arrays.stream(numbers.split(" "))
        .filter(Predicate.not(String::isBlank))
        .map(Long::parseLong)
        .toList();
  }

}
