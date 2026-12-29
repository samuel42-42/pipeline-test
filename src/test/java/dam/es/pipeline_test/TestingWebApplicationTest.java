package dam.es.pipeline_test;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest
@AutoConfigureRestTestClient
public class TestingWebApplicationTest {
    
    @Autowired
    private RestTestClient restTestClient;

    @Test
    void elSaludoDeberiDevolverMensajePorDefecto() {
        restTestClient.get().uri("/").exchange().expectBody(String.class).isEqualTo("Hola, Samuel");
    }
}
