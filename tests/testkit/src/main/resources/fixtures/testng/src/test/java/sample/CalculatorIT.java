package sample;

import static org.testng.Assert.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import org.testng.annotations.Test;

public class CalculatorIT {

    static final String REVISION = "1";
    private static final int EXPECTED = 5;

    @Test
    public void addsNumbers() throws IOException {
        Files.writeString(Path.of(System.getProperty("sample.marker")), "CalculatorIT\n",
            StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        assertEquals(Calculator.add(2, 3), EXPECTED);
    }
}
