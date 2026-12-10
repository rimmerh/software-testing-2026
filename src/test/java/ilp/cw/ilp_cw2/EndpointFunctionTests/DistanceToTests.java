package ilp.cw.ilp_cw2.EndpointFunctionTests;

import ilp.cw.ilp_cw2.DistanceToDTO;
import ilp.cw.ilp_cw2.Position;
import ilp.cw.ilp_cw2.controllers.DistanceController;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;

public class DistanceToTests {

    private final DistanceController distanceController = new DistanceController();

    @Test
    void positiveCoordinatesDistanceCheck() {
        Position p1 = new Position(BigDecimal.ZERO, BigDecimal.ZERO);
        Position p2 = new Position(BigDecimal.valueOf(3.0), BigDecimal.valueOf(4.0));
        DistanceToDTO dto = new DistanceToDTO();
        dto.setPosition1(p1);
        dto.setPosition2(p2);

        ResponseEntity<?> response = distanceController.distanceTo(dto);
        assert(response.getBody().equals(BigDecimal.valueOf(5.0)));
        assert(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void negativeAndPositiveCoordinatesDistanceCheck() {
        Position p1 = new Position(new BigDecimal("-1.5"), BigDecimal.ZERO);
        Position p2 = new Position(BigDecimal.ONE, BigDecimal.ZERO);
        DistanceToDTO dto = new DistanceToDTO();
        dto.setPosition1(p1);
        dto.setPosition2(p2);

        ResponseEntity<?> response = distanceController.distanceTo(dto);
        assert(response.getBody().equals(new BigDecimal("2.5")));
        assert(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    void zeroDistanceCheck() {
        Position p = new Position(BigDecimal.ZERO, BigDecimal.ZERO);
        DistanceToDTO dto = new DistanceToDTO();
        dto.setPosition1(p);
        dto.setPosition2(p);

        ResponseEntity<?> response = distanceController.distanceTo(dto);
        assert(response.getBody().equals(BigDecimal.ZERO));
        assert(response.getStatusCode().is2xxSuccessful());
    }
}
