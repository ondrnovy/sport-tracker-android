package com.ondrnovy.sporttracker.domain.model

/**
 * Filter applied on the list screen. [ALL] merges both stores, the others narrow the
 * feed down to a single [StorageType].
 */
enum class StorageFilter {
    ALL,
    LOCAL,
    REMOTE,
    ;

    val storageType: StorageType?
        get() = when (this) {
            ALL -> null
            LOCAL -> StorageType.LOCAL
            REMOTE -> StorageType.REMOTE
        }
}
