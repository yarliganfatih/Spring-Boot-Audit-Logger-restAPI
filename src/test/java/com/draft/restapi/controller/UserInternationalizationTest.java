package com.draft.restapi.controller;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Objects;

@SuppressWarnings("null")
@Sql(scripts = {"classpath:db/sql/insert-user-data.sql" }, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = {"classpath:db/sql/insert-user-data-rollback.sql" }, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
public class UserInternationalizationTest extends BaseIntegrationTest {

    @ParameterizedTest(name = "testDeleteUser_SuccessMessage {0}")
    @CsvSource({
            "     , User deleted successfully.", // default language (English)
            "en-US, User deleted successfully.",
            "tr-TR, Kullanıcı başarıyla silindi."
    })
    @WithMockUser(username = "user", roles = { "user" })
    public void testDeleteUser_SuccessMessage(String acceptLanguage, String expectedMessage) throws Exception {
        Integer userId = 2;
        mockMvc.perform(delete("/api/users/" + userId) // soft-delete
                .header("Accept-Language", Objects.toString(acceptLanguage, "")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(expectedMessage)); // success.user.deleted
    }

    @ParameterizedTest(name = "testGetUser_caseValidationError {0}")
    @CsvSource({
            "     , Invalid parameter type provided in the request., Invalid value for parameter; expected type: Integer",
            "en-US, Invalid parameter type provided in the request., Invalid value for parameter; expected type: Integer",
            "tr-TR, İstek parametresi türü geçersiz., Parametre değeri geçersiz; beklenen veri tipi: Integer"
    })
    @WithMockUser(username = "user", roles = { "user" })
    public void testGetUser_caseValidationError(String acceptLanguage, String expectedMessage, String expectedValidationError) throws Exception {
        String userId = "abc"; // invalid type, should be Integer
        mockMvc.perform(get("/api/users/" + userId)
                .header("Accept-Language", Objects.toString(acceptLanguage, "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(expectedMessage)) // error.type-mismatch
                .andExpect(jsonPath("$.validationErrors[0].message").value(expectedValidationError)); // validation.type-mismatch
    }

    @ParameterizedTest(name = "testUpdateUser_caseDefaultValidationError {0}")
    @CsvSource({
            "     , Validation failed for the request. Please check the provided data., size must be between 3 and 320",
            "en-US, Validation failed for the request. Please check the provided data., size must be between 3 and 320",
            "tr-TR, İstek doğrulanamadı. Lütfen gönderilen verileri kontrol edin., uzunluk 3 ile 320 arasında olmalıdır"
    })
    @WithMockUser(username = "user", roles = { "user" })
    public void testUpdateUser_caseDefaultValidationError(String acceptLanguage, String expectedMessage, String expectedValidationError) throws Exception {
        String email = ""; // because of size < 3
        String username = "updatedUser";
        Integer userId = 2;

        mockMvc.perform(patch("/api/users/" + userId)
                .header("Accept-Language", Objects.toString(acceptLanguage, ""))
                .contentType(MediaType.APPLICATION_JSON)
                .content(createUserJson(email, username, null)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(expectedMessage)) // error.request-rejected (DEFAULT_MESSAGE_KEY)
                .andExpect(jsonPath("$.validationErrors[0].message").value(expectedValidationError)); // javax.validation.constraints.Size.message
    }

    @ParameterizedTest(name = "testCreateUser_caseCustomValidationError {0}")
    @CsvSource(value = {
            "     ; Validation failed for the request. Please check the provided data.; Username can only contain letters, numbers, and underscores",
            "en-US; Validation failed for the request. Please check the provided data.; Username can only contain letters, numbers, and underscores",
            "tr-TR; İstek doğrulanamadı. Lütfen gönderilen verileri kontrol edin.; Kullanıcı adı yalnızca harf, rakam ve alt çizgi içerebilir"
    }, delimiter = ';') // used semicolon as delimiter to avoid issues with commas in messages
    @WithMockUser(username = "user", roles = { "user" })
    public void testCreateUser_caseCustomValidationError(String acceptLanguage, String expectedMessage, String expectedValidationError) throws Exception {
        String email = "createdUser@example.com";
        String username = "created-user"; // because of using hyphen which is invalid pattern
        String password = "createdUser123";

        mockMvc.perform(post("/api/users")
                .header("Accept-Language", Objects.toString(acceptLanguage, ""))
                .contentType(MediaType.APPLICATION_JSON)
                .content(createUserJson(email, username, password)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(expectedMessage)) // error.request-rejected (DEFAULT_MESSAGE_KEY)
                .andExpect(jsonPath("$.validationErrors[0].message").value(expectedValidationError)); // validation.username.pattern
    }
}