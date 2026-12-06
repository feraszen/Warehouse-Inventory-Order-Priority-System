package com.feras.warehouse.exception;

import com.feras.warehouse.controller.ProductController;
import com.feras.warehouse.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;

@WebMvcTest(ProductController.class)
class GlobalExceptionHandlerTest {
    @Autowired MockMvc mvc;
    @MockBean ProductService service;

    @Test void malformedJsonIsBadRequest() throws Exception {
        mvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content("{broken"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        verifyNoInteractions(service);
    }
    @Test void invalidJsonFieldTypeIsBadRequest() throws Exception {
        mvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Product\",\"price\":\"not-a-price\",\"stock\":1}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        verifyNoInteractions(service);
    }
    @Test void missingBodyIsBadRequest() throws Exception {
        mvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
    @Test void nonNumericIdIsBadRequest() throws Exception {
        mvc.perform(get("/products/abc")).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Invalid value for parameter: id"));
        verifyNoInteractions(service);
    }
    @Test void missingSortParameterIsBadRequest() throws Exception {
        mvc.perform(get("/products/sorted")).andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Required request parameter is missing: by"));
        verifyNoInteractions(service);
    }
    @Test void unsupportedMethodPreserves405AndAllowHeader() throws Exception {
        mvc.perform(patch("/products")).andExpect(status().isMethodNotAllowed())
            .andExpect(jsonPath("$.status").value(405))
            .andExpect(header().string("Allow", containsString("GET")));
    }
    @Test void unsupportedMediaPreserves415() throws Exception {
        mvc.perform(post("/products").contentType(MediaType.TEXT_PLAIN).content("hello"))
            .andExpect(status().isUnsupportedMediaType()).andExpect(jsonPath("$.status").value(415));
    }
    @Test void missingStaticResourcePreserves404() throws Exception {
        mvc.perform(get("/missing-resource.ico")).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));
    }
    @Test void unexpectedFailureDoesNotExposeExceptionMessage() throws Exception {
        when(service.getAllProducts()).thenThrow(new RuntimeException("SQL secret internal-details"));
        mvc.perform(get("/products")).andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.message").value("An unexpected server error occurred"))
            .andExpect(jsonPath("$.status").value(500));
    }
}
