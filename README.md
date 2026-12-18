<div align="center">

# 🌿 SGCF — Movimientos de Inventario

**API REST • Spring Boot • Thymeleaf • UTEQ**

<br/>

![Java](https://img.shields.io/badge/Java-21-66BB6A?style=for-the-badge&labelColor=E8F5E9&logo=openjdk&logoColor=2E7D32)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.5-81C784?style=for-the-badge&labelColor=E8F5E9&logo=springboot&logoColor=2E7D32)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-Template%20Engine-A5D6A7?style=for-the-badge&labelColor=F1F8E9&logo=thymeleaf&logoColor=2E7D32)
![Postman](https://img.shields.io/badge/Postman-10%20Pruebas-4CAF50?style=for-the-badge&labelColor=E8F5E9&logo=postman&logoColor=2E7D32)
![Estado](https://img.shields.io/badge/Estado-Completado-388E3C?style=for-the-badge&labelColor=DCEDC8)

</div>

> 🌿 **Sistema de Gestión Comercial y Facturación (SGCF)** — Proyecto de la **Unidad 2** en la **Universidad Técnica Estatal de Quevedo (UTEQ)**. Administra los movimientos de entrada y salida de inventario en memoria (`LinkedHashMap`), exponiendo una **API REST** en JSON y una **vista web dinámica** con Thymeleaf, manejo global de excepciones, filtro de auditoría e interceptor de tiempo de respuesta.

---

## 🌿 1. Requisitos y Dependencias

### Requisitos del entorno
- **Java JDK:** 21
- **Gestor de dependencias:** Maven (incluido con el wrapper `mvnw` / `mvnw.cmd`)
- **IDE recomendado:** IntelliJ IDEA, Eclipse o VS Code
- **Cliente HTTP para pruebas:** Postman
- **Navegador web:** Chrome, Edge, Firefox, etc.

### Dependencias principales (`pom.xml`)
| Dependencia | Propósito |
| :--- | :--- |
| **Spring Web** | Construcción de la API REST, controladores MVC y servidor Tomcat embebido. |
| **Thymeleaf** | Motor de plantillas para renderizar dinámicamente la vista HTML `/movimientos`. |

---

## 🗂️ 2. Estructura del Proyecto

El proyecto sigue una arquitectura en capas bajo el paquete base `com.uteq.sgcf`:

```text
U2-SGCF-Mora-Yaritza/
├── pom.xml
├── mvnw
├── mvnw.cmd
├── U2_SGCF_Mora_Yaritza.postman_collection.json
├── README.md
└── src/
    └── main/
        ├── java/com/uteq/sgcf/
        │   ├── SgcfBackendApplication.java
        │   ├── config/
        │   │   ├── AuditoriaFilter.java
        │   │   ├── TiempoInterceptor.java
        │   │   └── WebConfig.java
        │   ├── controller/
        │   │   ├── MovimientoRestController.java
        │   │   └── MovimientoWebController.java
        │   ├── dto/
        │   │   ├── MovimientoRequest.java
        │   │   └── MovimientoResponse.java
        │   ├── exception/
        │   │   ├── GlobalExceptionHandler.java
        │   │   ├── RecursoDuplicadoException.java
        │   │   ├── RecursoNoEncontradoException.java
        │   │   └── ReglaNegocioException.java
        │   ├── model/
        │   │   └── MovimientoInventario.java
        │   └── service/
        │       ├── MovimientoService.java
        │       └── MovimientoServiceImpl.java
        └── resources/
            ├── application.properties
            └── templates/
                └── movimientos.html
```

| Paquete / Archivo | Responsabilidad |
| :--- | :--- |
| `model/` | Define la entidad `MovimientoInventario` con sus atributos y el cálculo de valores. |
| `dto/` | Separa los datos de entrada (`MovimientoRequest`) y salida (`MovimientoResponse`) del modelo interno. |
| `service/` | Contiene la interfaz, la lógica de negocio, validaciones y el almacenamiento en memoria (`LinkedHashMap`). |
| `controller/` | Expone los endpoints REST (`/api/movimientos`) y la vista web (`/movimientos`). |
| `config/` | Implementa `AuditoriaFilter` (nivel Servlet) y `TiempoInterceptor` (nivel Spring MVC). |
| `exception/` | Gestiona de forma centralizada las excepciones mediante `@RestControllerAdvice` y respuestas JSON uniformes. |
| `resources/templates/` | Aloja la plantilla Thymeleaf `movimientos.html`. |

---
### 🏗️ Diagrama de Arquitectura

<div align="center">

<img width="810" height="806" alt="image" src="https://github.com/user-attachments/assets/e96c1b05-be90-413f-a89c-ce14b42b15e0" />

</div>

## ✅ 3. Reglas de Negocio Implementadas

| # | Regla | Descripción | Código HTTP en error |
| :-: | :--- | :--- | :-: |
| 1 | **Unicidad de código** | No se permite registrar dos movimientos con el mismo `codigoMovimiento`. | ![409](https://img.shields.io/badge/409-Conflict-66BB6A?style=flat-square&labelColor=E8F5E9) |
| 2 | **Tipos válidos** | `tipoMovimiento` solo admite `ENTRADA` o `SALIDA`. | ![400](https://img.shields.io/badge/400-Bad%20Request-81C784?style=flat-square&labelColor=E8F5E9) |
| 3 | **Campos obligatorios** | Ningún campo requerido puede ser nulo o vacío. | ![400](https://img.shields.io/badge/400-Bad%20Request-81C784?style=flat-square&labelColor=E8F5E9) |
| 4 | **Valores positivos** | `cantidad` y `costoUnitario` deben ser estrictamente mayores a cero. | ![400](https://img.shields.io/badge/400-Bad%20Request-81C784?style=flat-square&labelColor=E8F5E9) |
| 5 | **Límite en salidas** | Un movimiento de tipo `SALIDA` no puede superar las **500 unidades**. | ![400](https://img.shields.io/badge/400-Bad%20Request-81C784?style=flat-square&labelColor=E8F5E9) |
| 6 | **Existencia previa** | Para consultar, actualizar o eliminar por `id`, el registro debe existir en memoria. | ![404](https://img.shields.io/badge/404-Not%20Found-9CCC65?style=flat-square&labelColor=F1F8E9) |

---

## 🔌 4. Endpoints de la API REST

Ruta base: `http://127.0.0.1:8080/api/movimientos`

| Método | Endpoint | Funcionalidad | Código esperado |
| :---: | :--- | :--- | :---: |
| ![GET](https://img.shields.io/badge/GET-E8F5E9?style=flat-square&logoColor=2E7D32) | `/api/movimientos` | Listar todos los movimientos en memoria | `200 OK` |
| ![GET](https://img.shields.io/badge/GET-E8F5E9?style=flat-square&logoColor=2E7D32) | `/api/movimientos/{id}` | Consultar un movimiento por su ID | `200 OK` / `404 Not Found` |
| ![POST](https://img.shields.io/badge/POST-81C784?style=flat-square) | `/api/movimientos` | Registrar un nuevo movimiento | `201 Created` / `400` / `409` |
| ![PUT](https://img.shields.io/badge/PUT-A5D6A7?style=flat-square) | `/api/movimientos/{id}` | Actualizar un movimiento existente | `200 OK` / `400` / `404` / `409` |
| ![DELETE](https://img.shields.io/badge/DELETE-66BB6A?style=flat-square) | `/api/movimientos/{id}` | Eliminar un movimiento por su ID | `204 No Content` / `404 Not Found` |

### Ejemplo de cuerpo JSON para `POST` y `PUT`
```json
{
  "codigoMovimiento": "MOV-2026-003",
  "codigoProducto": "PROD-003",
  "nombreProducto": "Monitor LED 24 pulgadas FHD",
  "tipoMovimiento": "ENTRADA",
  "cantidad": 15,
  "costoUnitario": 140.00,
  "observacion": "Actualización de cantidad y costo"
}
```

---

## 💻 5. Vista Web con Thymeleaf

Una vez iniciado el servidor, la interfaz administrativa está disponible en:

- **URL:** `http://localhost:8080/movimientos`

La vista `movimientos.html` consume la misma instancia singleton de `MovimientoServiceImpl` que la API REST (mediante inyección de dependencias por constructor), por lo que cualquier movimiento registrado, actualizado o eliminado desde Postman se refleja inmediatamente al recargar la página.

---

## ⏱️ 6. Filtros e Interceptores

En la consola del servidor se registran automáticamente dos componentes transversales:

- **`AuditoriaFilter` (`config/`):** actúa a nivel de Servlet antes de llegar al controlador, imprimiendo fecha/hora, método HTTP, URI e IP del cliente.
- **`TiempoInterceptor` (`config/` registrado en `WebConfig`):** actúa a nivel de Spring MVC (`preHandle` y `afterCompletion`), midiendo el código de estado HTTP y el tiempo total de procesamiento en milisegundos.

---

## 🚀 7. Instalación y Ejecución

### 1. Clonar el repositorio
```bash
git clone [https://github.com/Yaritz222/U2-SGCF-Mora-Yaritza.git](https://github.com/Yaritz222/U2-SGCF-Mora-Yaritza.git)
cd U2-SGCF-Mora-Yaritza
```

### 2. Ejecutar la aplicación
Con **Maven Wrapper** en Windows:
```bash
mvnw.cmd spring-boot:run
```

En Linux / macOS:
```bash
./mvnw spring-boot:run
```

*(También puede abrirse el proyecto en IntelliJ IDEA y ejecutar la clase principal `SgcfBackendApplication.java`.)*

El servidor iniciará en: `http://localhost:8080`

> 💡 **Nota:** El almacenamiento es en memoria (`LinkedHashMap`). Al iniciar la aplicación se precargan 2 registros iniciales (`ID 1` y `ID 2`), y los cambios se reinician al detener el servidor.

---

## 🧪 8. Pruebas con Postman

El repositorio incluye la colección exportada: **`U2_SGCF_Mora_Yaritza.postman_collection.json`**

### Pasos para ejecutar las pruebas
1. Reiniciar la aplicación Spring Boot para que la memoria inicie limpia con los IDs `1` y `2`.
2. Abrir **Postman** → **Import** → seleccionar `U2_SGCF_Mora_Yaritza.postman_collection.json`.
3. Abrir la colección **`U2_SGCF_Mora_Yaritza`**, hacer clic en **Run** (`Start run`).
4. Desmarcar la opción *Stop run if an error occurs* y ejecutar las **10 solicitudes** en orden.

### Resumen de las 10 pruebas incluidas
| # | Método | Operación / Endpoint | Código HTTP esperado |
| :-: | :---: | :--- | :---: |
| 01 | `POST` | Registrar movimiento válido (`/api/movimientos`) | `201 Created` |
| 02 | `GET` | Listar todos los movimientos (`/api/movimientos`) | `200 OK` |
| 03 | `PUT` | Actualizar movimiento ID 3 (`/api/movimientos/3`) | `200 OK` |
| 04 | `POST` | Error por código duplicado (`/api/movimientos`) | `409 Conflict` |
| 05 | `POST` | Error regla de negocio: salida > 500 (`/api/movimientos`) | `400 Bad Request` |
| 06 | `GET` | Error por ID no encontrado (`/api/movimientos/99`) | `404 Not Found` |
| 07 | `DELETE` | Eliminar movimiento ID 3 (`/api/movimientos/3`) | `204 No Content` |
| 08 | `GET` | Consultar movimiento ID 1 (`/api/movimientos/1`) | `200 OK` |
| 09 | `POST` | Error regla de negocio: cantidad negativa (`/api/movimientos`) | `400 Bad Request` |
| 10 | `DELETE` | Error al eliminar ID inexistente (`/api/movimientos/99`) | `404 Not Found` |

---

## 📸 9. Capturas de Evidencia

### Vista Web Dinámica (Thymeleaf — `/movimientos`)
<div align="center">

<!-- ARRASTRA Y SUELTA AQUÍ TU CAPTURA DE http://localhost:8080/movimientos -->
<img width="981" height="498" alt="image" src="https://github.com/user-attachments/assets/e0042177-0f31-4a25-b2bf-6bd9ff8978bd" />

</div>

### Pruebas de la API REST en Postman
| Operación | Evidencia |
| :---: | :---: |
| **POST — Registrar (`201 Created`)** |<img width="850" height="653" alt="image" src="https://github.com/user-attachments/assets/7b86aed7-b270-4a04-8cd4-4846febf7169" />|
| **PUT — Actualizar (`200 OK`)** | <img width="896" height="725" alt="image" src="https://github.com/user-attachments/assets/3f1e681d-91ab-4ce3-80cd-b90f17137b29" />|
| **DELETE — Eliminar (`204 No Content`)** |<img width="992" height="251" alt="image" src="https://github.com/user-attachments/assets/a3ecc43f-f9f0-43f9-a7e8-21c144e6bb41" />|
| **Collection Runner (10 Pruebas)** | <img width="992" height="1036" alt="image" src="https://github.com/user-attachments/assets/64d13e06-cd3d-4d24-a0d5-0ace8bde3e9f" /> |

### Consola del Servidor (`AuditoriaFilter` y `TiempoInterceptor`)
<div align="center">

<!-- ARRASTRA Y SUELTA AQUÍ TU CAPTURA DE LA CONSOLA DE INTELLIJ / TERMINAL -->
<img width="992" height="378" alt="image" src="https://github.com/user-attachments/assets/ebecc8ed-a610-4a3c-a596-91cbf7cc6c7c" />

</div>

---

## 👩‍💻 10. Autora

- **Estudiante:** Yaritza Mora
- **Institución:** Universidad Técnica Estatal de Quevedo (UTEQ)
- **Asignatura:** Bases de la Programación Web — Unidad 2
