package ilp.cw.ilp_cw2.UnitTests;

import ilp.cw.ilp_cw2.Position;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class NextPositionTests {
    private static final MathContext mc = new MathContext(10);

    @ParameterizedTest(name = "{0}: (0,0) at {1} degrees = ({2}, {3})")
    @CsvFileSource(resources = "/compassDirectionsSixteen.csv", numLinesToSkip = 1)
    void testDirections(String label, double angle, BigDecimal expectedLng, BigDecimal expectedLat)
    {
        DecimalFormat df = new DecimalFormat("#.######"); // Six d.p.
        df.setRoundingMode(RoundingMode.HALF_UP);

        Position startPosition = new Position(0, 0);
        Position nextPosition = startPosition.nextPosition(angle, BigDecimal.valueOf(0.00015));

        BigDecimal roundedLng = nextPosition.getLng();
        BigDecimal roundedLat = nextPosition.getLat();

        assertEquals(df.format(roundedLng), df.format(expectedLng));
        assertEquals(df.format(roundedLat), df.format(expectedLat));
    }
}
