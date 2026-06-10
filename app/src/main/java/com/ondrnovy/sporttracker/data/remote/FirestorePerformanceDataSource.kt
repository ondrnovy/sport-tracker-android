package com.ondrnovy.sporttracker.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.ondrnovy.sporttracker.data.remote.dto.PerformanceDto
import com.ondrnovy.sporttracker.domain.model.Performance
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Cloud Firestore implementation of the remote store.
 *
 * Firebase is treated as optional: if no `google-services.json` was bundled, no
 * [FirebaseApp] is initialised, [isConfigured] is `false`, reads emit an empty list and
 * writes fail with a clear [RemoteNotConfiguredException]. This keeps the app fully
 * functional on local storage alone.
 */
class FirestorePerformanceDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) : RemotePerformanceDataSource {

    override val isConfigured: Boolean
        get() = FirebaseApp.getApps(context).isNotEmpty()

    private fun collectionOrNull(): CollectionReference? =
        if (isConfigured) FirebaseFirestore.getInstance().collection(COLLECTION) else null

    override fun observeAll(): Flow<List<Performance>> = callbackFlow {
        val collection = collectionOrNull()
        if (collection == null) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }
        val registration = collection
            .orderBy(FIELD_CREATED_AT, Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.documents
                    ?.mapNotNull { it.toObject(PerformanceDto::class.java) }
                    ?.map { it.toDomain() }
                    .orEmpty()
                trySend(items)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun add(performance: Performance) {
        val collection = collectionOrNull() ?: throw RemoteNotConfiguredException()
        collection.document(performance.id).set(performance.toDto()).await()
    }

    override suspend fun delete(id: String) {
        val collection = collectionOrNull() ?: throw RemoteNotConfiguredException()
        collection.document(id).delete().await()
    }

    private companion object {
        const val COLLECTION = "performances"
        const val FIELD_CREATED_AT = "createdAt"
    }
}
