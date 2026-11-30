package com.handwritingtotext.aitricker.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Same database name as the released app, so an upgrade over an existing install keeps the
 * user's scans. Migrations 1→5 are the ones the released build shipped; 5→6 is this app's
 * own (it stores the language ML Kit identified per scan), so this schema is one version
 * ahead of the released 0.1.0 build.
 *
 * The name comes from the released build's Room builder (ProGuard-renamed
 * `C0425Or`, DI case 4): `new RoomDatabase.Builder(context, "handwriting_scans.db", ...)`.
 */
@Database(
    entities = [ScanEntity::class, FolderEntity::class],
    version = 6,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun scanDao(): ScanDao

    abstract fun folderDao(): FolderDao

    companion object {
        private const val NAME = "handwriting_scans.db"

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE scans ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE scans ADD COLUMN deletedAt INTEGER")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS folders (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        deletedAt INTEGER
                    )
                    """.trimIndent(),
                )
                db.execSQL("ALTER TABLE scans ADD COLUMN folderId INTEGER")
                db.execSQL("ALTER TABLE scans ADD COLUMN pageOrder INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_scans_folderId ON scans(folderId)")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE folders ADD COLUMN serverKey TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE folders SET serverKey = lower(hex(randomblob(16))) WHERE serverKey = ''")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE folders ADD COLUMN pool TEXT NOT NULL DEFAULT 'batch'")
            }
        }

        /** Adds the per-scan detected language; existing rows keep a null there. */
        internal val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE scans ADD COLUMN detectedLanguage TEXT")
            }
        }

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, NAME)
                .addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                    MIGRATION_4_5,
                    MIGRATION_5_6,
                )
                .build()
    }
}
