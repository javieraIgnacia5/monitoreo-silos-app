# SiloControl – Sistema de Monitoreo de Silos

## 1. Descripción del proyecto

SiloControl es una aplicación móvil para administrar y monitorear silos de almacenamiento de granos. Permite consultar la capacidad de almacenamiento, registrar ingresos y salidas, visualizar alertas y gestionar la información de los silos.

La aplicación utiliza almacenamiento local y sincronización con un servidor mediante una API REST.

## 2. Equipo de desarrollo

- **Taimyn Martínez García:** desarrollo de interfaz con Jetpack Compose, integración de Open-Meteo, pruebas unitarias y firma del APK.
- **Javiera Pérez Méndez:** arquitectura, persistencia local con Room, operaciones CRUD e integración con Spring Boot y MySQL.

## 3. Tecnologías utilizadas

### Aplicación móvil
- Kotlin.
- Android Studio.
- Jetpack Compose.
- Material Design 3.
- Arquitectura MVVM.
- Room Database.
- Retrofit.
- Kotlin Coroutines y StateFlow.
- SharedPreferences.

### Backend
- Java.
- Spring Boot.
- API REST.
- MySQL.

### API externa
- Open-Meteo para consultar información meteorológica.

## 4. Arquitectura

El proyecto utiliza arquitectura MVVM y separación de responsabilidades:

- **UI:** pantallas e interfaces desarrolladas con Jetpack Compose.
- **ViewModel:** administra los estados y comunica la interfaz con los datos.
- **Domain:** contiene los modelos y reglas del negocio.
- **Data:** gestiona el acceso a datos locales y remotos.
- **Room:** permite almacenar información localmente.
- **Retrofit:** permite comunicarse con el backend.

## 5. Roles y permisos

La aplicación implementa cuatro roles con distintos niveles de acceso.

### Operario – Nivel 1
- Consultar información de los silos.
- Visualizar capacidad y estado.
- Registrar ingresos y salidas de granos.

### Supervisor – Nivel 2
- Consultar información de los silos.
- Editar parámetros de los silos.
- Gestionar movimientos de ingreso y salida.

### Jefatura – Nivel 3
- Crear silos.
- Editar información de los silos.
- Supervisar alertas y reportes.

### Administrador – Nivel 4
- Crear silos.
- Editar silos.
- Eliminar silos.
- Administrar las operaciones principales de la aplicación.

Los perfiles se implementan mediante programación orientada a objetos, utilizando herencia y polimorfismo a través de la clase `PerfilRol` y sus subclases.

## 6. Funcionalidades principales

- Registro e inicio de sesión.
- Gestión de usuarios y roles.
- Visualización de silos.
- Consulta de capacidad y cantidad de granos almacenados.
- Estados y alertas de los silos.
- Registro de ingresos y salidas.
- Historial de movimientos.
- Gestión de ubicación de los silos.
- Consulta meteorológica mediante Open-Meteo.
- Almacenamiento local con Room.
- Sincronización con el servidor.
- Disponibilidad de datos locales cuando no hay conexión.

## 7. Estados de los silos

Los silos se clasifican según el porcentaje de capacidad:

- **Normal:** más del 50%.
- **Advertencia:** más del 20% y hasta el 50%.
- **Crítico:** 20% o menos.

## 8. API REST – Backend Spring Boot

La aplicación Android se comunica con el backend mediante Retrofit.

Dirección base utilizada en el emulador Android:

`http://10.0.2.2:8081/`

### Endpoints de silos

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/silos` | Obtener todos los silos. |
| GET | `/api/silos/{id}` | Obtener un silo por identificador. |
| POST | `/api/silos` | Crear un silo. |
| PUT | `/api/silos/{id}` | Actualizar un silo. |
| DELETE | `/api/silos/{id}` | Eliminar un silo. |

### Endpoints de cursos

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/cursos` | Obtener la lista de cursos. |

## 9. Base de datos y persistencia

- **Room:** almacenamiento local en el dispositivo.
- **MySQL:** persistencia de información en el backend.
- **SharedPreferences:** almacenamiento de preferencias y datos de sesión.

La aplicación permite trabajar con información local y sincronizar los datos con el servidor cuando existe conexión.

## 10. Instalación y ejecución

### Aplicación Android

1. Clonar o descargar el repositorio.
2. Abrir el proyecto en Android Studio.
3. Esperar la sincronización de Gradle.
4. Configurar un emulador o conectar un dispositivo Android.
5. Ejecutar la aplicación.

### Backend Spring Boot

1. Abrir el proyecto backend.
2. Configurar la conexión a MySQL.
3. Verificar el puerto 8081.
4. Iniciar el servidor Spring Boot.
5. Comprobar la disponibilidad de los endpoints REST.

## 11. Repositorio

GitHub: https://github.com/javieraIgnacia5/monitoreo-silos-app

---

**SiloControl – Sistema de Monitoreo de Silos.**