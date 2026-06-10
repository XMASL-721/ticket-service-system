package com.ticket.common.swagger;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.*;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spi.service.contexts.SecurityContext;
import springfox.documentation.spring.web.plugins.Docket;

import java.util.Collections;
import java.util.List;

/**
 * Knife4j / Swagger 文档配置
 * <p>
 * 各服务引入 ticket-common-swagger 后自动生效
 * 访问地址：http://host:port/doc.html
 */
@Configuration
public class SwaggerConfig {

    @Value("${spring.application.name:ticket-service}")
    private String serviceName;

    @Value("${swagger.base-package:com.ticket}")
    private String basePackage;

    @Bean
    public Docket createRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage(basePackage))
                .paths(PathSelectors.any())
                .build()
                .securitySchemes(securitySchemes())
                .securityContexts(securityContexts());
    }

    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title(serviceName + " API文档")
                .description("票务平台 - " + serviceName)
                .version("1.0.0")
                .contact(new Contact("Ticket Platform", "", ""))
                .build();
    }

    /** 全局 Token 认证参数 */
    private List<SecurityScheme> securitySchemes() {
        return Collections.singletonList(
                new ApiKey("Authorization", "Authorization", "header")
        );
    }

    /** 全局认证上下文（所有接口自动携带Token） */
    private List<SecurityContext> securityContexts() {
        return Collections.singletonList(
                SecurityContext.builder()
                        .securityReferences(defaultAuth())
                        .forPaths(PathSelectors.regex("^(?!/auth).*$"))
                        .build()
        );
    }

    private List<SecurityReference> defaultAuth() {
        AuthorizationScope scope = new AuthorizationScope("global", "全局Token");
        return Collections.singletonList(
                new SecurityReference("Authorization", new AuthorizationScope[]{scope})
        );
    }
}
