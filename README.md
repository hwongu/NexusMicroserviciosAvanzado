# 🚀 Proyecto Nexus – Sistema de Gestión de Almacén (Microservicios Avanzados)

Este repositorio contiene el código fuente, la configuración de la base de datos y la infraestructura para el sistema **Nexus** en su versión de **Arquitectura de Microservicios Avanzada**. Este proyecto ha sido diseñado como material educativo y de ejemplo para clases universitarias, demostrando cómo construir un ecosistema distribuido robusto implementando patrones avanzados de la industria.

El sistema implementa:
* **Mantenimientos (CRUD) Desacoplados:** Gestión de Usuarios y Catálogo en servicios independientes.
* **Transacciones:** Registro de ingresos a almacén consumiendo servicios de catálogo y seguridad de forma interna.
* **Descubrimiento de Servicios (Service Discovery):** Implementación de un servidor **Eureka** para el registro y localización dinámica de los microservicios sin depender de IPs estáticas.
* **Configuración Centralizada:** Implementación de un **Spring Cloud Config Server** para administrar los archivos `.properties` de todo el ecosistema desde un solo lugar.
* **Tolerancia a Fallos:** Implementación de **Circuit Breakers (Resilience4j)** para evitar fallos en cascada entre microservicios.
* **Enrutamiento Centralizado:** Un API Gateway que actúa como punto de entrada único y balanceador de carga para el frontend.

---

## 📁 Estructura del Repositorio

El proyecto está dividido en cinco grandes módulos principales:

### 🗄️ 1_DataBase (Persistencia Efímera)
Contiene la infraestructura de datos dockerizada para el ambiente de desarrollo.
* Aloja un archivo `docker-compose.yml` diseñado con el patrón *Database per Service*. Levanta tres instancias aisladas de **PostgreSQL 18** (Seguridad, Catálogo e Ingresos) y ejecuta los scripts SQL de inicialización. 

### ☕ 2_BackEnd (Lógica de Negocio y Ecosistema Spring)
Contiene el núcleo del sistema dividido en 6 proyectos independientes construidos con **Java 21** y **Spring Boot 4.0.5**.
* **NexusEurekaServerMs:** Servidor de descubrimiento de servicios (Service Registry).
* **NexusConfigServerMs:** Servidor de configuración centralizada. Contiene los archivos `.properties` de todo el ecosistema.
* **NexusSeguridadMs:** Microservicio encargado del IAM y gestión de usuarios.
* **NexusCatalogoMs:** Microservicio encargado de los productos y categorías.
* **NexusIngresoMs:** Microservicio de operaciones transaccionales.
* **NexusGatewayMs:** API Gateway construido con Spring Cloud Gateway para centralizar el enrutamiento.

### 💻 3_FrontEnd (Interfaz de Usuario)
Contiene la aplicación cliente con la que interactúan los usuarios finales.
* **NexusFrontEnd:** Proyecto Single Page Application (SPA) desarrollado en **Angular 19**.

### 🐳 4_Infraestructure (Despliegue Full-Stack)
Contiene los directorios de destino donde se unifican todos los artefactos para levantar la infraestructura completa mediante Docker Compose con **arranque escalonado (Staggered Startup)**.
* **NexusInfraestructura\backend:** Contiene las carpetas para alojar los `.jar` (`deploy_catalogo`, `deploy_seguridad`, `deploy_ingresos`, `deploy_gateway`, `deploy_eureka`, `deploy_config`) y la carpeta `config-repo` con las propiedades centralizadas.
* **NexusInfraestructura\frontend:** Carpeta de destino para los archivos estáticos compilados del frontend en Angular.

### 🧪 5_Test (Pruebas de API)
Contiene las colecciones y entornos preconfigurados para validar los endpoints del ecosistema de manera independiente.
* **Postman:** Directorio que aloja los archivos JSON exportados listos para ser importados en tu cliente HTTP.

---

## ⚠️ Reglas de Oro (Para desarrollo y despliegue)

Para garantizar que el entorno funcione correctamente, el orden de ejecución es fundamental:

1.  **La Base de Datos manda:** Los contenedores de bases de datos deben estar encendidos antes de probar los microservicios desde tu IDE.
2.  **Orden Estricto de Inicio (Ejecución en IDE):** Para probar y depurar los microservicios localmente desde tu entorno de desarrollo (IntelliJ, Eclipse, etc.), es **obligatorio** iniciarlos en la siguiente secuencia para evitar errores de conexión:
    * 1️⃣ `NexusEurekaServerMs` (Esperar a que levante)
    * 2️⃣ `NexusConfigServerMs` (Provee las configuraciones)
    * 3️⃣ `NexusSeguridadMs`
    * 4️⃣ `NexusCatalogoMs`
    * 5️⃣ `NexusIngresoMs` (Depende de Catálogo y Seguridad)
    * 6️⃣ `NexusGatewayMs` (El último en entrar, enruta a todos)
3.  **Aislamiento de Entornos:** No puedes tener levantada la base de datos de la carpeta `1_DataBase` al mismo tiempo que intentas levantar toda la infraestructura desde `4_Infraestructure` (habrá colisión de puertos).
4.  **Construcción independiente:** Asegúrate de compilar los 6 proyectos del backend (generando sus respectivos `.jar`) y el frontend antes de intentar el despliegue final con Docker Compose.

---

## 🚀 Guía de Ejecución Paso a Paso

### 🗄️ Fase 0: Levantar las Bases de Datos (Ambiente de Desarrollo)
1. Navega a la ruta: `1_DataBase`
2. Levanta las bases de datos ejecutando: `docker-compose up -d`
3. Antes de pasar a la Fase 3, asegúrate de destruir este entorno ejecutando: `docker-compose down -v`

### ☕ Fase 1: Compilar el Ecosistema Backend (Java 21)
1. Navega a la ruta: `2_BackEnd`
2. Entra a la carpeta de cada uno de los **6 proyectos** y genera el empaquetado ejecutando en cada uno:
   `mvn clean install`
3. Identifica el archivo `.jar` generado dentro de la carpeta `target/` de cada proyecto.

### 💻 Fase 2: Compilar el Frontend (Angular 19)
1. Navega a la ruta: `3_FrontEnd\NexusFrontEnd`
2. Para generar la versión final optimizada, ejecuta el script proporcionado:
   `generar-instalador-produccion.bat`
3. Esto creará una carpeta `dist/`. Identifica el contenido dentro de la subcarpeta `NexusFrontEnd/browser`.

### 🐳 Fase 3: Preparar la Infraestructura Completa (Despliegue Total)
**⚠️ Importante:** La base de datos de la Fase 0 debe estar **detenida y destruida**.

1. **Para los Servicios Base:** Copia los `.jar` obtenidos en la Fase 1 y pégalos en sus rutas respectivas dentro de `4_Infraestructure\NexusInfraestructura\backend`:
   * El `.jar` de Eureka en la carpeta `deploy_eureka`
   * El `.jar` del Config Server en la carpeta `deploy_config`
2. **Para la Configuración:** Copia la carpeta `config-repo` (con los archivos .properties) y pégala directamente dentro de `4_Infraestructure\NexusInfraestructura\backend\config-repo`.
3. **Para los Microservicios:** Copia y pega los `.jar` restantes en `deploy_catalogo`, `deploy_seguridad`, `deploy_ingresos` y `deploy_gateway`.
4. **Para el Frontend:** Copia el contenido de `dist/NexusFrontEnd/browser` y pégalo en `4_Infraestructure\NexusInfraestructura\frontend`.
5. **Levantar el Sistema:** Navega a la carpeta raíz de la infraestructura y ejecuta:
   `docker-compose up -d`

*(Nota: El orquestador cuenta con retardos programados `sleep` para garantizar que Eureka y Config Server levanten primero. El sistema completo tardará aproximadamente 45 a 60 segundos en estar 100% operativo).*

---

## 💡 Tip Extra: Levantar Múltiples Instancias Localmente

Si necesitas levantar una instancia extra de un mismo microservicio en tu entorno de desarrollo local (por ejemplo, para probar cómo Eureka hace balanceo de carga), puedes hacerlo fácilmente desde la línea de comandos sin tener que modificar el código fuente ni el IDE.

Navega a la raíz del proyecto que deseas duplicar y ejecuta desde tu CMD:
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8084"

*(Solo cambia el número 8084 por el puerto libre que desees utilizar para esta nueva instancia).*

---

## 🧪 Pruebas del API con Postman

Para facilitar la validación del ecosistema backend de forma aislada, se han incluido scripts de prueba parametrizados. La colección cubre peticiones directas a los microservicios, al Gateway, a Eureka y al Config Server.

1. Navega a la ruta: `5_Test\Postman`.
2. Abre tu herramienta **Postman** (o Insomnia).
3. Utiliza la opción **Import** y selecciona los dos archivos incluidos:
   * `NexusMicroserviciosAvanzados.postman_collection.json` (Contiene las colecciones de peticiones).
   * `NexusMicroserviciosAvanzados_Enviroment.postman_environment.json` (Contiene las variables dinámicas).
4. **¡Muy importante!** En la esquina superior derecha de Postman, asegúrate de seleccionar el entorno `NexusMicroserviciosAvanzados_Enviroment`.
5. Ve a la vista de configuración del entorno e ingresa los valores base en la columna **Current Value** según los puertos que estés utilizando. Deberás llenar:
   * `baseUrlCatalogo`
   * `baseUrlSeguridad`
   * `baseUrlIngresoMs`
   * `baseUrlGateway`
   * `baseUrlEureka`
   * `baseUrlConfigServer`
6. Guarda los cambios del entorno. Ahora todas las peticiones se enrutarán dinámicamente.

---

## 🛠️ Stack Tecnológico

* **Backend:** Java 21, Spring Boot 4.0.5, Spring Data JPA, Lombok
* **Cloud & Patrones:** Spring Cloud Netflix Eureka, Spring Cloud Config, Spring Cloud Gateway, Resilience4j (Circuit Breaker)
* **Testing:** JUnit 5, Mockito, Postman (API Testing)
* **Frontend:** Angular 19
* **Base de Datos:** PostgreSQL 18
* **Infraestructura:** Docker & Docker Compose

---

## 👤 Autor
**Autor:** [Henry Wong](https://github.com/hwongu)  

---

## 📜 Licencia

Este proyecto está protegido por copyright © 2026 **Henry Wong**.  
Está permitido su uso únicamente con fines **educativos y académicos** en el marco de cursos universitarios.  
**Queda prohibido su uso en entornos de producción o con fines comerciales.**

---

## ⚠️ Nota

Este repositorio es un recurso de ejemplo para prácticas en clase. No está optimizado para ambientes reales ni cumple con todas las medidas de seguridad y escalabilidad requeridas en aplicaciones comerciales.

---

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)
![Spring Cloud](https://img.shields.io/badge/Spring_Cloud-6DB33F?style=for-the-badge&logo=spring)
![Maven](https://img.shields.io/badge/Maven-Build-C71A22?style=for-the-badge&logo=apachemaven)
![Angular](https://img.shields.io/badge/Angular-19-DD0031?style=for-the-badge&logo=angular)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-336791?style=for-the-badge&logo=postgresql)
![Docker](https://img.shields.io/badge/Docker-Compose-blue?style=for-the-badge&logo=docker)
![Postman](https://img.shields.io/badge/Postman-FF6C37?style=for-the-badge&logo=postman&logoColor=white)