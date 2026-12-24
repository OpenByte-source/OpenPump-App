package org.openpump;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/** Every number box in the app takes a typed comma and point (Ui#takeDecimals): Android's own
 *  box drops the key without a word, so "8,5" became 85. The one box left alone is the 4-digit
 *  code, which is not a figure. */
class TypedBoxesTest {

    private static final Path APP = Paths.get("../app/src/main/java");

    private static final Pattern NUMBER_BOX = Pattern.compile(
        "(\\w+(?:\\.\\w+)?)\\.setInputType\\(([^;]*(?:CLASS_NUMBER|NUMBER_FLAG|CLASS_PHONE)[^;]*)\\);");

    @Test
    void everyNumberBoxTakesAComma() throws IOException {
        List<String> offenders = new ArrayList<>();
        int boxes = 0;
        try (Stream<Path> files = Files.walk(APP)) {
            for (Path f : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".java"))::iterator) {
                String src = new String(Files.readAllBytes(f), StandardCharsets.UTF_8);
                Matcher m = NUMBER_BOX.matcher(src);
                while (m.find()) {
                    // What follows the input type, up to where the dialog is built.
                    int end = src.indexOf("Ui.dress(", m.end());
                    String after = src.substring(m.end(), end < 0 ? src.length() : end);
                    if (after.contains("\"4-digit code\"")) continue;
                    boxes++;
                    if (!after.contains("Ui.takeDecimals(" + m.group(1) + ")"))
                        offenders.add(APP.relativize(f) + " line "
                            + (src.substring(0, m.start()).split("\n", -1).length));
                }
            }
        }
        assertTrue(boxes >= 7, "the check found only " + boxes + " number boxes");
        assertTrue(offenders.isEmpty(),
            "call Ui.takeDecimals on these number boxes:\n" + String.join("\n", offenders));
    }
}
