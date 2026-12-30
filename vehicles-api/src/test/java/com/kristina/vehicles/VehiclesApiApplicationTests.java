package com.kristina.vehicles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.kristina.vehicles.client.maps.MapsClient;
import com.kristina.vehicles.client.prices.PriceClient;
import com.kristina.vehicles.domain.car.CarRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * Tests the whole application with a real database. Only the other services are mocked.
 */
@SpringBootTest(properties = {"spring.security.user.password=test-password",
        "spring.datasource.url=jdbc:h2:mem:application-tests"})
@AutoConfigureMockMvc
class VehiclesApiApplicationTests {

    private static final String CAR = """
            {"condition": "USED",
             "details": {"body": "sedan", "model": "Impala", "manufacturer": {"code": 101}, "mileage": 32280},
             "location": {"lat": 40.73061, "lon": -73.935242}}""";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CarRepository repository;

    @MockitoBean
    private PriceClient priceClient;

    @MockitoBean
    private MapsClient mapsClient;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        given(priceClient.getPrice(any())).willReturn("USD 100");
        given(mapsClient.getAddress(any())).willAnswer(call -> call.getArgument(0));
    }

    @Test
    void createReadUpdateAndDelete() throws Exception {
        String url = "/cars/" + createCar();

        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(jsonPath("$.price", is("USD 100")))
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andExpect(jsonPath("$.modifiedAt", notNullValue()))
                .andExpect(jsonPath("$.details.manufacturer.name", is("Chevrolet")));
        mvc.perform(json(put(url), CAR.replace("sedan", "coupe")).with(login())).andExpect(status().isOk())
                .andExpect(jsonPath("$.details.body", is("coupe")))
                .andExpect(jsonPath("$.details.manufacturer.name", is("Chevrolet")));
        mvc.perform(head("/cars")).andExpect(status().isOk());
        mvc.perform(get("/cars")).andExpect(jsonPath("$._embedded.carList.size()", is(1)));
        mvc.perform(delete(url).with(login())).andExpect(status().isNoContent());
        mvc.perform(get(url)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.httpStatus", is("NOT_FOUND")));
    }

    @Test
    void changesNeedALogin() throws Exception {
        String url = "/cars/" + createCar();

        mvc.perform(json(post("/cars"), CAR)).andExpect(status().isUnauthorized());
        mvc.perform(json(put(url), CAR)).andExpect(status().isUnauthorized());
        mvc.perform(delete(url)).andExpect(status().isUnauthorized());
        mvc.perform(delete(url).with(httpBasic("admin", "wrong"))).andExpect(status().isUnauthorized());
        assertThat(repository.count()).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/h2-console", "/actuator/env", "/something-else"})
    void otherPagesNeedALogin(String url) throws Exception {
        mvc.perform(get(url)).andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/actuator/health", "/swagger-ui/index.html", "/v3/api-docs"})
    void healthAndDocsArePublic(String url) throws Exception {
        mvc.perform(get(url)).andExpect(status().isOk());
    }

    @Test
    void requestCannotSetFieldsManagedByTheServer() throws Exception {
        int existing = createCar();
        String request = CAR.replaceFirst("\\{", "{\"id\": " + existing
                + ", \"price\": \"USD 1\", \"createdAt\": \"2000-01-01T00:00:00\",");

        String response = mvc.perform(json(post("/cars"), request).with(login())).andExpect(status().isCreated())
                .andExpect(jsonPath("$.price", nullValue()))
                .andReturn().getResponse().getContentAsString();

        assertThat(JsonPath.<Integer>read(response, "$.id")).isNotEqualTo(existing);
        assertThat(JsonPath.<String>read(response, "$.createdAt")).doesNotStartWith("2000");
        assertThat(repository.count()).isEqualTo(2);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            "code": 101      | "code": 999      | Unknown manufacturer
            {"code": 101}    | {}               | details.manufacturer.code
            "sedan"          | ""               | details.body
            32280            | -1               | details.mileage
            40.73061         | 91               | location.lat
            """)
    void invalidCarsAreRejected(String valid, String invalid, String message) throws Exception {
        mvc.perform(json(post("/cars"), CAR.replace(valid, invalid)).with(login()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString(message)));
        assertThat(repository.count()).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "not json", "{\"condition\": \"USED\", \"details\": null, \"location\": null}"})
    void brokenRequestsAreRejected(String body) throws Exception {
        mvc.perform(json(post("/cars"), body).with(login())).andExpect(status().isBadRequest());
    }

    private int createCar() throws Exception {
        return JsonPath.read(mvc.perform(json(post("/cars"), CAR).with(login())).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.id");
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private static RequestPostProcessor login() {
        return httpBasic("admin", "test-password");
    }
}
