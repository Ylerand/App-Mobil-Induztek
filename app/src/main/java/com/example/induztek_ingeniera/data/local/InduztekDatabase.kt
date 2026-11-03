package com.example.induztek_ingeniera.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Base de datos SQLite de la app (Room). Los datos quedan en el teléfono aunque se cierre la app. */
@Database(
    entities = [PruebaEntity::class, UsuarioEntity::class],
    version = 4,                                   // v2: usuarios + registradoPor · v3: roles · v4: foto
    exportSchema = false
)
abstract class InduztekDatabase : RoomDatabase() {

    abstract fun pruebaDao(): PruebaDao
    abstract fun usuarioDao(): UsuarioDao

    companion object {
        @Volatile
        private var INSTANCE: InduztekDatabase? = null

        /** Migración 1 -> 2: agrega usuarios SIN borrar las pruebas ya guardadas. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `usuarios` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `nombre` TEXT NOT NULL,
                        `email` TEXT NOT NULL,
                        `passwordHash` TEXT NOT NULL,
                        `sal` TEXT NOT NULL,
                        `preguntaSeguridad` TEXT NOT NULL,
                        `respuestaHash` TEXT NOT NULL,
                        `creadoEn` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_usuarios_email` ON `usuarios` (`email`)")
                db.execSQL("ALTER TABLE `pruebas` ADD COLUMN `registradoPor` TEXT NOT NULL DEFAULT ''")
            }
        }

        /** Migración 2 -> 3: agrega el rol. La cuenta más antigua queda como Admin. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `usuarios` ADD COLUMN `rol` TEXT NOT NULL DEFAULT 'TECNICO'")
                db.execSQL("UPDATE `usuarios` SET `rol` = 'ADMIN' WHERE `id` = (SELECT MIN(`id`) FROM `usuarios`)")
                db.execSQL("ALTER TABLE `pruebas` ADD COLUMN `registradoPorEmail` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `pruebas` ADD COLUMN `rolRegistro` TEXT NOT NULL DEFAULT ''")
            }
        }

        /** Migración 3 -> 4: foto de perfil opcional. */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `usuarios` ADD COLUMN `fotoPath` TEXT")
            }
        }

        /** Devuelve una sola instancia para toda la app (patrón Singleton). */
        fun getDatabase(context: Context): InduztekDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    InduztekDatabase::class.java,
                    "induztek_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
