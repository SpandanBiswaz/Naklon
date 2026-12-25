package com.spandan.naklon.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation
import java.util.UUID

/**
 * Represents a subject notebook (e.g., Physics, Calculus, CS).
 * Soft-deleted via [isDeleted] and reconciled via [updatedAt] during Drive sync.
 */
@Entity(tableName = "notebooks")
data class Notebook(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val colorHex: String = "#A1A1AA",
    val isDeleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Core Markdown + LaTeX note entity stored locally in Room.
 * [attachments] stores comma-separated relative filenames inside the local `assets/` directory.
 */
@Entity(
    tableName = "notes",
    foreignKeys = [
        ForeignKey(
            entity = Notebook::class,
            parentColumns = ["id"],
            childColumns = ["notebookId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("notebookId"),
        Index("isDeleted"),
        Index("isPinned"),
        Index("updatedAt")
    ]
)
data class Note(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val content: String = "",
    val notebookId: String? = null,
    val isPinned: Boolean = false,
    val isDeleted: Boolean = false,
    val driveFileId: String? = null,
    val attachments: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Freeform tag attached to notes via [NoteTagCrossRef].
 */
@Entity(
    tableName = "tags",
    indices = [Index(value = ["name"], unique = true)]
)
data class Tag(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val isDeleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Many-to-many join entity between [Note] and [Tag].
 */
@Entity(
    tableName = "note_tag_cross_ref",
    primaryKeys = ["noteId", "tagId"],
    foreignKeys = [
        ForeignKey(
            entity = Note::class,
            parentColumns = ["id"],
            childColumns = ["noteId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Tag::class,
            parentColumns = ["id"],
            childColumns = ["tagId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tagId")]
)
data class NoteTagCrossRef(
    val noteId: String,
    val tagId: String,
    val isDeleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Projection combining a [Note] with its associated [Tag]s.
 */
data class NoteWithTags(
    @Embedded val note: Note,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = NoteTagCrossRef::class,
            parentColumn = "noteId",
            entityColumn = "tagId"
        )
    )
    val tags: List<Tag> = emptyList()
)
