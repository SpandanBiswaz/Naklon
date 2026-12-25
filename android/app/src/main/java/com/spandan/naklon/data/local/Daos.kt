package com.spandan.naklon.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface NotebookDao {
    @Query("SELECT * FROM notebooks WHERE isDeleted = 0 ORDER BY name ASC")
    fun observeAll(): Flow<List<Notebook>>

    @Query("SELECT * FROM notebooks")
    suspend fun getAllIncludingDeleted(): List<Notebook>

    @Query("SELECT * FROM notebooks WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): Notebook?

    @Upsert
    suspend fun upsert(notebook: Notebook)

    @Query("UPDATE notebooks SET isDeleted = 1, updatedAt = :timestamp WHERE id = :id")
    suspend fun softDelete(id: String, timestamp: Long = System.currentTimeMillis())
}

@Dao
interface NoteDao {
    @Transaction
    @Query("SELECT * FROM notes WHERE isDeleted = 0 ORDER BY isPinned DESC, updatedAt DESC")
    fun observeAllWithTags(): Flow<List<NoteWithTags>>

    @Transaction
    @Query(
        "SELECT * FROM notes WHERE isDeleted = 0 AND notebookId = :notebookId " +
            "ORDER BY isPinned DESC, updatedAt DESC"
    )
    fun observeByNotebookWithTags(notebookId: String): Flow<List<NoteWithTags>>

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): Note?

    @Query("SELECT * FROM notes")
    suspend fun getAllIncludingDeleted(): List<Note>

    @Upsert
    suspend fun upsert(note: Note)

    @Query("UPDATE notes SET isPinned = :pinned, updatedAt = :timestamp WHERE id = :id")
    suspend fun setPinned(id: String, pinned: Boolean, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE notes SET isDeleted = 1, updatedAt = :timestamp WHERE id = :id")
    suspend fun softDelete(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE notes SET driveFileId = :driveFileId WHERE id = :id")
    suspend fun setDriveFileId(id: String, driveFileId: String)
}

@Dao
interface TagDao {
    @Query("SELECT * FROM tags WHERE isDeleted = 0 ORDER BY name ASC")
    fun observeAll(): Flow<List<Tag>>

    @Query("SELECT * FROM tags WHERE name = :name LIMIT 1")
    suspend fun getByName(name: String): Tag?

    @Upsert
    suspend fun upsert(tag: Tag)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun attachTag(crossRef: NoteTagCrossRef)

    @Query("DELETE FROM note_tag_cross_ref WHERE noteId = :noteId AND tagId = :tagId")
    suspend fun detachTag(noteId: String, tagId: String)
}
