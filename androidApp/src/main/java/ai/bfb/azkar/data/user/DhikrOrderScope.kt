package ai.bfb.azkar.data.user

/**
 * Builds the stable personalization-order scope for a collection or one of its subgroups.
 * Keep the legacy collection ID unchanged when no subgroup is selected.
 */
internal fun dhikrOrderScopeId(collectionId: String, subgroupId: String?): String =
    subgroupId?.let { "${collectionId}::subgroup::${it}" } ?: collectionId
