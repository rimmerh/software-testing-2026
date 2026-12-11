package ilp.cw.ilp_cw2.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import ilp.cw.ilp_cw2.*;
import jakarta.validation.Valid;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@SpringBootConfiguration
public class DistanceController {
    @PostMapping("/api/v1/distanceTo")
    public ResponseEntity<?> distanceTo(@Valid @RequestBody DistanceToDTO dto){
        Position position1 = dto.getPosition1();
        Position position2 = dto.getPosition2();
        return new ResponseEntity<>(position1.distanceTo(position2), HttpStatus.OK);
    }

    @PostMapping("/api/v1/isCloseTo")
    public ResponseEntity<?> closeTo(@Valid @RequestBody DistanceToDTO dto){
        Position position1 = dto.getPosition1();
        Position position2 = dto.getPosition2();
        return new ResponseEntity<>(position1.isCloseTo(position2), HttpStatus.OK);
    }

    @PostMapping("/api/v1/isInRegion")
    public ResponseEntity<?> isInRegion(@Valid @RequestBody InRegionDTO dto) {
        Region region = new Region(dto);
        Position position = dto.getPosition();
        if (region.regionComplete()) {
            if (region.containsPosition(position)) {
                return new ResponseEntity<>(true, HttpStatus.OK);
            }
            else {
                return new ResponseEntity<>(false, HttpStatus.OK);
            }
        } else {
            return new ResponseEntity<>("Region is not complete", HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/api/v1/nextPosition")
    public ResponseEntity<?> nextPosition(@Valid @RequestBody NextPositionDTO dto) throws JsonProcessingException {
        ObjectWriter writer = new ObjectMapper().writer();
        Position startPosition = dto.getStart();
        double angle = dto.getAngle();
        return new ResponseEntity<>(writer.writeValueAsString(startPosition.nextPosition(angle)), HttpStatus.OK);
    }
}
