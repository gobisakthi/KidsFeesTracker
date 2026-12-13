package com.personal.kidsfeestracker.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.personal.kidsfeestracker.data.local.entity.KidEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KidDao {
    @Query("SELECT * FROM kids ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<KidEntity>>

    @Query("SELECT * FROM kids WHERE id = :kidId")
    fun observeById(kidId: Long): Flow<KidEntity?>

    @Query("SELECT * FROM kids WHERE id = :kidId")
    suspend fun getById(kidId: Long): KidEntity?

    @Query("SELECT * FROM kids ORDER BY id ASC")
    suspend fun getAll(): List<KidEntity>

    @Query("DELETE FROM kids")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllReplace(kids: List<KidEntity>)

    @Insert
    suspend fun insert(kid: KidEntity): Long

    @Update
    suspend fun update(kid: KidEntity)

    @Delete
    suspend fun delete(kid: KidEntity)
}