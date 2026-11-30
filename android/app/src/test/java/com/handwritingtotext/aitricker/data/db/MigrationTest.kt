package com.handwritingtotext.aitricker.data.db

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Exercises the real migration object against a version-5 database built from the schema the
 * released build shipped, because Room's own migration test helper would need an exported
 * schema and the app keeps `exportSchema = false`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MigrationTest {

    @Test
    fun migration5To6AddsTheColumnAndKeepsExistingScans() {
        val database = versionFiveDatabase()
        try {
            database.execSQL(
                "INSERT INTO scans (title, extractedText, language, wordCount, charCount, " +
                    "imageUri, createdAt, pageOrder) VALUES ('Old page', 'old text', 'en', 2, 8, '', 1, 0)",
            )

            AppDatabase.MIGRATION_5_6.migrate(database)

            assertTrue(columnNames(database, "scans").contains("detectedLanguage"))
            database.query("SELECT title, detectedLanguage FROM scans").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("Old page", cursor.getString(0))
                assertNull(cursor.getString(1))
            }
        } finally {
            database.close()
        }
    }

    @Test
    fun theMigratedColumnAcceptsADetectedLanguage() {
        val database = versionFiveDatabase()
        try {
            database.execSQL(
                "INSERT INTO scans (title, extractedText, language, wordCount, charCount, " +
                    "imageUri, createdAt, pageOrder) VALUES ('Old page', 'old text', 'en', 2, 8, '', 1, 0)",
            )

            AppDatabase.MIGRATION_5_6.migrate(database)
            database.execSQL("UPDATE scans SET detectedLanguage = 'hi' WHERE title = 'Old page'")

            database.query("SELECT detectedLanguage FROM scans").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("hi", cursor.getString(0))
            }
        } finally {
            database.close()
        }
    }

    /** A version-5 `scan.db` in memory: the `scans` and `folders` tables as 0.1.0 had them. */
    private fun versionFiveDatabase(): SupportSQLiteDatabase {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val configuration = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(null)
            .callback(object : SupportSQLiteOpenHelper.Callback(5) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS scans (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            title TEXT NOT NULL,
                            extractedText TEXT NOT NULL,
                            language TEXT NOT NULL,
                            wordCount INTEGER NOT NULL,
                            charCount INTEGER NOT NULL,
                            imageUri TEXT NOT NULL,
                            createdAt INTEGER NOT NULL,
                            isDeleted INTEGER NOT NULL DEFAULT 0,
                            deletedAt INTEGER,
                            folderId INTEGER,
                            pageOrder INTEGER NOT NULL DEFAULT 0
                        )
                        """.trimIndent(),
                    )
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS folders (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            name TEXT NOT NULL,
                            createdAt INTEGER NOT NULL,
                            isDeleted INTEGER NOT NULL DEFAULT 0,
                            deletedAt INTEGER,
                            serverKey TEXT NOT NULL DEFAULT '',
                            pool TEXT NOT NULL DEFAULT 'batch'
                        )
                        """.trimIndent(),
                    )
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()
        return FrameworkSQLiteOpenHelperFactory().create(configuration).writableDatabase
    }

    private fun columnNames(database: SupportSQLiteDatabase, table: String): List<String> =
        database.query("PRAGMA table_info($table)").use { cursor ->
            val names = mutableListOf<String>()
            val nameIndex = cursor.getColumnIndex("name")
            while (cursor.moveToNext()) names.add(cursor.getString(nameIndex))
            names
        }
}
