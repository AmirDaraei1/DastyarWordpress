package ir.wordpressdashboard.datasource

import ir.wordpressdashboard.api.TorobApi
import ir.wordpressdashboard.model.TorobSearchResponseDto
import javax.inject.Inject

class SalesEngineRemoteDataSource @Inject constructor(
    private val torobApi: TorobApi
) {
    suspend fun searchTorob(query: String): TorobSearchResponseDto =
        torobApi.search(query = query, page = 0)
}
