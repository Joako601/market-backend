package mx.edu.tecdesotware.Market_Backend.web;

import mx.edu.tecdesotware.Market_Backend.domain.Product;
import mx.edu.tecdesotware.Market_Backend.domain.Purchase;
import mx.edu.tecdesotware.Market_Backend.domain.repository.ProductRepository;
import mx.edu.tecdesotware.Market_Backend.domain.repository.PurchaseRepository;
import mx.edu.tecdesotware.Market_Backend.domain.service.ProductService;
import mx.edu.tecdesotware.Market_Backend.domain.service.PurchaseService;
import mx.edu.tecdesotware.Market_Backend.web.controller.ProductController;
import mx.edu.tecdesotware.Market_Backend.web.controller.PurchaseController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({ProductController.class, PurchaseController.class})
@Import({ProductService.class, PurchaseService.class})
class CreateRequestsTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ProductRepository products;

    @MockitoBean
    private PurchaseRepository purchases;

    @Test
    void creatingAProductIgnoresTheClientId() throws Exception {
        mvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content("""
                        {"productId": 1, "name": "Coca cola", "categoryId": 5, "price": 22, "stock": 300}"""))
                .andExpect(status().isCreated());
        verify(products).save(argThat((Product product) -> product.getProductId() == 0));
    }

    @Test
    void creatingAPurchaseIgnoresTheClientId() throws Exception {
        mvc.perform(post("/purchases/save").contentType(MediaType.APPLICATION_JSON).content("""
                        {"purchaseId": 1, "clientId": "4546221",
                         "items": [{"productId": 4, "quantity": 1, "total": 20}]}"""))
                .andExpect(status().isCreated());
        verify(purchases).save(argThat((Purchase purchase) -> purchase.getPurchaseId() == 0));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"name\": \"X\", \"categoryId\": 1, \"price\": -5, \"stock\": 1}",
            "{\"name\": \"X\", \"categoryId\": 1, \"price\": 5, \"stock\": -1}"})
    void negativeProductValuesAreRejected(String body) throws Exception {
        mvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("Invalid data")));
        verify(products, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"clientId\": \"4546221\"}",
            "{\"clientId\": \"4546221\", \"items\": []}",
            "{\"clientId\": \"4546221\", \"items\": [null]}",
            "{\"clientId\": \"4546221\", \"items\": [{\"productId\": 4, \"quantity\": 0, \"total\": 0}]}",
            "{\"clientId\": \"4546221\", \"items\": [{\"productId\": 4, \"quantity\": 1, \"total\": -1}]}"})
    void invalidPurchasesAreRejected(String body) throws Exception {
        mvc.perform(post("/purchases/save").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("items")));
        verify(purchases, never()).save(any());
    }
}
