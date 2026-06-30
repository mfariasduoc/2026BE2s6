
---

## Tecnologías y Configuración del Entorno

Para el desarrollo y validación de este sistema se configuraron las siguientes herramientas en el entorno de pruebas:
* **Java & Spring Boot:** Motor principal del backend y la lógica de negocio.
* **Maven:** Herramienta utilizada para administrar el proyecto, estructurando el código de manera estándar:
  * `src/main/java`: Código fuente de la aplicación (Entidades, Controladores y Servicios).
  * `src/test/java`: Archivos exclusivos para las pruebas unitarias.
* **JUnit y Mockito:** Librerías oficiales incorporadas en el archivo `pom.xml` para escribir las pruebas lógicas y simular de forma segura el comportamiento de los servicios y bases de datos.
* **Spring Security Test:** Extensión necesaria para recrear de manera exacta las restricciones de acceso, simular el inicio de sesión de usuarios con roles específicos y validar los mecanismos de seguridad.
* **JaCoCo:** Herramienta de medición integrada en el ciclo de construcción para supervisar qué partes del código pasaron las pruebas y generar reportes visuales de cobertura.

---

## Cobertura de Requisitos del Caso

Mediante pruebas automatizadas, se logró validar el cumplimiento de las necesidades estratégicas del Minimarket:

1. **Gestión de Carritos de Compras (`CarritoController`):** Validación completa de los endpoints de lectura e inserción de productos, asegurando el correcto aislamiento de la lógica comercial bajo peticiones web simuladas.
2. **Gestión de Inventarios (`InventarioController`):** Verificación del registro controlado de movimientos de entrada y salida de productos, asegurando que cada operación esté ligada correctamente a este.
3. **Gestión de Ventas (`VentaController` y `DetalleVentaController`):** Garantía total de que el sistema procesa de forma segura el desglose de productos, cantidades y precios facturados durante el proceso de compra.
4. **Gestión de Usuarios (`UsuarioController`):** Control estricto de accesos que valida que las operaciones sensibles del sistema (crear, editar o eliminar usuarios) requieran obligatoriamente perfiles administrativos (`ADMIN`).
5. **Seguridad y Protección de Datos (`SecurityConfig`):** Intercepción del 100% de las peticiones entrantes. Se incluyó la protección contra ataques de suplantación (CSRF) en todas las pruebas de escritura para garantizar el resguardo de la información.

---

## Resultados y Métricas de Éxito

Al ejecutar el comando de verificación en la terminal:
./mvnw clean verify