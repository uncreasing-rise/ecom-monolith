package com.example.ecommercecore.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    public static final String BEARER_KEY = "BearerAuth";

    @Bean
    public OpenAPI ecommerceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Ecommerce Core API")
                        .description("REST API cho hệ thống Ecommerce (Auth, Users, Products, Orders, ...)")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Ecommerce Team")
                                .email("support@example.com")
                                .url("https://example.com"))
                        .license(new License().name("MIT")))
                .externalDocs(new ExternalDocumentation()
                        .description("Tài liệu thêm")
                        .url("https://example.com/docs"))
                .components(new Components()
                        .addSecuritySchemes(BEARER_KEY, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Dán Access Token vào đây: **Bearer &lt;token&gt;**")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_KEY));
    }

    // =================================================================
    // == BEAN MỚI ĐỂ CẤU HÌNH UTF-8 TOÀN CỤC CHO SWAGGER UI ==
    // =================================================================
    @Bean
    public OpenApiCustomizer globalHeaderOpenApiCustomizer() {
        return openApi -> {
            // Duyệt qua tất cả các đường dẫn (paths) trong định nghĩa OpenAPI
            openApi.getPaths().values().forEach(pathItem ->
                    // Duyệt qua tất cả các operation (GET, POST, PUT, DELETE...)
                    pathItem.readOperations().forEach(operation -> {
                        // Duyệt qua tất cả các response của mỗi operation
                        operation.getResponses().values().forEach(response -> {
                            // Lấy content của response (ví dụ: application/json)
                            Content content = response.getContent();
                            if (content != null) {
                                // Lấy media type của application/json
                                MediaType mediaType = content.get(org.springframework.http.MediaType.APPLICATION_JSON_VALUE);
                                if (mediaType != null) {
                                    // Xóa key cũ "application/json"
                                    content.remove(org.springframework.http.MediaType.APPLICATION_JSON_VALUE);
                                    // Thêm key mới "application/json;charset=UTF-8" với cùng giá trị
                                    content.addMediaType("application/json;charset=UTF-8", mediaType);
                                }
                            }
                        });
                    })
            );
        };
    }
    // =================================================================

    // Phân nhóm API theo prefix (giúp Swagger UI gọn gàng)
    @Bean
    public GroupedOpenApi authApi() {
        return GroupedOpenApi.builder()
                .group("auth")
                .pathsToMatch("/api/auth/**")
                .build();
    }

    @Bean
    public GroupedOpenApi userApi() {
        return GroupedOpenApi.builder()
                .group("users")
                .pathsToMatch("/api/users/**")
                .build();
    }

    @Bean
    public GroupedOpenApi productApi() {
        return GroupedOpenApi.builder()
                .group("products")
                .pathsToMatch("/api/products/**")
                .build();
    }

    @Bean
    public GroupedOpenApi customerApi() {
        return GroupedOpenApi.builder()
                .group("customers")
                .pathsToMatch("/api/customers/**")
                .build();
    }

    @Bean
    public GroupedOpenApi shopApi() {
        return GroupedOpenApi.builder()
                .group("shops")
                .pathsToMatch("/api/shops/**")
                .build();
    }
}