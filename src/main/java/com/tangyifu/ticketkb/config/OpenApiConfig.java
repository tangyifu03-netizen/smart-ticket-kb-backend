package com.tangyifu.ticketkb.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI smartTicketOpenApi() {
        return new OpenAPI().info(new Info()
                .title("智能工单与知识库平台 API")
                .version("1.0.0")
                .description("Spring Boot 后端服务：工单流转、知识库、JWT 权限、Redis 缓存与接口文档。"));
    }
}
