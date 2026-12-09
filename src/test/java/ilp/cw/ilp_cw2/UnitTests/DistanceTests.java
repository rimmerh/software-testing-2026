package ilp.cw.ilp_cw2.UnitTests;

import ilp.cw.ilp_cw2.Line;
import ilp.cw.ilp_cw2.Position;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.util.List;

public class DistanceTests {

    @ParameterizedTest(name = "{0}: ({1},{2}) to ({3},{4}) = {5}")
    @CsvFileSource(resources = "/ilp/cw/ilp_cw2/UnitTests/positionPairs.csv", numLinesToSkip = 1)
    void testDistancesAsDoubles(String label, double x1, double y1,
                        double x2, double y2, double expected) {

        Position p1 = new Position(x1, x2);
        Position p2 = new Position(y1, y2);
        assertEquals(p1.distanceTo(p2).compareTo(BigDecimal.valueOf(expected)), 0);
    }

    @ParameterizedTest(name = "{0}: ({1},{2}) to ({3},{4}) = {5}")
    @CsvFileSource(resources = "/ilp/cw/ilp_cw2/UnitTests/positionPairs.csv", numLinesToSkip = 1)
    void testDistancesAsBigDecimals(String label, double x1, double y1,
                                double x2, double y2, double expected) {

        Position p1 = new Position(BigDecimal.valueOf(x1), BigDecimal.valueOf(x2));
        Position p2 = new Position(BigDecimal.valueOf(y1), BigDecimal.valueOf(y2));
        assertEquals(p1.distanceTo(p2).compareTo(BigDecimal.valueOf(expected)), 0);
    }
}
