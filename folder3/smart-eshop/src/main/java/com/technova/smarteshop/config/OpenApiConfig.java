package com.technova.smarteshop.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger Configuration.
 *
 * <p>Tự động sinh tài liệu API tại:
 * <ul>
 *   <li>Swagger UI: {@code http://localhost:8080/swagger-ui.html}</li>
 *   <li>JSON spec: {@code http://localhost:8080/v3/api-docs}</li>
 * </ul>
 *
 * @author TechNova Development Team
 */
@Configuration
public class OpenApiConfig {

    /**
     * Cấu hình OpenAPI với thông tin dự án và JWT Authentication scheme.
     *
     * @return OpenAPI bean
     */
    @Bean
    public OpenAPI smartEShopOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
            .info(new Info()
                .title("Smart E-Shop API")
                .description("RESTful API cho hệ thống thương mại điện tử Smart E-Shop - TechNova Retail.\n\n" +
                    "**Phân quyền:**\n" +
                    "- PUBLIC: Không cần token\n" +
                    "- CUSTOMER: Token với role CUSTOMER\n" +
                    "- WAREHOUSE_STAFF: Token với role WAREHOUSE_STAFF\n" +
                    "- MANAGER: Token với role MANAGER")
                .version("1.0.0")
                .contact(new Contact()
                    .name("TechNova Development Team")
                    .email("dev@technova.com")
                    .url("https://technova.com"))
                .license(new License()
                    .name("Proprietary")
                    .url("https://technova.com/license")))
            // Thêm JWT Authentication scheme toàn cục
            .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
            .components(new Components()
                .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                    .name(securitySchemeName)
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("Nhập JWT Access Token (không cần tiền tố 'Bearer ')")));
    }
}
