package sample;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import org.junit.jupiter.api.Test;

class CalculatorIT {

    static final String REVISION = "1";
    private static final int EXPECTED = 5;

    @Test
    void addsNumbers() throws IOException {
        Files.writeString(Path.of(System.getProperty("sample.marker")), "CalculatorIT\n",
            StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        assertEquals(EXPECTED, Calculator.add(2, 3));
    }
}
