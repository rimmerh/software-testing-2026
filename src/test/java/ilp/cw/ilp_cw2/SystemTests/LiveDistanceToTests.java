package ilp.cw.ilp_cw2.SystemTests;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "drone.use-test-data=true")
public class LiveDistanceToTests {

    // Two random positions within a set range
    // Format as JSON
    // Pass to endpoint
    // Check that returned result matches what you get from internal calculations

    // Also have some fixed values that we're testing for explicitly

}
