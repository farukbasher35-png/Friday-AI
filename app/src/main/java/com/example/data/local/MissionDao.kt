package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MissionDao {
    @Query("SELECT * FROM missions ORDER BY scheduledTimeMillis ASC")
    fun getAllMissions(): Flow<List<MissionEntity>>

    @Query("SELECT * FROM missions WHERE isCompleted = 0 ORDER BY scheduledTimeMillis ASC")
    fun getActiveMissions(): Flow<List<MissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMission(mission: MissionEntity): Long

    @Update
    suspend fun updateMission(mission: MissionEntity)

    @Delete
    suspend fun deleteMission(mission: MissionEntity)

    @Query("DELETE FROM missions WHERE id = :id")
    suspend fun deleteMissionById(id: Int)

    @Query("UPDATE missions SET isCompleted = :completed WHERE id = :id")
    suspend fun setMissionCompleted(id: Int, completed: Boolean)

    @Query("SELECT COUNT(*) FROM missions WHERE isCompleted = 0")
    suspend fun getActiveMissionCount(): Int
}
