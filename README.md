# Proyecto API con Pastel - App de Entretenimiento MVVM

Aplicación Android desarrollada en Kotlin y Jetpack Compose utilizando arquitectura MVVM, Room Database, Retrofit y Coil. Consume 3 APIs: GamerPower (giveaways de videojuegos), Final Space (personajes de la serie) y EvilInsult + MyMemory Translation (chat interactivo de insultos y chistes).

---

## 🗄️ Persistencia con Room

El proyecto utiliza una base de datos local **Room** llamada `gamerpower_database` (Versión 2) gestionada de forma centralizada mediante `GamerPowerDatabase` e inyectada a través de `GamerPowerApplication`.

### 1. Tablas y DAOs

| Tabla | Descripción | DAO Accesor |
|---|---|---|
| `favoritos` | Guarda los giveaways marcados como favoritos por el usuario. | `FavoritoDao` |
| `giveaway_cache` | Caché local de giveaways para soporte offline. | `GiveawayCacheDao` |
| `final_space_cache` | Caché de personajes de Final Space. | `FinalSpaceCacheDao` |
| `final_space_favoritos` | Personajes de Final Space guardados como favoritos. | `FinalSpaceFavoritoDao` |
| `chat_messages` | Historial persistente del chat de insultos y respuestas. | `ChatMessageDao` |

---

### 2. Fuente Única de Verdad (Single Source of Truth)

Toda la información que se muestra en las pantallas de la aplicación proviene directamente de la base de datos de **Room** a través de flujos reactivos `Flow<T>`.

#### Flujo de Datos:
```text
API (Retrofit) ➔ Room Database (DAOs) ➔ Flow ➔ Repositorio ➔ ViewModel (StateFlow) ➔ Pantalla (Compose)
```

- **Escritura:** Las operaciones de red o acciones del usuario guardan los datos de manera asíncrona (`suspend`) en Room.
- **Lectura:** Las pantallas Compose solo observan el `StateFlow` del ViewModel, el cual escucha los cambios reactivos emitiéndose desde los DAOs de Room mediante `Flow`.

---

### 3. Esquema Versión 2 y Migración (1 ➔ 2)

La base de datos evolucionó de la **Versión 1** a la **Versión 2** agregando las tablas requeridas por las nuevas APIs mediante la migración explícita `MIGRATION_1_2`:

- **Migración 1 ➔ 2 (`MIGRATION_1_2`):** Crea mediante `CREATE TABLE IF NOT EXISTS` las tablas `final_space_cache`, `final_space_favoritos` y `chat_messages` conservando intactos los datos de la versión 1 sin invocar `fallbackToDestructiveMigration()`.

---

### 4. Inspección de la Base de Datos con Database Inspector

Para inspeccionar la base de datos en tiempo de ejecución:

1. Ejecuta la aplicación en un dispositivo o emulador.
2. Abre la pestaña **App Inspection** en Android Studio.
3. Elige el proceso de la app (`com.example.proyecto_api_con_pastel`).
4. Selecciona **Database Inspector**.
5. Abre la base de datos `gamerpower_database` para consultar el contenido en tiempo real de las 5 tablas.
