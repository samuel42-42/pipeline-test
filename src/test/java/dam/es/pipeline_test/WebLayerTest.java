package dam.es.pipeline_test;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.client.RestTestClient;

@WebMvcTest(HomeController.class)
@AutoConfigureRestTestClient
public class WebLayerTest {
    
    @Autowired
    private RestTestClient restTestClient;

    @Test
    void elSaludoDeberiaDevolverMensajePorDefecto() {
        restTestClient.get().uri("/").exchange().expectBody(String.class).isEqualTo("Hola, Samuel");
    }
}
