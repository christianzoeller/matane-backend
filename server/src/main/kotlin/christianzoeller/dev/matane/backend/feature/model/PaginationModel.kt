package christianzoeller.dev.matane.backend.feature.model

import kotlinx.serialization.Serializable

@Serializable
internal data class PaginationModel(
    val currentOffset: Int,
    val limit: Int,
    val nextOffset: Int,
    val totalRecords: Int
) {
    init {
        require(currentOffset >= 0)
        require(limit > 0)
        require(nextOffset > 0)
        require(totalRecords > 0)
    }
}
