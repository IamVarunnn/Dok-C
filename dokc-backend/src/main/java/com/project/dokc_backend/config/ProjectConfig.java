
package com.project.dokc_backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProjectConfig {

    @Bean
    public OpenAPI openAPI() {

        return new OpenAPI()
                .info(
                        new Info()
                                .title("Dok-C - RAG Powered AI ChatBot")
                                .description(
                                        "A RAG-based chatbot that allows users to upload multiple documents, " +
                                                "ask questions across all uploaded documents or a specific document, " +
                                                "and receive context-aware, document-grounded answers."
                                )
                                .version("1.0.0")
                );
    }
}
