package pl.empik.coupons.coupon.boundary;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import pl.empik.coupons.coupon.control.CouponService;
import pl.empik.coupons.shared.control.ClientIpExtractor;

@WebMvcTest(CouponController.class)
class CouponControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CouponService couponService;

    @MockitoBean
    private ClientIpExtractor clientIpExtractor;

    @Test
    void createReturns400ForBlankCode() throws Exception {
        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "code": "", "maxUsage": 5, "country": "PL" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation-failed"))
                .andExpect(jsonPath("$.errors[?(@.field == 'code')]").exists());
    }

    @Test
    void createReturns400ForNonIso2Country() throws Exception {
        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "code": "WIOSNA", "maxUsage": 5, "country": "POL" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[?(@.field == 'country')]").exists());
    }

    @Test
    void createReturns400ForZeroMaxUsage() throws Exception {
        mockMvc.perform(post("/api/v1/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "code": "WIOSNA", "maxUsage": 0, "country": "PL" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[?(@.field == 'maxUsage')]").exists());
    }

    @Test
    void redeemReturns400ForMissingUserId() throws Exception {
        mockMvc.perform(post("/api/v1/coupons/redeem")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "code": "WIOSNA" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[?(@.field == 'userId')]").exists());
    }
}
