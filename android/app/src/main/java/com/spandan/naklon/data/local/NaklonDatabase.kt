package com.spandan.naklon.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Notebook::class,
        Note::class,
        Tag::class,
        NoteTagCrossRef::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NaklonDatabase : RoomDatabase() {
    abstract fun notebookDao(): NotebookDao
    abstract fun noteDao(): NoteDao
    abstract fun tagDao(): TagDao

    companion object {
        private const val DB_NAME = "naklon.db"

        @Volatile
        private var instance: NaklonDatabase? = null

        fun getInstance(context: Context): NaklonDatabase =
            instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { instance = it }
            }

        private fun buildDatabase(context: Context): NaklonDatabase =
            Room.databaseBuilder(context, NaklonDatabase::class.java, DB_NAME)
                .addCallback(SeedCallback(context))
                .fallbackToDestructiveMigration()
                .build()

        private class SeedCallback(
            private val context: Context
        ) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    val database = getInstance(context)
                    val now = System.currentTimeMillis()
                    val nbGeneral = Notebook(id = "nb-general", name = "General", updatedAt = now)
                    val nbMath = Notebook(id = "nb-math", name = "Math", updatedAt = now)
                    val nbPhysics = Notebook(id = "nb-physics", name = "Physics", updatedAt = now)
                    val nbCs = Notebook(id = "nb-cs", name = "CS", updatedAt = now)

                    database.notebookDao().upsert(nbGeneral)
                    database.notebookDao().upsert(nbMath)
                    database.notebookDao().upsert(nbPhysics)
                    database.notebookDao().upsert(nbCs)

                    database.noteDao().upsert(
                        Note(
                            id = "welcome-note",
                            title = "Welcome to Naklon",
                            notebookId = nbGeneral.id,
                            isPinned = true,
                            content = """
                                # Naklon — Student Notepad

                                Free, open-source, ad-free, and **local-first**. Everything lives on your device and optionally syncs to your own Google Drive (`Naklon/` folder).

                                ## Quick Checklist
                                - [x] Write notes in clean Markdown
                                - [ ] Organize classes by subject notebook
                                - [ ] Connect Google Drive for automatic background sync

                                ## Inline & Block LaTeX Math
                                Inline energy: ${'$'}E = mc^2${'$'} and quadratic formula:

                                ${'$'}${'$'}
                                x = \frac{-b \pm \sqrt{b^2 - 4ac}}{2a}
                                ${'$'}${'$'}

                                ## Code Blocks
                                ```kotlin
                                fun greet(student: String) = "Keep building, ${'$'}student!"
                                ```
                            """.trimIndent(),
                            createdAt = now,
                            updatedAt = now
                        )
                    )
                }
            }
        }
    }
}
