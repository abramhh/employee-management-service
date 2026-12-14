package com.babel.employee.config;

import com.babel.employee.dto.response.ErrorResponse;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomiser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.babel.employee.constants.OpenApiConstants.API_DESCRIPTION;
import static com.babel.employee.constants.OpenApiConstants.API_TITLE;
import static com.babel.employee.constants.OpenApiConstants.API_VERSION;
import static com.babel.employee.constants.OpenApiConstants.CONTACT_NAME;
import static com.babel.employee.constants.OpenApiConstants.CONTACT_URL;

/**
 * General information of the OpenAPI document served at {@code /v3/api-docs} and {@code /swagger-ui.html}.
 */
@Configuration
public class OpenApiConfig {

    private static final String INTERNAL_SERVER_ERROR = "500";
    private static final String ERROR_RESPONSE_SCHEMA_REF =
            "#/components/schemas/" + ErrorResponse.class.getSimpleName();

    @Bean
    public OpenAPI employeeManagementOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title(API_TITLE)
                        .description(API_DESCRIPTION)
                        .version(API_VERSION)
                        .contact(new Contact()
                                .name(CONTACT_NAME)
                                .url(CONTACT_URL)));
    }

    /**
     * Documents the generic 500 response on every operation instead of repeating it in each endpoint.
     */
    @Bean
    public OpenApiCustomiser internalServerErrorResponseCustomiser() {
        ApiResponse internalServerError = new ApiResponse()
                .description("Unexpected error; the body never includes internal details")
                .content(new Content().addMediaType(org.springframework.http.MediaType.APPLICATION_JSON_VALUE,
                        new MediaType().schema(new Schema<ErrorResponse>().$ref(ERROR_RESPONSE_SCHEMA_REF))));

        return openApi -> openApi.getPaths().values().forEach(pathItem ->
                pathItem.readOperations().forEach(operation ->
                        operation.getResponses().putIfAbsent(INTERNAL_SERVER_ERROR, internalServerError)));
    }
}
