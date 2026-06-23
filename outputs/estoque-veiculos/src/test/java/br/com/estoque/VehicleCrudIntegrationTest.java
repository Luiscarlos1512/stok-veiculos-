package br.com.estoque;

import br.com.estoque.repository.BrandRepository;
import br.com.estoque.repository.VehicleModelRepository;
import br.com.estoque.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class VehicleCrudIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired VehicleRepository vehicleRepository;
    @Autowired VehicleModelRepository modelRepository;
    @Autowired BrandRepository brandRepository;

    @BeforeEach
    void cleanDatabase() {
        vehicleRepository.deleteAll();
        modelRepository.deleteAll();
        brandRepository.deleteAll();
    }

    @Test
    void shouldCompleteVehicleCrudAndApplyFilters() throws Exception {
        long brandId = createBrand("Toyota");
        long modelId = createModel("Corolla", brandId);

        String createResponse = mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicleJson(modelId, "AVAILABLE", "129900.00", 31000)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.brandName").value("Toyota"))
                .andExpect(jsonPath("$.modelName").value("Corolla"))
                .andReturn().getResponse().getContentAsString();

        long vehicleId = extractId(createResponse);

        mockMvc.perform(get("/api/vehicles")
                        .param("brandId", String.valueOf(brandId))
                        .param("status", "AVAILABLE")
                        .param("minPrice", "100000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        mockMvc.perform(put("/api/vehicles/{id}", vehicleId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicleJson(modelId, "SOLD", "125000.00", 31500)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SOLD"))
                .andExpect(jsonPath("$.mileage").value(31500));

        mockMvc.perform(delete("/api/vehicles/{id}", vehicleId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/vehicles/{id}", vehicleId))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectInvalidVehicle() throws Exception {
        mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"modelId":null,"year":1800,"color":"","price":0,"mileage":-1,"status":null}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Dados invalidos"))
                .andExpect(jsonPath("$.fields.modelId").exists())
                .andExpect(jsonPath("$.fields.price").exists());
    }

    private long createBrand(String name) throws Exception {
        String response = mockMvc.perform(post("/api/brands")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return extractId(response);
    }

    private long createModel(String name, long brandId) throws Exception {
        String response = mockMvc.perform(post("/api/models")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"brandId\":" + brandId + "}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return extractId(response);
    }

    private String vehicleJson(long modelId, String status, String price, long mileage) {
        return """
                {"modelId":%d,"year":2022,"color":"Prata","price":%s,"mileage":%d,"status":"%s"}
                """.formatted(modelId, price, mileage, status);
    }

    private long extractId(String json) {
        int start = json.indexOf("\"id\":") + 5;
        int end = json.indexOf(',', start);
        return Long.parseLong(json.substring(start, end));
    }
}
