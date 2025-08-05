package com.portpolio.beach_saver_backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** OpenAPI 3.0 설정 클래스 - Swagger UI를 통한 API 문서화 - Beach-Saver 프로젝트 정보 설정 - 개발/운영 환경별 서버 설정 */
@Configuration
public class OpenApiConfig {

  @Bean
  public OpenAPI beachSaverOpenAPI() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Beach-Saver API")
                .description("부산시 해양 폐기물 관리 플랫폼 REST API")
                .version("v1.0.0")
                .contact(
                    new Contact()
                        .name("Beach-Saver Team")
                        .email("contact@beach-saver.com")
                        .url("https://github.com/beach-saver"))
                .license(
                    new License().name("MIT License").url("https://opensource.org/licenses/MIT")))
        .servers(
            List.of(
                new Server().url("http://localhost:8080").description("개발 서버"),
                new Server().url("https://api.beach-saver.com").description("운영 서버")));
  }
}
