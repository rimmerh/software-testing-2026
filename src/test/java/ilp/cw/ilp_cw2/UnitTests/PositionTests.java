package ilp.cw.ilp_cw2.UnitTests;

import ilp.cw.ilp_cw2.Position;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;


public class PositionTests {
    
    @Test
    void gettersPositiveValuesCheck() {
        Position pos = new Position(BigDecimal.valueOf(3.0), BigDecimal.valueOf(4.0));
        assertNotNull(pos);
        assertEquals(0, pos.getLng().compareTo(BigDecimal.valueOf(3.0)));
        assertEquals(0, pos.getLat().compareTo(BigDecimal.valueOf(4.0)));
    }

    @Test
    void gettersNegativeAndZeroValuesCheck() {
        Position pos = new Position(new BigDecimal("-1.5"), BigDecimal.ZERO);
        assertEquals(0, pos.getLng().compareTo(new BigDecimal("-1.5")));
        assertEquals(0, pos.getLat().compareTo(BigDecimal.ZERO));
    }

    @Test
    void highPrecisionCheck() {
        BigDecimal lng = new BigDecimal("1.234567890123456789");
        BigDecimal lat = new BigDecimal("9.876543210987654321");
        Position pos = new Position(lng, lat);
        assertEquals(0, pos.getLng().compareTo(new BigDecimal("1.234567890123456789")));
        assertEquals(0, pos.getLat().compareTo(new BigDecimal("9.876543210987654321")));
    }

    @Test
    void zeroDistanceCheck() {
        Position p = new Position(BigDecimal.valueOf(2.5), BigDecimal.valueOf(-1.75));
        BigDecimal d = p.distanceTo(p);
        assertEquals(d.compareTo(BigDecimal.ZERO), 0);
    }

    @Test
    void distanceCheck() {
        Position a = new Position(BigDecimal.valueOf(3.0), BigDecimal.valueOf(4.0));
        Position b = new Position(BigDecimal.ZERO, BigDecimal.ZERO);
        Object d = a.distanceTo(b);
        assertEquals(d, BigDecimal.valueOf(5.0));    
    }

    @Test
    void distanceIsSymmetric() {
        Position p1 = new Position(new BigDecimal("-1.5"), BigDecimal.ZERO);
        Position p2 = new Position(new BigDecimal("1.5"), BigDecimal.ZERO);
        BigDecimal d12 = p1.distanceTo(p2);
        BigDecimal d21 = p2.distanceTo(p1);
        assertEquals(d12, d21);
    }
}
