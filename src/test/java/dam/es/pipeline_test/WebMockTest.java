package dam.es.pipeline_test;

import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

@WebMvcTest(SaludoController.class)
@AutoConfigureRestTestClient
public class WebMockTest {
    
    @Autowired
    private RestTestClient restTestClient;

    @MockitoBean
    private ServicioSaludo servicioSaludo;

    @Test
    void elSaludoDeberiaDevolverMensajeDelServicio() throws Exception {
        when(servicioSaludo.saludar("Hola, Samu, ¿Qué tal?")).thenReturn("Hola, me río");
        restTestClient.get().uri("/saludo").exchange().expectBody(String.class).isEqualTo("Hola, me río");
    }
    
    @Test
    void elSaludoDeberiaDevolverValorDelSerivicio() throws Exception {
        when(servicioSaludo.valorar("5")).thenReturn("Efectivamente, era 5, muy bien");
        restTestClient.get().uri("/saludo/valorar").exchange().expectBody(String.class).isEqualTo("Efectivamente, era 5, muy bien");
    }
}
