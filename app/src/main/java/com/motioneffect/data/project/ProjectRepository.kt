package com.motioneffect.data.project

import com.motioneffect.core.model.EditorProject

/**
 * Persistence boundary for editor projects.
 * The first implementation can be backed by Room; the editor engine depends only on this contract.
 */
interface ProjectRepository {
    suspend fun getAll(): List<EditorProject>
    suspend fun getById(projectId: String): EditorProject?
    suspend fun save(project: EditorProject)
    suspend fun delete(projectId: String)
}
