package dev.peckandperch;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Spec §9: en_us and pt_br carry the same keys, and every key the data files ask for exists. */
class LangTest {

    private static final Path RESOURCES = Path.of("src/main/resources");
    private static final Path LANG = RESOURCES.resolve("assets/peckandperch/lang");
    // regexes, because Minecraft (and its Gson) is not on the unit-test classpath; the lang files are flat
    private static final Pattern LANG_KEY = Pattern.compile("^\\s*\"([^\"]+)\"\\s*:", Pattern.MULTILINE);
    private static final Pattern REFERENCE = Pattern.compile("\"(?:translate|subtitle)\"\\s*:\\s*\"([^\"]+)\"");

    @Test
    void bothLanguagesHaveTheSameKeys() throws IOException {
        assertEquals(keys("en_us"), keys("pt_br"));
    }

    @Test
    void everyReferencedKeyIsTranslated() throws IOException {
        Set<String> wanted = new TreeSet<>();
        try (Stream<Path> files = Files.walk(RESOURCES)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".json") && !p.startsWith(LANG)).toList()) {
                matches(REFERENCE, Files.readString(file), wanted);
            }
        }
        wanted.addAll(Set.of("block.peckandperch.nest", "block.peckandperch.perch", "item.peckandperch.worm",
                "item.peckandperch.fertile", "gamerule.peckandperch.rooster_required",
                "gamerule.peckandperch.rooster_required.description"));
        Set<String> missing = new TreeSet<>(wanted);
        missing.removeAll(keys("en_us"));
        assertTrue(missing.isEmpty(), "untranslated: " + missing);
    }

    private static Set<String> keys(String language) throws IOException {
        Set<String> keys = new TreeSet<>();
        matches(LANG_KEY, Files.readString(LANG.resolve(language + ".json")), keys);
        return keys;
    }

    private static void matches(Pattern pattern, String text, Set<String> out) {
        Matcher m = pattern.matcher(text);
        while (m.find()) {
            out.add(m.group(1));
        }
    }
}
