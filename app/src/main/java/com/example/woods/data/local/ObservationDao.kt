package com.example.woods.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ObservationDao {

    @Query(
        """
        SELECT * FROM observations
        ORDER BY createdAt DESC, id DESC
        """
    )
    fun observeAll(): Flow<List<ObservationEntity>>

    @Query(
        """
        SELECT * FROM observations
        WHERE id = :id
        LIMIT 1
        """
    )
    suspend fun findById(id: Long): ObservationEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(observation: ObservationEntity): Long

    // treeId is the existing database column. It now stores the solution ID.
    @Query("SELECT * FROM observations WHERE treeId = :solutionId ORDER BY createdAt DESC, id DESC")
    fun observeBySolution(solutionId: String): Flow<List<ObservationEntity>>

    @Query("DELETE FROM observations WHERE id = :id AND treeId = :solutionId")
    suspend fun deleteForSolution(id: Long, solutionId: String): Int

    @Query("DELETE FROM observations WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}