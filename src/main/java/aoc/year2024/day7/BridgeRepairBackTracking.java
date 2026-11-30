package aoc.year2024.day7;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

class BridgeRepairBackTracking {

  static void main() {
    final String path = "src/main/java/aoc/year2024/day7/calibration-equations.txt";
    final List<Equation> calibrationEquations = readEquations(path);

    final long calibrationResult = getTotalCalibrationResult(calibrationEquations);
    System.out.println(calibrationResult);

    final long calibrationResult2 = getTotalCalibrationResultWithConcatenation(calibrationEquations);
    System.out.println(calibrationResult2);
  }

  static long getTotalCalibrationResult(List<Equation> equations) {
    return equations.stream()
        .filter(BridgeRepairBackTracking::isValid)
        .mapToLong(Equation::testValue)
        .sum();
  }

  static long getTotalCalibrationResultWithConcatenation(List<Equation> equations) {
    return equations.stream()
        .filter(BridgeRepairBackTracking::isValidWithConcatenation)
        .mapToLong(Equation::testValue)
        .sum();
  }

  static boolean isValid(Equation equation) {
    final Long target = equation.testValue();
    final List<Long> numbers = equation.numbers();
    if (numbers.isEmpty()) return false;

    return canSolve(target, numbers, numbers.size() - 1);
  }

  private static boolean canSolve(long target, List<Long> numbers, int index) {
    if (index == 0) {
      return target == numbers.getFirst();
    }
    long current = numbers.get(index);
    if (target % current == 0 && canSolve(target / current, numbers, index - 1)) {
      return true;
    }
    if (target >= current && canSolve(target - current, numbers, index - 1)) {
      return true;
    }
    return false;
  }

  static boolean isValidWithConcatenation(Equation equation) {
    final Long target = equation.testValue();
    final List<Long> numbers = equation.numbers();
    if (numbers.isEmpty()) return false;
    return canSolveWithConcat(target, numbers, numbers.size() - 1);
  }

  private static boolean canSolveWithConcat(long target, List<Long> numbers, int index) {
    if (index == 0) {
      return target == numbers.getFirst();
    }
    long current = numbers.get(index);

    long magnitude = 10;
    while (magnitude <= current) {
      magnitude *= 10;
    }
    if (target % magnitude == current && target >= magnitude) {
      if (canSolveWithConcat(target / magnitude, numbers, index - 1)) {
        return true;
      }
    }
    if (target % current == 0 && canSolveWithConcat(target / current, numbers, index - 1)) {
      return true;
    }
    if (target >= current && canSolveWithConcat(target - current, numbers, index - 1)) {
      return true;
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
