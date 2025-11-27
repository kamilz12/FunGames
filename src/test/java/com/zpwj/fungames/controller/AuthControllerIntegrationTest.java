package com.zpwj.fungames.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@SuppressWarnings("unused")
class AuthControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void register_then_useToken_forProtectedEndpoint() throws Exception {
        // 1) Register a new user
        String username = "integuser" + System.currentTimeMillis();
        String password = "pass123";
        String registerJson = String.format("{\"username\":\"%s\",\"password\":\"%s\",\"confirmPassword\":\"%s\"}", username, password, password);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> regEntity = new HttpEntity<>(registerJson, headers);

        ResponseEntity<Map> regResp = restTemplate.postForEntity("/api/auth/register", regEntity, Map.class);
        assertEquals(HttpStatus.CREATED, regResp.getStatusCode());
        assertNotNull(regResp.getBody());
        assertTrue(regResp.getBody().containsKey("token"));

        String token = (String) regResp.getBody().get("token");
        assertNotNull(token);

        // 2) Use token to access protected endpoint
        HttpHeaders authHeaders = new HttpHeaders();
        authHeaders.setBearerAuth(token);
        HttpEntity<Void> authEntity = new HttpEntity<>(authHeaders);

        ResponseEntity<String> gamesResp = restTemplate.exchange("/api/games", HttpMethod.GET, authEntity, String.class);
        assertEquals(HttpStatus.OK, gamesResp.getStatusCode());
        assertNotNull(gamesResp.getBody());

        // parse JSON and assert structure contains either `content` (page) or is a list
        String body = gamesResp.getBody();
        try {
            Map page = objectMapper.readValue(body, new TypeReference<Map>() {
            });
            assertTrue(page.containsKey("content"));
            Object content = page.get("content");
            assertTrue(content instanceof List);
            // if list is not empty, check fields on first element
            List<?> list = (List<?>) content;
            if (!list.isEmpty()) {
                Object first = list.get(0);
                assertTrue(first instanceof Map);
                Map<?, ?> firstMap = (Map<?, ?>) first;
                assertTrue(firstMap.containsKey("id"));
                assertTrue(firstMap.containsKey("title"));
            }
        } catch (JsonMappingException e) {
            // maybe the response is a direct list
            List<Map> list = objectMapper.readValue(body, new TypeReference<List<Map>>() {
            });
            assertNotNull(list);
            if (!list.isEmpty()) {
                Map<String, Object> first = list.get(0);
                assertTrue(first.containsKey("id"));
                assertTrue(first.containsKey("title"));
            }
        }
    }

    @Test
    void register_then_login_returnsToken() throws Exception {
        String username = "integuser" + System.currentTimeMillis();
        String password = "pass123";
        String registerJson = String.format("{\"username\":\"%s\",\"password\":\"%s\",\"confirmPassword\":\"%s\"}", username, password, password);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> regEntity = new HttpEntity<>(registerJson, headers);

        ResponseEntity<Map> regResp = restTemplate.postForEntity("/api/auth/register", regEntity, Map.class);
        assertEquals(HttpStatus.CREATED, regResp.getStatusCode());

        // Now perform login
        String loginJson = String.format("{\"username\":\"%s\",\"password\":\"%s\"}", username, password);
        HttpEntity<String> loginEntity = new HttpEntity<>(loginJson, headers);
        ResponseEntity<Map> loginResp = restTemplate.postForEntity("/api/auth/login", loginEntity, Map.class);

        assertEquals(HttpStatus.OK, loginResp.getStatusCode());
        assertNotNull(loginResp.getBody());
        // login endpoint returns AuthResponse (token, username, roles)
        assertTrue(loginResp.getBody().containsKey("token"));
    }
}
