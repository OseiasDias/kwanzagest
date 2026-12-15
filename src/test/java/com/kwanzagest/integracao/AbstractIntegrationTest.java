package com.kwanzagest.integracao;

import com.kwanzagest.configuracao.TestContainersConfig;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestContainersConfig.class)
public abstract class AbstractIntegrationTest {
    // Classe base para testes de integração.
    // O Spring Boot arranca a aplicação completa com o PostgreSQL do Testcontainers.
}