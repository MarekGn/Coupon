package pl.empik.coupons.shared.error;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(controllers = ApiExceptionHandlerTest.BoomController.class)
@Import({ApiExceptionHandler.class, ApiExceptionHandlerTest.BoomController.class})
class ApiExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void apiExceptionIsMappedToProblemDetailBody() throws Exception {
        mockMvc.perform(get("/_test/boom"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Boom"))
                .andExpect(jsonPath("$.code").value("boom-code"))
                .andExpect(jsonPath("$.detail").value("boom detail"))
                .andExpect(jsonPath("$.instance").value("/_test/boom"));
    }

    @RestController
    static class BoomController {

        @GetMapping("/_test/boom")
        void boom() {
            throw new BoomException();
        }
    }

    static class BoomException extends ApiException {
        BoomException() {
            super(HttpStatus.NOT_FOUND, "boom-code", "Boom", "boom detail");
        }
    }
}
