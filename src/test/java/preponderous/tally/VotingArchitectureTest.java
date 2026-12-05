package preponderous.tally;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Keeps Tally free of dependencies and its layers pointing inward:
 * <ul>
 *   <li>dependencies point inward: {@code model} imports nothing of ours, {@code ports} only
 *       {@code model}, {@code core} only {@code model} and {@code ports};</li>
 *   <li>nothing imports anything but the JDK and Tally itself;</li>
 *   <li>each port and adapter file declares exactly one top-level type.</li>
 * </ul>
 * Reads the sources, so it needs no extra dependency.
 */
class VotingArchitectureTest {
    private static final Path ROOT = Paths.get("src/main/java/preponderous/tally");
    private static final Pattern IMPORT = Pattern.compile("^import\\s+(?:static\\s+)?([\\w.]+)", Pattern.MULTILINE);
    private static final Pattern TOP_LEVEL_TYPE = Pattern.compile(
            "^(?:public\\s+|final\\s+|abstract\\s+)*(?:class|interface|enum)\\s+\\w+", Pattern.MULTILINE);
    private static final String OURS = "preponderous.";
    private static final String VOTING = "preponderous.tally.";

    @Test
    void innerLayersImportOnlyLayersFurtherIn() throws IOException {
        List<String> violations = new ArrayList<>();
        violations.addAll(check("model", allowed()));
        violations.addAll(check("ports", allowed("model")));
        violations.addAll(check("core", allowed("model", "ports")));
        assertEquals(new ArrayList<String>(), violations);
    }

    @Test
    void tallyDependsOnNothingButTheJdk() throws IOException {
        List<String> violations = new ArrayList<>();
        for (Path file : javaFiles(ROOT)) {
            for (String imported : imports(file)) {
                boolean jdk = imported.startsWith("java.") || imported.startsWith("javax.");
                if (!jdk && !imported.startsWith(VOTING)) {
                    violations.add(ROOT.relativize(file) + " imports " + imported);
                }
            }
        }
        assertEquals(new ArrayList<String>(), violations);
    }

    @Test
    void eachPortAndAdapterFileDeclaresOneTopLevelType() throws IOException {
        List<String> violations = new ArrayList<>();
        for (String layer : new String[] { "ports", "adapters" }) {
            for (Path file : javaFiles(ROOT.resolve(layer))) {
                int types = countTopLevelTypes(read(file));
                if (types != 1) {
                    violations.add(ROOT.relativize(file) + " declares " + types + " top-level types");
                }
            }
        }
        assertEquals(new ArrayList<String>(), violations);
    }

    @Test
    void theChecksSeeAViolationWhenThereIsOne() {
        // a checker that cannot see a violation passes it
        assertFalse(imports("import com.example.Other;\n").get(0).startsWith(VOTING));
        assertEquals(2, countTopLevelTypes("public interface A {\n}\ninterface B {\n}\n"));
        assertFalse(allowedFor("preponderous.tally.adapters.InMemoryElectionStore", allowed("model", "ports")));
        assertFalse(allowedFor("preponderous.tally.VotingService", allowed("model", "ports")));
    }

    private static String[] allowed(String... layers) {
        return layers;
    }

    private static boolean allowedFor(String imported, String[] layers) {
        if (!imported.startsWith(OURS)) {
            return true;
        }
        for (String layer : layers) {
            if (imported.startsWith(VOTING + layer + ".")) {
                return true;
            }
        }
        return false;
    }

    private static List<String> check(String layer, String[] allowedLayers) throws IOException {
        List<String> violations = new ArrayList<>();
        Path dir = ROOT.resolve(layer);
        for (Path file : javaFiles(dir)) {
            for (String imported : imports(file)) {
                boolean sameLayer = imported.startsWith(VOTING + layer + ".");
                if (!sameLayer && !allowedFor(imported, allowedLayers)) {
                    violations.add(layer + "/" + dir.relativize(file) + " imports " + imported);
                }
            }
        }
        return violations;
    }

    private static List<Path> javaFiles(Path dir) throws IOException {
        try (Stream<Path> files = Files.walk(dir)) {
            return files.filter(path -> path.toString().endsWith(".java")).sorted().collect(Collectors.toList());
        }
    }

    private static List<String> imports(Path file) throws IOException {
        return imports(read(file));
    }

    private static List<String> imports(String source) {
        List<String> imports = new ArrayList<>();
        Matcher matcher = IMPORT.matcher(source);
        while (matcher.find()) {
            imports.add(matcher.group(1));
        }
        return imports;
    }

    private static int countTopLevelTypes(String source) {
        int count = 0;
        Matcher matcher = TOP_LEVEL_TYPE.matcher(source);
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    private static String read(Path file) throws IOException {
        return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
    }
}
