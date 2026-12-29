package dam.es.pipeline_test;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class SmokeTest {
    
    @Autowired
    private HomeController controlador;

    @Test
    void contextLoads() throws Exception {
        assertThat(controlador).isNotNull();
    }
}
