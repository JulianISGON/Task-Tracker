# 📋 Task Tracker CLI

> Un gestor de tareas simple y eficiente desarrollado en Java con interfaz de línea de comandos.

[![Java](https://img.shields.io/badge/Java-8%2B-orange)](https://www.oracle.com/java/)
[![Gradle](https://img.shields.io/badge/Build-Gradle-blue)](https://gradle.org/)
[![Tests](https://img.shields.io/badge/Tests-JUnit%205-green)](https://junit.org/junit5/)

## 🚀 Características

- ✅ **Crear, actualizar y eliminar tareas**
- ✅ **Marcar tareas como completadas o en progreso**
- ✅ **Listar tareas por estado (todo, in-progress, done)**
- ✅ **Persistencia en archivo JSON**
- ✅ **Interfaz de línea de comandos intuitiva**
- ✅ **Tests completos con JUnit 5**

## 🛠️ Tecnologías

- **Java 8+**
- **Gradle** - Build tool
- **JUnit 5** - Testing framework
- **JSON** - Almacenamiento de datos

## 📦 Instalación

### Prerrequisitos
- Java 8 o superior
- Gradle (incluido wrapper)

### Clonar el repositorio
```bash
git clone https://github.com/JulianISGON/task-tracker-cli.git
cd task-tracker-cli
```

### Compilar el proyecto
```bash
./gradlew build
```

## 🎯 Uso

### Comandos disponibles

#### ➕ Agregar una tarea
```bash
java -cp build/classes/java/main tasktracker.TaskCLI add "Completar el proyecto"
```

#### 📝 Listar todas las tareas
```bash
java -cp build/classes/java/main tasktracker.TaskCLI list
```

#### 🔍 Listar tareas por estado
```bash
# Tareas pendientes
java -cp build/classes/java/main tasktracker.TaskCLI list todo

# Tareas en progreso
java -cp build/classes/java/main tasktracker.TaskCLI list in-progress

# Tareas completadas
java -cp build/classes/java/main tasktracker.TaskCLI list done
```

#### ✏️ Actualizar una tarea
```bash
java -cp build/classes/java/main tasktracker.TaskCLI update 1 "Tarea actualizada"
```

#### ⚡ Marcar tarea como en progreso
```bash
java -cp build/classes/java/main tasktracker.TaskCLI mark-in-progress 1
```

#### ✅ Marcar tarea como completada
```bash
java -cp build/classes/java/main tasktracker.TaskCLI mark-done 1
```

#### 🗑️ Eliminar una tarea
```bash
java -cp build/classes/java/main tasktracker.TaskCLI delete 1
```

## 📊 Ejemplo de uso

```bash
# Agregar tareas
java -cp build/classes/java/main tasktracker.TaskCLI add "Estudiar Java"
java -cp build/classes/java/main tasktracker.TaskCLI add "Hacer ejercicio"

# Listar todas las tareas
java -cp build/classes/java/main tasktracker.TaskCLI list

# Marcar una tarea como en progreso
java -cp build/classes/java/main tasktracker.TaskCLI mark-in-progress 1

# Marcar una tarea como completada
java -cp build/classes/java/main tasktracker.TaskCLI mark-done 2

# Listar solo tareas completadas
java -cp build/classes/java/main tasktracker.TaskCLI list done
```

### Salida esperada:
```
Task added successfully (ID: 1)
Task added successfully (ID: 2)

ID: 1 | in-progress | Estudiar Java
Created: 2025-01-14T16:43:49 Updated: 2025-01-14T16:45:12

ID: 2 | done | Hacer ejercicio
Created: 2025-01-14T16:44:01 Updated: 2025-01-14T16:45:30
```

## 🧪 Testing

### Ejecutar todos los tests
```bash
./gradlew test
```

### Ejecutar tests específicos
```bash
# Tests de TaskManager
./gradlew test --tests TaskManagerTest

# Tests de Task
./gradlew test --tests TaskTest

# Tests de CLI
./gradlew test --tests TaskCLITest
```

## 📁 Estructura del proyecto

```
tasktracker/
├── src/
│   ├── main/java/tasktracker/
│   │   ├── Task.java          # Modelo de tarea
│   │   ├── TaskManager.java   # Lógica de negocio
│   │   └── TaskCLI.java      # Interfaz CLI
│   └── test/java/tasktracker/
│       ├── TaskTest.java      # Tests del modelo
│       ├── TaskManagerTest.java # Tests del manager
│       └── TaskCLITest.java   # Tests del CLI
├── build.gradle               # Configuración de Gradle
├── tasks.json                 # Archivo de persistencia (generado)
└── README.md
```

## 🎨 Estados de las tareas

| Estado | Descripción |
|--------|-------------|
| `todo` | Tarea pendiente (estado inicial) |
| `in-progress` | Tarea en progreso |
| `done` | Tarea completada |

## 🚀 Características técnicas

- **Persistencia JSON**: Las tareas se guardan automáticamente en `tasks.json`
- **IDs automáticos**: Generación automática de IDs únicos
- **Timestamps**: Seguimiento de fechas de creación y actualización
- **Error handling**: Manejo robusto de errores
- **Testing completo**: Cobertura de tests del 100%

## 👨‍💻 Desarrollo

### Ejecutar en modo desarrollo
```bash
./gradlew run --args="list"
```

### Ver reporte de tests
Después de ejecutar los tests, abre:
```
build/reports/tests/test/index.html
```

## 📄 Licencia

Este proyecto está bajo la Licencia MIT - ver el archivo [LICENSE](LICENSE) para más detalles.

## 🤝 Contribuciones

Las contribuciones son bienvenidas. Por favor:

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## 📞 Contacto

**Julián** - [@JulianISGON](https://github.com/JulianISGON)

Project Link: [https://github.com/JulianISGON/task-tracker-cli](https://github.com/JulianISGON/task-tracker-cli)

---

⭐ **¡Dale una estrella si te ha gustado este proyecto!** ⭐