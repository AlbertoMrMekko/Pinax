package com.albertomrmekko.pinax.data

internal sealed interface TagFilter {
    data object Untagged : TagFilter
    data class Tagged(val tagId: Long) : TagFilter
}

internal object ItemFilters {
    fun apply(items: List<ItemEntity>, assignments: List<ItemTagEntity>, search: String, filters: Map<Long, TagFilter>): List<ItemEntity> {
        val normalizedSearch = NameRules.normalize(search)
        val assigned = assignments.associateBy { it.itemId to it.tagTypeId }
        return items.filter { item ->
            (normalizedSearch.isEmpty() || NameRules.normalize(item.name).contains(normalizedSearch)) &&
                filters.all { (typeId, filter) ->
                    val tagId = assigned[item.id to typeId]?.tagId
                    when (filter) {
                        TagFilter.Untagged -> tagId == null
                        is TagFilter.Tagged -> tagId == filter.tagId
                    }
                }
        }
    }
}
