package dam.es.pipeline_test;

import org.springframework.stereotype.Service;

@Service
public class ServicioSaludo {
	public String saludar(String saludo) {
		return saludo;
	}

	public String valorar(String valor) {
		return valor;
	}
}