package ilp.cw.ilp_cw2.UnitTests;

import ilp.cw.ilp_cw2.Position;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static java.lang.Math.sqrt;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;

public class CloseToTests {
    private static final MathContext mc = new MathContext(10);
    private static final double cos45 = Math.sqrt(2) / 2; // 0.707106....
    private static final List<Position> surroundingPositions = List.of(
            new Position(cos45, cos45),         // Q1
            new Position(0, 1),         // +ve y-axis
            new Position(-cos45, cos45),        // Q2
            new Position(-1, 0),        // -ve x-axis
            new Position(-cos45, -cos45),       // Q3
            new Position(0, -1),        // -ve y-axis
            new Position(cos45, -cos45),        // Q4
            new Position(1, 0)          // +ve x-axis
    );
    private static List<Position> offsetSurroundingPositions(Position target, double offset) {
        List<Position> newPositions = new ArrayList<>();
        BigDecimal lng1 = target.getLng();
        BigDecimal lat1 = target.getLat();
        BigDecimal scaleFactor = BigDecimal.valueOf(offset);
        for (Position position: surroundingPositions)
        {
            BigDecimal lng2 = position.getLng().multiply(scaleFactor, mc);
            BigDecimal lat2 = position.getLat().multiply(scaleFactor, mc);

            newPositions.add(new Position(lng1.add(lng2, mc), lat1.add(lat2, mc)));
        }
        return newPositions;
    }

    @ParameterizedTest(name = "{0}: ({1},{2}) to CLOSE")
    @CsvFileSource(resources = "/positions.csv", numLinesToSkip = 1)
    void testClosePositions(String label, double x, double y) {
        Position startPosition = new Position(x, y);
        for (Position position: offsetSurroundingPositions(startPosition,0.00014))
        {
            assert(startPosition.isCloseTo(position));
        }
    }

    @ParameterizedTest(name = "{0}: ({1},{2}) to BORDERLINE")
    @CsvFileSource(resources = "/positions.csv", numLinesToSkip = 1)
    void testBorderlinePositions(String label, BigDecimal x, BigDecimal y) {
        Position startPosition = new Position(x, y);
        for (Position position: offsetSurroundingPositions(startPosition,0.00015))
        {
            assert(!startPosition.isCloseTo(position));
        }
    }

    @ParameterizedTest(name = "{0}: ({1},{2}) to FAR")
    @CsvFileSource(resources = "/positions.csv", numLinesToSkip = 1)
    void testFarPositions(String label, double x, double y) {
        Position startPosition = new Position(x, y);
        for (Position position: offsetSurroundingPositions(startPosition,0.00016))
        {
            assert(!startPosition.isCloseTo(position));
        }
    }

    @ParameterizedTest(name = "{0}: ({1},{2}) to SELF")
    @CsvFileSource(resources = "/positions.csv", numLinesToSkip = 1)
    void testPositionsAgainstSelf(String label, double x, double y) {
        Position position = new Position(x, y);
        assert(position.isCloseTo(position));
    }
}
