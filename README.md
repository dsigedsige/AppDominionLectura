# AppDominionLectura

App Android para lectura de medidores eléctricos.

## Notas de desarrollo

### Antes de la primera instalación en producción

En `DataBaseModule.kt` la base de datos Room está configurada con:

```kotlin
.fallbackToDestructiveMigration()
```

Esto es aceptable mientras la app no esté publicada en Play Store (destruye y recrea
la BD en lugar de migrar). **Antes de distribuir la primera versión en producción**,
reemplazarlo por migraciones explícitas:

1. Incrementar `AppDataBase.DATABASE_VERSION`.
2. Crear un objeto `Migration(oldVersion, newVersion)` con el SQL correspondiente.
3. Reemplazar `.fallbackToDestructiveMigration()` por `.addMigrations(MIGRATION_X_Y)`.

No hacerlo causará pérdida de datos en campo al actualizar la app.
