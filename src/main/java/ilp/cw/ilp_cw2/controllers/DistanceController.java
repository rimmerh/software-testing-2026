package ilp.cw.ilp_cw2.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import ilp.cw.ilp_cw2.DistanceToDTO ;
import ilp.cw.ilp_cw2.InRegionDTO;
import ilp.cw.ilp_cw2.Mapper;
import ilp.cw.ilp_cw2.NextPositionDTO;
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

    private final Mapper mapper = new Mapper();


    @PostMapping("/api/v1/distanceTo")
    public ResponseEntity<String> distanceTo(@Valid @RequestBody DistanceToDTO dto){
        try {
            return new ResponseEntity<>(mapper.mapDistanceTo(dto).toPlainString(), HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/api/v1/isCloseTo")
    public ResponseEntity<?> closeTo(@Valid @RequestBody DistanceToDTO dto){
        if (mapper.mapDistanceTo(dto).compareTo(BigDecimal.valueOf(0.00015)) < 0)
        {
            return new ResponseEntity<>(true, HttpStatus.OK);
        }
        else
        {
            return new ResponseEntity<>(false, HttpStatus.OK);
        }
    }

    @PostMapping("/api/v1/isInRegion")
    public ResponseEntity<?> isInRegion(@Valid @RequestBody InRegionDTO dto) {
        switch (mapper.mapIsInRegion(dto)) {
            case -1:
                return new ResponseEntity<>("Region is not complete", HttpStatus.BAD_REQUEST);
            case 0:
                return new ResponseEntity<>(false, HttpStatus.OK);
            case 1:
                return new ResponseEntity<>(true, HttpStatus.OK);
            default:
                return new ResponseEntity<>("Unexpected error", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/api/v1/nextPosition")
    public ResponseEntity<?> nextPosition(@Valid @RequestBody NextPositionDTO dto) throws JsonProcessingException {
        ObjectWriter writer = new ObjectMapper().writer();
        return new ResponseEntity<>(writer.writeValueAsString(mapper.mapNextPosition(dto)), HttpStatus.OK);
    }
}
