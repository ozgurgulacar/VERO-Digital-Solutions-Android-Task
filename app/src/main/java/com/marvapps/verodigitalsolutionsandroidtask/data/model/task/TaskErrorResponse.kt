package com.marvapps.verodigitalsolutionsandroidtask.data.model.task

data class TaskErrorResponse(
    val error: ErrorDetail,
    val debug: DebugInfo
)

data class ErrorDetail(
    val code: Int,
    val message: String
)

data class DebugInfo(
    val source: String,
    val stages: Stages
)

data class Stages(
    val success: List<String>,
    val failure: List<String>
)
