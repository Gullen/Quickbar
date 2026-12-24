package uk.co.gullen.quickbar;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

public class HistoryStoreTest {
    private record Calculation(String expression, String result) {}
    private static int checks, warnings;

    private static HistoryStore<Calculation> calculations(Path file) {
        return new HistoryStore<>(() -> file, Calculation[].class,
                e -> e.expression() != null && e.result() != null &&
                        e.result().matches("-?[0-9]+(?:\\.[0-9]+)?"),
                50, false, (message, ex) -> warnings++);
    }

    private static HistoryStore<String> recipes(Path file) {
        return new HistoryStore<>(() -> file, String[].class,
                s -> s.matches("[a-z0-9_.-]+:[a-z0-9_./-]+"),
                50, true, (message, ex) -> warnings++);
    }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("quickbar-history-test-");
        try {
            Path calcFile = dir.resolve("quickbar-history.json");
            Path recipeFile = dir.resolve("quickbar-recipe-history.json");
            // Legacy 1.0.0/1.0.1 JSON order and object field names.
            Files.writeString(calcFile, """
                    [{"expression":"ans/4","result":"14.5"},
                    {"expression":"4+54","result":"58"}]
                    """);
            HistoryStore<Calculation> calc = calculations(calcFile);
            equal(List.of(new Calculation("ans/4","14.5"), new Calculation("4+54","58")), calc.entries());

            check(calc.add(new Calculation("1+1", "2")));
            check(calc.add(new Calculation("1+1", "2")));
            equal(3, calc.entries().size());
            check(calc.add(new Calculation("4+54", "58")));
            equal(4, calc.entries().size()); // calculation repeats remain if not consecutive
            equal(calc.entries(), calculations(calcFile).entries());

            HistoryStore<String> recent = recipes(recipeFile);
            equal(List.of(), recent.entries());
            check(recent.add("create:fluid_tank"));
            check(recent.add("minecraft:iron_ingot"));
            check(recent.add("create:fluid_tank"));
            equal(List.of("create:fluid_tank", "minecraft:iron_ingot"), recent.entries());
            equal(recent.entries(), recipes(recipeFile).entries());
            check(!recent.add("invalid ID"));
            equal(2, recent.entries().size());

            for (int i=1; i<=60; i++) {
                if (!calc.add(new Calculation("value "+i, Integer.toString(i)))) throw new AssertionError("calc write failed");
                if (!recent.add("test:item_"+i)) throw new AssertionError("recipe write failed");
            }
            equal(50, calc.entries().size());
            equal(new Calculation("value 60", "60"), calc.entries().getFirst());
            equal(new Calculation("value 11", "11"), calc.entries().getLast());
            equal(50, recent.entries().size());
            equal("test:item_60", recent.entries().getFirst());
            equal("test:item_11", recent.entries().getLast());
            equal(calc.entries(), calculations(calcFile).entries());
            equal(recent.entries(), recipes(recipeFile).entries());

            check(calc.clear());
            equal(List.of(), calc.entries());
            equal(List.of(), calculations(calcFile).entries());
            equal(50, recipes(recipeFile).entries().size());
            check(calc.add(new Calculation("2+2", "4")));
            check(recent.clear());
            equal(List.of(), recent.entries());
            equal(List.of(), recipes(recipeFile).entries());
            equal(List.of(new Calculation("2+2","4")), calculations(calcFile).entries());
            equal(0, warnings);

            // A malformed file is recoverable without an uncaught exception.
            Files.writeString(recipeFile, "not valid JSON");
            HistoryStore<String> broken = recipes(recipeFile);
            equal(List.of(), broken.entries());
            equal(1, warnings);
            check(broken.add("minecraft:stone"));
            equal(List.of("minecraft:stone"), recipes(recipeFile).entries());

            // Invalid records, nulls and repeated IDs in an edited file are skipped.
            Files.writeString(recipeFile, "[null,\"minecraft:stone\",\"bad ID\",\"minecraft:stone\",\"minecraft:iron_ingot\"]");
            equal(List.of("minecraft:stone","minecraft:iron_ingot"), recipes(recipeFile).entries());

            // A directory where the file should be makes saving fail safely.
            Path badTarget = Files.createDirectory(dir.resolve("bad.json"));
            HistoryStore<String> unwritable = recipes(badTarget);
            check(!unwritable.add("minecraft:stone"));
            equal(List.of("minecraft:stone"), unwritable.entries());
            check(!unwritable.clear());
            equal(List.of(), unwritable.entries());
            equal(3, warnings);
            try (var files = Files.list(dir)) {
                check(files.noneMatch(p -> p.getFileName().toString().endsWith(".tmp")));
            }

            System.out.println("PASS: " + checks + " history storage checks");
        } finally {
            try (var paths = Files.walk(dir)) {
                for (Path p : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(p);
            }
        }
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("History assertion failed");
        checks++;
    }
    private static void equal(Object expected, Object actual) {
        if (!expected.equals(actual)) throw new AssertionError("Expected " + expected + ", got " + actual);
        checks++;
    }
}
