package com.example.data.repository

import com.example.data.local.MissionDao
import com.example.data.local.MissionEntity
import kotlinx.coroutines.flow.Flow

class MissionRepository(private val missionDao: MissionDao) {
    val allMissions: Flow<List<MissionEntity>> = missionDao.getAllMissions()
    val activeMissions: Flow<List<MissionEntity>> = missionDao.getActiveMissions()

    suspend fun insertMission(mission: MissionEntity): Long = missionDao.insertMission(mission)

    suspend fun updateMission(mission: MissionEntity) = missionDao.updateMission(mission)

    suspend fun deleteMission(mission: MissionEntity) = missionDao.deleteMission(mission)

    suspend fun deleteMissionById(id: Int) = missionDao.deleteMissionById(id)

    suspend fun setMissionCompleted(id: Int, completed: Boolean) =
        missionDao.setMissionCompleted(id, completed)

    suspend fun getActiveCount(): Int = missionDao.getActiveMissionCount()
}
