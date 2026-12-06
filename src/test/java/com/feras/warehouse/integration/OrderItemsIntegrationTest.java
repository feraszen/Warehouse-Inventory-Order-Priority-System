package com.feras.warehouse.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.feras.warehouse.entity.Customer;
import com.feras.warehouse.entity.Product;
import com.feras.warehouse.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:order-items;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
class OrderItemsIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired CustomerRepository customers;
    @Autowired ProductRepository products;
    @Autowired OrderRepository orders;
    @Autowired OrderItemRepository items;
    Long customerId, productId;

    @BeforeEach
    void prepareDatabase() {
        items.deleteAll();
        orders.deleteAll();
        customers.deleteAll();
        products.deleteAll();
        Customer customer = new Customer();
        customer.setName("Integration Customer");
        customer.setEmail("integration@example.com");
        customerId = customers.save(customer).getId();
        Product product = new Product();
        product.setName("Integration Product");
        product.setPrice(new BigDecimal("27.50"));
        product.setStock(5);
        productId = products.save(product).getId();
    }

    private String request(String itemList) {
        return "{\"customerId\":" + customerId + ",\"priorityLevel\":5,\"orderItems\":" + itemList + "}";
    }

    @Test
    void savesItemsAndReadsFiniteJsonAcrossRealRelationships() throws Exception {
        String payload = request("[{\"productId\":" + productId + ",\"quantity\":2}]");
        String response = mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(payload))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.orderItems[0].quantity").value(2))
            .andExpect(jsonPath("$.orderItems[0].product.id").value(productId.intValue()))
            .andExpect(jsonPath("$.orderItems[0].order").doesNotExist())
            .andExpect(jsonPath("$.orderItems[0].product.orderItems").doesNotExist())
            .andReturn().getResponse().getContentAsString();
        JsonNode created = mapper.readTree(response);
        long orderId = created.get("id").asLong();
        assertThat(items.count()).isEqualTo(1);
        var persisted = items.findAll().get(0);
        assertThat(persisted.getQuantity()).isEqualTo(2);
        assertThat(persisted.getOrder().getId()).isEqualTo(orderId);
        assertThat(persisted.getProduct().getId()).isEqualTo(productId);
        // Separate HTTP requests after creation prove retrieval rather than echoing input.
        mvc.perform(get("/orders/" + orderId)).andExpect(status().isOk())
            .andExpect(jsonPath("$.orderItems[0].id").isNumber())
            .andExpect(jsonPath("$.orderItems[0].quantity").value(2))
            .andExpect(jsonPath("$.orderItems[0].product.name").value("Integration Product"));
        mvc.perform(get("/orders")).andExpect(status().isOk())
            .andExpect(jsonPath("$[0].orderItems[0].quantity").value(2));
        mvc.perform(get("/products")).andExpect(status().isOk())
            .andExpect(jsonPath("$[0].orderItems").doesNotExist());
        mvc.perform(get("/customers")).andExpect(status().isOk())
            .andExpect(jsonPath("$[0].orders[0].orderItems[0].quantity").value(2));
    }

    @Test
    void rejectsInvalidNestedItemsWithoutSaving() throws Exception {
        for (String list : new String[]{
            "[{\"productId\":" + productId + ",\"quantity\":0}]",
            "[{\"productId\":" + productId + "}]",
            "[{\"quantity\":2}]", "[null]", "null"
        }) {
            mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(request(list)))
                .andExpect(status().isBadRequest());
        }
        assertThat(orders.count()).isZero();
        assertThat(items.count()).isZero();
    }

    @Test
    void missingProductDoesNotPersistPartialOrder() throws Exception {
        mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON)
            .content(request("[{\"productId\":" + productId + ",\"quantity\":1},{\"productId\":999999,\"quantity\":1}]")))
            .andExpect(status().isNotFound());
        assertThat(orders.count()).isZero();
        assertThat(items.count()).isZero();
    }
    @Test
    void duplicateCustomerEmailReturnsConflictWithoutSqlDetails() throws Exception {
        mvc.perform(post("/customers").contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Duplicate\",\"email\":\"integration@example.com\"}"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.message").value("Data conflicts with an existing record or database constraint"));
        assertThat(customers.count()).isEqualTo(1);
    }

}
