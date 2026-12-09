package ilp.cw.ilp_cw2.UnitTests;

import ilp.cw.ilp_cw2.Position;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.math.MathContext;

public class DistanceTests {
    private final MathContext mc = new MathContext(10);

    @ParameterizedTest(name = "{0}: ({1},{2}) to ({3},{4}) = {5}")
    @CsvFileSource(resources = "/positionPairs.csv", numLinesToSkip = 1)
    void testDistancesAsDoubles(String label, double x1, double y1,
                        double x2, double y2, double expected) {

        Position p1 = new Position(x1, y1);
        Position p2 = new Position(x2, y2);
        assertEquals(p1.distanceTo(p2), BigDecimal.valueOf(expected));
    }

    @ParameterizedTest(name = "{0}: ({1},{2}) to ({3},{4}) = {5}")
    @CsvFileSource(resources = "/positionPairs.csv", numLinesToSkip = 1)
    void testDistancesAsBigDecimals(String label, double x1, double y1,
                                double x2, double y2, double expected) {

        Position p1 = new Position(BigDecimal.valueOf(x1), BigDecimal.valueOf(y1));
        Position p2 = new Position(BigDecimal.valueOf(x2), BigDecimal.valueOf(y2));
        assertEquals(p1.distanceTo(p2), BigDecimal.valueOf(expected));
    }

    @ParameterizedTest(name = "{0}: ({1},{2}) to ({3},{4}) = {5}")
    @CsvFileSource(resources = "/positionPairsHighPrecision.csv", numLinesToSkip = 1)
    void testDistancesAsDoublesHighPrecision(String label, double x1, double y1,
                                double x2, double y2, double expected) {

        Position p1 = new Position(x1, y1);
        Position p2 = new Position(x2, y2);
        assertEquals(p1.distanceTo(p2), BigDecimal.valueOf(expected));
    }

    @ParameterizedTest(name = "{0}: ({1},{2}) to ({3},{4}) = {5}")
    @CsvFileSource(resources = "/positionPairsHighPrecision.csv", numLinesToSkip = 1)
    void testDistancesAsBigDecimalsHighPrecision(String label, double x1, double y1,
                                    double x2, double y2, double expected) {

        Position p1 = new Position(BigDecimal.valueOf(x1), BigDecimal.valueOf(y1));
        Position p2 = new Position(BigDecimal.valueOf(x2), BigDecimal.valueOf(y2));
        assertEquals(p1.distanceTo(p2), BigDecimal.valueOf(expected));
    }
}
