# Sistema de Registro de Practicas Profesionales

Proyecto de la asignatura Desarrollo de Software Web II (IF205), Evaluacion Unidad 3.

Aplicacion web que permite a un colegio tecnico profesional gestionar el registro
de las practicas profesionales de sus estudiantes egresados. El sistema ofrece dos
perfiles de acceso con permisos distintos y registra en una bitacora de auditoria
cada cambio realizado sobre los datos.

## Integrantes

- Sofia Benavente Brantes
- Mixiu Perez Iriarte

## Perfiles y permisos

| Perfil     | Agregar | Leer           | Actualizar | Eliminar |
|------------|---------|----------------|------------|----------|
| Estudiante | Si      | Solo las suyas | No         | No       |
| Profesor   | Si      | Todas          | Si         | Si       |

El control no depende de ocultar botones: las rutas de actualizacion y eliminacion
estan reservadas al rol PROFESOR en la configuracion de Spring Security, de modo
que un estudiante recibe un error aunque escriba la direccion a mano.

## Tecnologias

- Java 17
- Spring Boot 3.4.5
- Spring MVC con Thymeleaf
- Spring Data JPA con Hibernate (base relacional)
- Spring Data MongoDB (base no relacional, para la auditoria)
- Spring Security (autenticacion por formulario y roles)
- Bean Validation, con una validacion propia para el RUT chileno
- Bootstrap 5 para la grilla responsiva, con estilo visual neomorfico propio
- Maven

## Bases de datos

El proyecto usa dos motores con propositos distintos:

| Base          | Motor                                 | Que guarda                                     |
|---------------|---------------------------------------|------------------------------------------------|
| Relacional    | H2 en desarrollo, MySQL en produccion | Personas, empresas, jefes directos y practicas |
| No relacional | MongoDB                               | Bitacora de auditoria de todos los cambios     |

Las conexiones se configuran por archivos de propiedades, uno por ambiente:

| Perfil | Relacional    | Esquema                           | Uso                                                  |
|--------|---------------|-----------------------------------|------------------------------------------------------|
| dev    | H2 en memoria | create-drop, con datos de ejemplo | Desarrollo. Es el perfil por defecto.                |
| test   | H2 aislada    | create-drop                       | Pruebas automatizadas                                |
| prod   | MySQL         | validate                          | Produccion, con credenciales en variables de entorno |

**MongoDB es opcional para ejecutar el proyecto.** Si no esta instalado, la
aplicacion funciona con normalidad y solo deja de registrarse la bitacora, lo que
se avisa en la pantalla de auditoria. Para verla operativa, basta instalar MongoDB
y dejarlo corriendo en el puerto 27017:

    brew install mongodb-community
    brew services start mongodb-community

## Como abrir el proyecto en Visual Studio Code

1. Instalar el JDK 17 o superior.
2. Instalar las extensiones "Extension Pack for Java" y "Spring Boot Extension Pack".
3. Abrir la carpeta `practicas-profesionales` con File > Open Folder. El archivo
   `pom.xml` debe quedar en la raiz de la carpeta abierta.
4. Esperar a que VS Code descargue las dependencias de Maven.

## Como ejecutar

Desde VS Code: abrir la vista "Run and Debug", elegir "Practicas (dev)" y
presionar el boton de iniciar.

Por terminal:

    mvn spring-boot:run

La aplicacion queda disponible en http://localhost:8080

## Usuarios de prueba (perfil dev)

| Correo                     | Clave       | Perfil     |
|----------------------------|-------------|------------|
| carmen.riquelme@colegio.cl | profesor123 | PROFESOR   |
| rodrigo.vera@colegio.cl    | profesor123 | PROFESOR   |
| ana.montero@colegio.cl     | alumno123   | ESTUDIANTE |
| bruno.cardenas@colegio.cl  | alumno123   | ESTUDIANTE |
| camila.fuentes@colegio.cl  | alumno123   | ESTUDIANTE |

## Recorrido sugerido

1. Entrar como estudiante y registrar una practica desde "Registrar practica".
2. Abrir el detalle de la practica recien creada.
3. Cerrar sesion y entrar como profesor: se ven todas las practicas, con el
   resumen por estado y los filtros.
4. Editar una practica, cambiar su estado a "Aprobada" y agregar observaciones.
5. Entrar a "Auditoria" para ver la bitacora con todos los movimientos.
6. Entrar a "Empresas" para administrar el catalogo y agregar un supervisor.

Para comprobar el diseno responsivo, abrir las herramientas de desarrollo del
navegador y activar la vista de dispositivo movil.

## Pruebas automatizadas

Desde VS Code: abrir la vista "Testing" y ejecutar las clases de prueba.

Por terminal:

    mvn test

Hay tres clases de pruebas:

- `RutValidadorTest`: validacion del digito verificador del RUT chileno.
- `PracticaServiceTest`: reglas de negocio (herencia, fechas, duracion minima,
  solapamiento de practicas, jefe de otra empresa, CRUD completo y auditoria).
- `SeguridadWebTest`: control de acceso por perfil y respuesta de los
  controladores, incluida la generacion de las vistas Thymeleaf.

## Estructura del proyecto

    src/main/java/cl/ipss/practicas
        PracticasApplication.java   Clase de arranque, habilita la auditoria JPA
        model/                      Entidades y jerarquia de herencia
        repository/                 Repositorios JPA y de MongoDB
        service/                    Logica de negocio y transacciones
        controller/                 Controladores de Spring MVC
        dto/                        PracticaForm, objeto del formulario
        seguridad/                  Usuario autenticado, carga y auditoria
        validacion/                 Validacion propia del RUT
        config/                     Seguridad y datos de ejemplo
    src/main/resources
        application*.yml            Configuracion por ambiente
        templates/                  Vistas Thymeleaf
        static/css/estilos.css      Hoja de estilos propia
    src/test/java                   Pruebas automatizadas

## Modelo de datos y herencia

El modelo aplica dos mecanismos de herencia de JPA:

- `@MappedSuperclass` en `EntidadAuditable`: no genera tabla propia, sus cuatro
  columnas de auditoria se copian dentro de la tabla de cada entidad que la hereda.
- `@Inheritance(strategy = InheritanceType.JOINED)` en `Persona`: cada clase de la
  jerarquia tiene su tabla. `personas` guarda lo comun, y `estudiantes` y
  `profesores` solo sus campos propios, unidos por la clave primaria.

Se eligio JOINED sobre SINGLE_TABLE porque permite exigir que los campos propios
de cada subclase sean obligatorios, algo imposible cuando todas las filas comparten
una sola tabla.

## Decisiones de diseno

- Las practicas se eliminan fisicamente de la base relacional, pero antes queda
  registro del borrado en la bitacora de MongoDB: esa es la unica fuente que
  permite saber que existieron y quien las elimino.
- La bitacora usa MongoDB porque cada movimiento guarda los valores del registro
  afectado, y esos valores cambian segun la entidad. Una tabla relacional exigiria
  una columna por cada campo posible; un documento admite una forma distinta en
  cada registro.
- `Practica` usa `@Version` para control de concurrencia optimista, de manera que
  dos profesores que editen a la vez no se sobrescriban entre si.
- Si MongoDB no responde, el servicio de auditoria anota el fallo en el log y deja
  continuar la operacion: se prefiere perder una linea de bitacora antes que
  impedir que un estudiante registre su practica.
