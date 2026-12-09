package ilp.cw.ilp_cw2.EndpointFunctionTests;

import ilp.cw.ilp_cw2.controllers.GetController;
import org.junit.jupiter.api.Test;

public class GetControllerTests {

    private final GetController GetController = new GetController();

    @Test
    void studentIdCheck() {
        assert(GetController.StudentId().equals("s2487794"));
    }
}
