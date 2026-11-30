# Importación de datos municipales de Madrid

## Requisitos

- JDK 25
- Maven
- MySQL Server

El proyecto incluye MySQL Connector/J como dependencia Maven. La aplicación carga
la configuración desde `.env` en la raíz del proyecto; si una variable también
está definida en el entorno del sistema, prevalece esa configuración. Las tablas
`accidente` y `servicio_social_urgencia` se crean automáticamente al iniciar,
pero la base de datos indicada en la URL JDBC debe existir previamente.

## Preparar MySQL

Conéctate al servidor MySQL y crea la base de datos:

```sql
CREATE DATABASE accidentes_madrid
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER 'accidentes_app'@'localhost' IDENTIFIED BY 'CAMBIA_ESTA_CONTRASENA';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE
    ON accidentes_madrid.* TO 'accidentes_app'@'localhost';
```

Configura estas variables en el archivo `.env` de la raíz del proyecto:

| Variable | Ejemplo |
| --- | --- |
| `ACCIDENTES_DB_URL` | `jdbc:mysql://localhost:3306/accidentes_madrid` |
| `ACCIDENTES_DB_USER` | Usuario MySQL con permisos sobre `accidentes_madrid` |
| `ACCIDENTES_DB_PASSWORD` | Contraseña de ese usuario |

Puedes copiar `.env.example` a `.env` y editar la contraseña una sola vez. No
guardes contraseñas reales en el código ni en el repositorio; `.env` está excluido
de Git. Si lo prefieres, también puedes configurar las variables en el entorno del
sistema o en tu IDE.

Las pruebas usan H2 en modo de compatibilidad con MySQL; no necesitan un servidor
MySQL en ejecución.

## Ejecutar

Desde el IDE, inicia `org.iesteis.Main`; la configuración se carga desde `.env`
sin pasar variables ni argumentos al lanzarlo. También puedes comprobar el proyecto:

```powershell
mvn test
```

Al iniciar la aplicación se importan ambos recursos: el CSV de accidentes
sustituye los registros de `accidente`, y el JSON de citas urgentes sustituye los
de `servicio_social_urgencia`. Los campos JSON nulos se guardan como `NULL`; los
códigos de distrito y barrio se conservan como texto para mantener ceros iniciales.
La fecha `dd/MM/yyyy` se convierte a tipo `DATE`.

## Importar Titanic

La aplicación también puede importar y analizar Titanic con la misma conexión
MySQL configurada en `.env`. Los pasajeros se guardan en la tabla independiente
`titanic_passenger`; no se modifica la tabla de accidentes.

El archivo incluido `src/main/resources/data/titanic.csv` se carga desde el
classpath. Si sustituyes el dataset, conserva ese nombre y las cabeceras
`passenger_id,pclass,name,sex,age,sibsp,parch,ticket,fare,cabin,embarked,boat,body,home.dest,survived`.
El lector localiza los campos por cabecera, admite valores vacíos y comillas CSV
estándar. No descarga datos externos.

En IntelliJ, ejecuta `org.iesteis.Main` con el argumento `--titanic` para importar
Titanic y mostrar las respuestas sobre supervivencia por clase/sexo, puerto y
grupo de edad. Sin argumentos se conserva la importación habitual de accidentes
de Madrid.
