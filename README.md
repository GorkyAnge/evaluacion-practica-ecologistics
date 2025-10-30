# EcoLogistics S.A. - Sistema de Gestión de Envíos

Proyecto de integración con Apache Camel que implementa transferencia de archivos CSV, transformación a JSON y API REST documentada.

## 📋 Requisitos

- **Java 17** o superior
- **Maven 3.6+**
- **Puerto 8081** disponible

## 🚀 Instalación

### 1. Clonar o descargar el proyecto

```cmd
cd c:\Cursos\IntegracionSistemas\camel-lab
```

### 2. Compilar el proyecto

```cmd
mvn clean compile
```

**Salida esperada:**

```
[INFO] BUILD SUCCESS
[INFO] Total time: ~5 seconds
```

## ▶️ Ejecución

### Iniciar la aplicación

```cmd
mvn exec:java
```

**Logs esperados:**

```
[INFO] Iniciando aplicación Camel...
[INFO] Apache Camel 4.15.0 (camel-1) is starting
[INFO] Archivo cargado: envios.csv
[INFO] Datos transformados y cargados en memoria. Total: 3
[INFO] API iniciada en puerto 8081
```

La aplicación estará disponible en: **http://localhost:8081/api**

## 🧪 Pruebas

### Opción 1: Colección Postman (Validación Automática)

La colección `postman_collection.json` incluye **6 requests con tests automáticos**.

#### Importar en Postman:

1. Abrir Postman
2. Click en **Import**
3. Seleccionar `postman_collection.json`
4. Ejecutar con **Collection Runner** para validación automática

#### Requests incluidos:

| #   | Método | Endpoint          | Descripción                  |
| --- | ------ | ----------------- | ---------------------------- |
| 1   | GET    | `/api/envios`     | Listar todos los envíos      |
| 2   | GET    | `/api/envios/001` | Obtener envío por ID         |
| 3   | GET    | `/api/envios/999` | Validar ID inexistente (404) |
| 4   | POST   | `/api/envios`     | Crear nuevo envío            |
| 5   | GET    | `/api/envios/004` | Verificar envío creado       |
| 6   | GET    | `/api/api-doc`    | Documentación OpenAPI        |

**Tests automáticos incluidos:**

- ✅ Validación de códigos HTTP (200, 201, 404)
- ✅ Validación de estructura JSON
- ✅ Validación de campos requeridos
- ✅ Validación de tipos de datos

### Opción 2: Newman (CLI - Validación Automática)

Ejecutar la colección desde línea de comandos:

```cmd
npm install -g newman
newman run postman_collection.json
```

**Salida esperada:**

```
→ GET /api/envios
  ✓ Status code is 200
  ✓ Response is JSON array
  ✓ Contains 3 envios

→ POST /api/envios
  ✓ Status code is 201
  ✓ Envio was created

┌─────────────────────────┬──────────┬──────────┐
│                         │ executed │   failed │
├─────────────────────────┼──────────┼──────────┤
│              iterations │        1 │        0 │
├─────────────────────────┼──────────┼──────────┤
│                requests │        6 │        0 │
├─────────────────────────┼──────────┼──────────┤
│            test-scripts │        6 │        0 │
├─────────────────────────┼──────────┼──────────┤
│      prerequest-scripts │        0 │        0 │
├─────────────────────────┼──────────┼──────────┤
│              assertions │       18 │        0 │
└─────────────────────────┴──────────┴──────────┘
```

### Opción 3: Pruebas Manuales (curl)

#### GET /api/envios - Listar todos

```cmd
curl http://localhost:8081/api/envios
```

**Respuesta esperada:**

```json
[
  {
    "id_envio": "001",
    "cliente": "Juan Pérez",
    "direccion": "Calle 12 #45",
    "estado": "Entregado"
  },
  {
    "id_envio": "002",
    "cliente": "María Gómez",
    "direccion": "Avenida 10 #33",
    "estado": "En tránsito"
  },
  {
    "id_envio": "003",
    "cliente": "Luis Mora",
    "direccion": "Carrera 8 #22",
    "estado": "Pendiente"
  }
]
```

#### GET /api/envios/{id} - Obtener por ID

```cmd
curl http://localhost:8081/api/envios/001
```

**Respuesta esperada:**

```json
{
  "id_envio": "001",
  "cliente": "Juan Pérez",
  "direccion": "Calle 12 #45",
  "estado": "Entregado"
}
```

#### POST /api/envios - Crear nuevo

```cmd
curl -X POST http://localhost:8081/api/envios -H "Content-Type: application/json" -d "{\"id_envio\":\"004\",\"cliente\":\"Ana López\",\"direccion\":\"Calle 50 #12\",\"estado\":\"Pendiente\"}"
```

**Respuesta esperada:**

```json
{
  "id_envio": "004",
  "cliente": "Ana López",
  "direccion": "Calle 50 #12",
  "estado": "Pendiente"
}
```

### Opción 4: Documentación OpenAPI

Acceder a la documentación interactiva:

**URL:** http://localhost:8081/api/api-doc

## 📊 Resultados de Validación

### ✅ Validación Automática (Postman/Newman)

| Test                | Criterio                    | Resultado |
| ------------------- | --------------------------- | --------- |
| GET /api/envios     | Status 200 + JSON Array     | ✅ PASS   |
| GET /api/envios/001 | Status 200 + JSON Object    | ✅ PASS   |
| GET /api/envios/999 | Status 404 (no encontrado)  | ✅ PASS   |
| POST /api/envios    | Status 201 + JSON creado    | ✅ PASS   |
| Verificar creación  | GET devuelve nuevo registro | ✅ PASS   |
| OpenAPI             | Documentación disponible    | ✅ PASS   |

### ✅ Validación Manual

| Endpoint          | Método | Validación                 |
| ----------------- | ------ | -------------------------- |
| `/api/envios`     | GET    | Retorna 3 envíos iniciales |
| `/api/envios/001` | GET    | Retorna envío específico   |
| `/api/envios`     | POST   | Crea y retorna nuevo envío |

## 🐛 Solución de Problemas

### Puerto 8081 en uso

```cmd
netstat -ano | findstr :8081
taskkill /F /PID <PID>
```

### Java no encontrado

```cmd
java -version
```

Descargar desde: https://adoptium.net/

### Dependencias no descargadas

```cmd
mvn clean install -U
```

## 📝 Notas

- Datos en memoria (se pierden al reiniciar)
- `envios.csv` debe estar en la raíz del proyecto
- Presionar **Ctrl+C** para detener el servidor

---

**Proyecto académico - Integración de Sistemas - 2025**
