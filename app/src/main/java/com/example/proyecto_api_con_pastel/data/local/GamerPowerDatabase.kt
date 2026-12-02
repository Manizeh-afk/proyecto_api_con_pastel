package com.example.proyecto_api_con_pastel.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `final_space_cache` (
                `id` INTEGER NOT NULL,
                `name` TEXT NOT NULL,
                `status` TEXT NOT NULL,
                `species` TEXT NOT NULL,
                `gender` TEXT NOT NULL,
                `hair` TEXT NOT NULL,
                `imgUrl` TEXT NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `final_space_favoritos` (
                `id` INTEGER NOT NULL,
                `name` TEXT NOT NULL,
                `status` TEXT NOT NULL,
                `species` TEXT NOT NULL,
                `gender` TEXT NOT NULL,
                `hair` TEXT NOT NULL,
                `imgUrl` TEXT NOT NULL,
                `agregadoEn` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `chat_messages` (
                `id` TEXT NOT NULL,
                `text` TEXT NOT NULL,
                `isUser` INTEGER NOT NULL,
                `timestamp` TEXT NOT NULL,
                `isCorporate` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
    }
}

@Database(
    entities = [
        FavoritoEntity::class,
        GiveawayCacheEntity::class,
        FinalSpaceCacheEntity::class,
        FinalSpaceFavoritoEntity::class,
        ChatMessageEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class GamerPowerDatabase : RoomDatabase() {
    abstract fun favoritoDao(): FavoritoDao
    abstract fun giveawayCacheDao(): GiveawayCacheDao
    abstract fun finalSpaceCacheDao(): FinalSpaceCacheDao
    abstract fun finalSpaceFavoritoDao(): FinalSpaceFavoritoDao
    abstract fun chatMessageDao(): ChatMessageDao

    companion object {
        @Volatile
        private var INSTANCE: GamerPowerDatabase? = null

        fun getDatabase(context: Context): GamerPowerDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GamerPowerDatabase::class.java,
                    "gamerpower_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
