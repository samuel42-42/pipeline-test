# pipeline-test
Repositorio de pruebas: Se crea una API mínima con un pipeline CI/CD completo.

## Flujo
``` mermaid
flowchart LR
A[commit] --> B[Jenkins detecta el commit] --> C[Tests] --> D{¿Pasa los tests?}
D --> |Sí| E[Empaquetado] --> G{¿Empaquetación correcta?}
	G --> |Sí| H[Creación de imagen docker] --> I{¿Imagen creada?}
		I --> |Sí| J[Despliegue en kubernetes] --> K{¿Contenedores Actualizados correctamente?}
			K --> |Sí| L["Pipeline completado<br>Nueva Versión desplegada"]
			K --> |No| M[Deshacer cambios] --> F
		I --> |No| F 
	G --> |No| F 
D --> |No| F[Pipeline Fallido]
```

## Tecnologías usadas
Java 25, Spring Boot(Muy básico), maven, Docker, Kubernetes(con minikube) y Jenkins.

## Qué realiza
- un commit con cambios se despliega solo, Jenkins comprueba si hay un nuevo commit cada 5 minutos.
- Cualquier error durante el pipeline no despliega y la versión antigua sigue activa.
- La API sigue funcionando sin donwtime durante el despliegue.
- rollback automático a la versión antigua si el despliegue falla.

## Cómo replicarlo
Inicializamos un nuevo proyecto con maven y un wrapper de spring boot, esto es importante porque Jenkins lo necesita para realizar los tests y crear los paquetes, yo lo saqué de esta guía: <https://start.spring.io/#!type=gradle-project&packaging=jar&jvmVersion=17&groupId=com.example&artifactId=testing-web&name=testing-web&packageName=com.example.testingweb&dependencies=web,spring-restclient>.

Se crea una API mínima con Spring Boot, en mi caso, un pequeño mensaje que se muestra en el cliente http. Tras crear la API, deberemos crear un archivo yaml para el servicio de kubernetes en minikube que albergará el cliente http de spring boot, indicando su tipo(en mi caso NodePort), el selector(de qué app de deployment de kubernetes recibe la imagen del contenedor) y los puertos. También hara falta otro archivo yaml para las especificaciones del despliegue de las nuevas versiones en los clústers, en este se especifican las replicas del contenedor que se van a crear(esto permite que si por ejemplo una réplica dejara de funcionar, otra evitaría que el servicio se inhabilitara y el cliente http no diera respuesta en consecuencia) y la imagen del contenedor. En el Jenkinsfile es importante especificar que se añada la imagen del nuevo contenedor a minikube mediante el siguiente comando:
```
minikube image load <nombre-de-imagen>
```

Una vez hecho todo esto, creamos el Jenkinsfile en la raíz del proyecto. El jenkinsfile realiza el pipeline CI/CD mediante stages, en cada stage se indicará que haga un proceso distinto del despliegue, teniendose como mínimo, para asegurarnos de que todas las fases funcionan correctamente; testing, generación del paquete, construcción de la imagen del paquete con docker y despliegue en kubernetes. Si queremos que Jenkins realice los pipelines él solo tras cada commit, se puede realizar mediante la especificación de tiempo del trigger pollSCM. Es importante indicar que agente se usa en el Jenkinsfile ya que windows y linux tienen diferencias en la ejecución de los comandos, en windows se usa bat y en linux se usa sh. Mi proyecto usa Jenkins en windows.

Para crear la imagen con docker, se debe indicar el nombre de la imagen, su versión(en mi jenkinsfile está automatizado con el número de la build del pipeline) y desde qué directorio se crea la imagen, usualmente suele ponerse '.' para indicarse que es en el mismo directorio.
Ejemplo de cómo se construye una imagen con docker
```
bat 'docker build -t pipeline-test:v%BUILD_NUMBER% .'
```

## Decisiones y límites
El trigger Poll SCM con Jenkins es una alternativa a los webhooks ya que mi repositorio era local, pero resulta más útil configurar un webhook para los repositorios en github, así Jenkins realizará el pipeline nada más se realice el push al repositorio remoto. Integré un apartado en el Jenkinsfile para que me envíe un correo si el pipeline falla, es importante remarcar que se debe configurar el correo en una variable de entorno de Jenkins para evitar exponer información sencilla y también resulta necesario configurar un servidor smtp para que Jenkins pueda hacerte llegar los correos. El repositorio durante toda la realización del proyecto es local y no cuenta con ningún tipo de servidor http donde funcionan los kubernetes, todo es en mi ordenador, por eso uso minikube y el cliente generado con el mismo es http.
