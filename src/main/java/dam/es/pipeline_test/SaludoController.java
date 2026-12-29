package dam.es.pipeline_test;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;



@RestController
public class SaludoController {

    private final ServicioSaludo servicioSaludo;

    public SaludoController(ServicioSaludo servicioSaludo) {
        this.servicioSaludo = servicioSaludo;
    }

    @GetMapping("/saludo")
    public String saludo() {
        return servicioSaludo.saludar("Hola, Samu, ¿Qué tal?");
    }
    
    @GetMapping("/saludo/valorar")
    public String valorar() {
        return servicioSaludo.valorar("5");
    }
    
}
