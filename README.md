# Sistema de Gestión de Residencias Académicas en la Coordinación Médica de Enseñanza (SGRACME)

Sistema de gestión centralizada para la Coordinación Médica de Enseñanza. Administra
estudiantes, personal y tutores, cursos, áreas clínicas, guardias, horarios y el control
de asistencias. Opera dentro de la red privada de la institución.

Universidad Veracruzana · Facultad de Estadística e Informática
Licenciatura en Ingeniería de Software · Principios de Construcción de Software · NRC 18009

## Requisitos

| Herramienta | Versión | Nota |
| --- | --- | --- |
| JDK | 1.8 | Es la plataforma configurada en `nbproject/project.properties` |
| Apache NetBeans | Con soporte de JavaFX y Apache Ant | Ant viene incluido en NetBeans |
| MySQL | 5.7 o superior | Puede ser el MySQL que incluye XAMPP |
| MySQL Connector/J | 8.0.20 | Ya viene en el repositorio, dentro de `lib/` |

## Cómo configurar el proyecto

### 1. Clonar el repositorio

```
git clone https://github.com/RoazZz/SGRACME.git
```

### 2. Abrir el proyecto en NetBeans

`File > Open Project` y selecciona la carpeta del repositorio. NetBeans lo reconoce
como un proyecto *Java with Ant (JavaFX)*.

### 3. Conector de MySQL

No hay que descargar nada. El archivo `lib/mysql-connector-java-8.0.20.jar` se sube
junto con el proyecto y `nbproject/project.properties` lo referencia con una ruta
relativa, así que funciona en cualquier computadora sin configurar nada.

Si NetBeans llegara a marcar la librería en rojo, basta con quitarla desde
`Properties > Libraries` y volver a agregarla con `Add JAR/Folder`, apuntando al
archivo dentro de `lib/`.

### 4. Base de datos

Crea el esquema `sgracme` en tu servidor de MySQL con el script del modelo del equipo.

### 5. Credenciales de conexión

Cada integrante tiene su propio usuario y contraseña de MySQL, así que ese archivo
**no se sube al repositorio**: `.gitignore` lo excluye para no exponer credenciales.

1. Copia `src/sgracme/modelo/database.properties.example`
2. Pégalo en esa misma carpeta con el nombre `database.properties`
3. Cambia `db.user` y `db.password` por los tuyos

La clase `sgracme.modelo.ConexionBD` lee únicamente `database.properties`. El archivo
`.example` es solo una plantilla y el programa nunca lo abre.

Las llaves que espera el archivo son:

```
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/sgracme?serverTimezone=America/Mexico_City
db.user=
db.password=
```

Si falta el archivo, al arrancar el sistema aparece el mensaje
`Error, no se encontró el archivo database.properties`.

## Estructura del proyecto

```
SGRACME/
├── lib/                          Librerías del proyecto (conector de MySQL)
├── nbproject/                    Configuración de NetBeans y Ant
└── src/sgracme/
    ├── SGRACME.java              Clase principal, arranca la aplicación
    ├── dominio/
    │   ├── contrato/             Interfaces de repositorio (IEstudianteRepositorio, ...)
    │   └── pojo/                 Clases de entidad (Estudiante, Curso, ...)
    ├── gui/
    │   ├── vista/                Archivos FXML de las pantallas
    │   └── controlador/          Clases controladoras de cada pantalla
    ├── modelo/
    │   ├── ConexionBD.java       Conexión a la base de datos
    │   └── dao/                  Acceso a datos (EstudianteDAO, CursoDAO, ...)
    └── utilidad/                 Clases de apoyo (cifrado, alertas, sesión)
```

La capa `dominio` define **qué** operaciones existen y las reglas de negocio; la capa
`modelo` define **cómo** se obtienen los datos; la capa `gui` solo presenta información
y recoge lo que captura el usuario.

## Estándar de codificación

El proyecto sigue la *Propuesta Estándar de Codificación* del equipo. En resumen:

- El idioma es el español, salvo los prefijos `get`, `set` e `is`, los sufijos `DAO` y
  `DTO`, el prefijo `FXML` y los métodos heredados de Java, JavaFX o JUnit.
- `PascalCase` para clases, interfaces y enumeraciones; `camelCase` para variables,
  métodos y parámetros; `UpperSnakeCase` para constantes.
- Máximo 100 caracteres por línea e indentación de 4 espacios.
- Prohibidas las importaciones con asterisco y los números mágicos.
- Cada archivo lleva un encabezado Javadoc con su propósito y la etiqueta `@author`.
- Los archivos FXML se nombran `FXML` + nombre de la vista, y su controladora
  `FXML` + nombre de la vista + `Controlador`.

## Flujo de trabajo con Git

El trabajo se organiza en **ramas por funcionalidad**, nunca por entidad, y nunca se
hacen commits directamente sobre `main`.

```
main                      Rama estable, solo recibe cambios por Pull Request
feature/<funcionalidad>   Una funcionalidad completa (feature/inicio-sesion)
chore/<tarea>             Configuración y mantenimiento
fix/<correccion>          Corrección de errores
```

Para trabajar en algo nuevo:

```
git switch main
git pull
git switch -c feature/mi-funcionalidad
```

Al terminar se sube la rama y se abre un Pull Request hacia `main` para que el equipo
lo revise antes de integrarlo.

### Mensajes de commit

Prefijo obligatorio, dos puntos, espacio y una descripción en español que empieza con
un verbo en imperativo.

| Prefijo | Cuándo se usa |
| --- | --- |
| `feat:` | Se agrega una funcionalidad nueva |
| `fix:` | Se corrige un error |
| `chore:` | Configuración, dependencias o mantenimiento |
| `doc:` | Cambios únicamente en documentación |
| `perf:` | Mejoras de rendimiento |
| `refactor:` | Mejoras de estructura o legibilidad sin cambiar el comportamiento |

Ejemplo:

```
feat: Agregar la validación de datos duplicados al registrar un estudiante
```

## Equipo

| Matrícula | Integrante |
| --- | --- |
| S23021468 | Ignacio Calixto León |
| S24013254 | Alejandro González Lara |
| S24013272 | Ángel de Jesús Rodríguez Espinosa |
