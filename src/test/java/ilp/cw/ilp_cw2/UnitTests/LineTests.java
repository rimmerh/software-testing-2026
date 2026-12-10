package ilp.cw.ilp_cw2.UnitTests;

import ilp.cw.ilp_cw2.Line;
import ilp.cw.ilp_cw2.Position;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class LineTests {

    @ParameterizedTest(name = "{0}: (({1}, {2}) -> ({3}, {4}), ({5}, {6}) -> ({7}, {8}))")
    @CsvFileSource(resources = "/lines.csv", numLinesToSkip = 1)
    void checkLinesFromCSV(String label, double x1, double y1, double x2, double y2, double x3, double y3, double x4, double y4, boolean expected){
        Position p1 = new Position(x1, y1);
        Position p2 = new Position(x2, y2);
        Line l1 = new Line(p1, p2);

        Position p3 = new Position(x3, y3);
        Position p4 = new Position(x4, y4);
        Line l2 = new Line(p3, p4);

        assertEquals(l1.intersectsWithLine(l2), expected);
    }

    // Old Tests
    @Test
    void intersectionCheck(){
        Position p1 = new Position(BigDecimal.ZERO, BigDecimal.ZERO);
        Position p2 = new Position(BigDecimal.TEN, BigDecimal.TEN);
        Line line1 = new Line(p1, p2);

        Position p3 = new Position(BigDecimal.ZERO, BigDecimal.TEN);
        Position p4 = new Position(BigDecimal.TEN, BigDecimal.ZERO);
        Line line2 = new Line(p3, p4);

        assert(line1.intersectsWithLine(line2));
    }

    @Test
    void noIntersectionCheck(){
        Position p1 = new Position(BigDecimal.ZERO, BigDecimal.ZERO);
        Position p2 = new Position(BigDecimal.ZERO, BigDecimal.TEN);
        Line line1 = new Line(p1, p2);

        Position p3 = new Position(BigDecimal.ONE, BigDecimal.ZERO);
        Position p4 = new Position(BigDecimal.ONE, BigDecimal.TEN);
        Line line2 = new Line(p3, p4);

        assert(!line1.intersectsWithLine(line2));
    }

    @Test
    void collinearIntersectionCheck(){
        Position p1 = new Position(BigDecimal.ZERO, BigDecimal.ZERO);
        Position p2 = new Position(BigDecimal.valueOf(3), BigDecimal.ZERO);
        Line ray = new Line(p1, p2);

        Position p3 = new Position(BigDecimal.ONE, BigDecimal.ONE);
        Position p4 = new Position(BigDecimal.valueOf(2), BigDecimal.TEN);
        Line edge = new Line(p3, p4);

        assert(!edge.intersectsWithLine(ray));
    }

    @Test
    void pointOnLineIntersectionCheck(){
        Position p1 = new Position(BigDecimal.ZERO, BigDecimal.ZERO);
        Position p2 = new Position(BigDecimal.TEN, BigDecimal.TEN);
        Line line1 = new Line(p1, p2);

        Position p3 = new Position(BigDecimal.ZERO, BigDecimal.TEN);
        Position p4 = new Position(BigDecimal.TEN, BigDecimal.TEN);
        Line line2 = new Line(p3, p4);

        assert(line1.intersectsWithLine(line2));
    }
}
