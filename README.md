# SiloControl — Sistema de Monitoreo y Gestión de Silos Agrícolas

Aplicación móvil nativa para Android desarrollada en **Kotlin** y **Jetpack Compose**, orientada al control de inventario de granos, monitoreo de capacidad en tiempo real, alertas de abastecimiento y consulta meteorológica en vivo para predios agrícolas.

## 1. Equipo de Desarrollo
* **Integrante 1:** [Taimyn Martinez Garcia] — Desarrollo Frontend/Compose, Integración API Externa (Open-Meteo), Pruebas Unitarias y Firma de APK.
* **Integrante 2:** [Javiera Perez Mendez] — Arquitectura Base, Persistencia Local (Room), Backend Spring Boot + MySQL y Gestión CRUD.

---

## 2. Arquitectura y Tecnologías Utilizadas
El proyecto implementa la arquitectura **MVVM (Model-View-ViewModel)** con separación de capas (`ui`, `viewmodel`, `domain`, `data`, `util`):
* **Lenguaje y UI:** Kotlin, Jetpack Compose, Material Design 3.
* **Asincronía y Estado:** Kotlin Coroutines, `StateFlow` y `Mutex` para sincronización segura.
* **Persistencia Local (Offline-First):** Room Database + SharedPreferences.
* **Consumo de APIs REST:** Retrofit 2 + Gson Converter.
* **Pruebas Unitarias:** JUnit 4, MockK y `kotlinx-coroutines-test`.

---

## 3. Integración de Servicios y APIs
1. **Backend Propio (Spring Boot + MySQL):**
    * `GET /api/silos` — Sincronización de silos registrados en base de datos.
    * `POST /api/silos` — Creación de nuevos silos.
    * `PUT /api/silos/{id}` — Actualización de datos, ubicación y niveles tras ingresos/salidas.
    * `DELETE /api/silos/{id}` — Eliminación validada de silos sin stock ni historial pendiente.
2. **API Externa — Open-Meteo Forecast API:**
    * Endpoint: `https://api.open-meteo.com/v1/forecast`
    * Muestra en la pantalla principal (`HomeScreen`) temperatura en vivo, humedad relativa, velocidad del viento y condición climática traducida desde códigos WMO para Concepción.

---

## 4. Pruebas Unitarias y Cobertura de Código
Se implementaron **21 pruebas unitarias** automatizadas con **JUnit 4** y **MockK** cubriendo validadores de negocio, modelos de dominio, utilidades de fecha/formato, repositorios y ViewModels (`WeatherViewModel`, `SilosViewModel`, `MovementViewModel`, `LoginViewModel`, `RegisterViewModel`, `SiloDetailViewModel`, `AlertsViewModel`):
* **`util`:** 100% de cobertura en clases, métodos y líneas.
* **`domain`:** 100% de cobertura en clases (81% en métodos).
* **`viewmodel`:** 80% de cobertura en clases.

---

## 5. Generación de APK Firmado (`release`)
La aplicación fue compilada y firmada en modo `release` mediante `signingConfigs` en `app/build.gradle.kts`:
* **Keystore:** `app/silocontrol-release.jks` (Alias: `silocontrol_key`).
* **Ejecutable firmado:** `app/release/app-release.apk`.

---

## 6. Gestión del Proyecto
* **Repositorio GitHub:** [https://github.com/javieraIgnacia5/monitoreo-silos-app]
* **Tablero Trello:** [https://trello.com/b/Tc3ExCl1/monitoreo-silos-app]