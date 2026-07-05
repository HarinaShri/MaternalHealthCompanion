package com.agcodehers.maternalhealth.managers

import android.util.Log
import com.agcodehers.maternalhealth.models.DietPlan
import com.agcodehers.maternalhealth.models.MedicineReminder
import com.agcodehers.maternalhealth.models.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException

object FirestoreManager {
    private val firestore by lazy { FirebaseFirestore.getInstance() }
    private val auth by lazy { FirebaseAuth.getInstance() }

    private val currentUserUid: String?
        get() = auth.currentUser?.uid

    // User Profile
    suspend fun saveUserProfile(profile: UserProfile): Boolean {
        val uid = currentUserUid ?: return false
        return try {
            withTimeout(10000) {
                firestore.collection("users").document(uid)
                    .set(profile).await()
            }
            true
        } catch (e: TimeoutCancellationException) {
            Log.e("FirestoreManager", "Timeout saving profile", e)
            false
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error saving profile", e)
            false
        }
    }

    suspend fun getUserProfile(): UserProfile? {
        val uid = currentUserUid ?: return null
        return try {
            val document = firestore.collection("users").document(uid).get().await()
            document.toObject(UserProfile::class.java)
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error getting profile", e)
            null
        }
    }

    fun getUserProfileFlow(): Flow<UserProfile?> = callbackFlow {
        val uid = currentUserUid
        if (uid == null) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val listener = firestore.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Error listening to profile", error)
                    trySend(null)
                    return@addSnapshotListener
                }
                val profile = snapshot?.toObject(UserProfile::class.java)
                trySend(profile)
            }
        awaitClose { listener.remove() }
    }

    // Diet Plans
    suspend fun addDietPlan(description: String, time: String): DietPlan? {
        val uid = currentUserUid ?: return null
        return try {
            withTimeout(10000) {
                val collection = fileDietPlansCollection(uid)
                val docRef = collection.document()
                val dietPlan = DietPlan(id = docRef.id, description = description, time = time)
                docRef.set(dietPlan).await()
                dietPlan
            }
        } catch (e: TimeoutCancellationException) {
            Log.e("FirestoreManager", "Timeout adding diet plan", e)
            null
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error adding diet plan", e)
            null
        }
    }

    suspend fun updateDietPlan(dietPlan: DietPlan): Boolean {
        val uid = currentUserUid ?: return false
        return try {
            withTimeout(10000) {
                fileDietPlansCollection(uid).document(dietPlan.id)
                    .set(dietPlan).await()
            }
            true
        } catch (e: TimeoutCancellationException) {
            Log.e("FirestoreManager", "Timeout updating diet plan", e)
            false
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating diet plan", e)
            false
        }
    }

    suspend fun deleteDietPlan(dietId: String): Boolean {
        val uid = currentUserUid ?: return false
        return try {
            fileDietPlansCollection(uid).document(dietId).delete().await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error deleting diet plan", e)
            false
        }
    }

    fun getDietPlansFlow(): Flow<List<DietPlan>> = callbackFlow {
        val uid = currentUserUid
        if (uid == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val listener = fileDietPlansCollection(uid).orderBy("timestamp")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Error listening to diet plans", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { it.toObject(DietPlan::class.java) } ?: emptyList()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    // Medicine Reminders
    suspend fun addMedicine(name: String, time: String): MedicineReminder? {
        val uid = currentUserUid ?: run {
            Log.e("FirestoreManager", "Cannot add medicine: User UID is null")
            return null
        }
        return try {
            withTimeout(10000) {
                val collection = fileMedicinesCollection(uid)
                val docRef = collection.document()
                // Important: Use System.currentTimeMillis() or Firestore ServerTimestamp to ensure orderBy works
                val medicine = MedicineReminder(
                    id = docRef.id, 
                    name = name, 
                    time = time,
                    timestamp = System.currentTimeMillis()
                )
                docRef.set(medicine).await()
                Log.d("FirestoreManager", "Successfully saved medicine: ${medicine.name}")
                medicine
            }
        } catch (e: TimeoutCancellationException) {
            Log.e("FirestoreManager", "Timeout adding medicine", e)
            null
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error adding medicine to Firestore: ${e.message}", e)
            null
        }
    }

    suspend fun updateMedicine(medicine: MedicineReminder): Boolean {
        val uid = currentUserUid ?: return false
        return try {
            fileMedicinesCollection(uid).document(medicine.id)
                .set(medicine).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error updating medicine", e)
            false
        }
    }

    suspend fun deleteMedicine(medicineId: String): Boolean {
        val uid = currentUserUid ?: return false
        return try {
            fileMedicinesCollection(uid).document(medicineId).delete().await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error deleting medicine", e)
            false
        }
    }

    /** One-shot fetch of all medicines – used by BootReceiver to reschedule alarms. */
    suspend fun getMedicinesOnce(): List<MedicineReminder> {
        val uid = currentUserUid ?: return emptyList()
        return try {
            fileMedicinesCollection(uid).get().await()
                .documents.mapNotNull { it.toObject(MedicineReminder::class.java) }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error fetching medicines once", e)
            emptyList()
        }
    }

    fun getMedicinesFlow(): Flow<List<MedicineReminder>> = callbackFlow {
        val uid = currentUserUid
        if (uid == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val listener = fileMedicinesCollection(uid).orderBy("timestamp")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreManager", "Error listening to medicines", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { it.toObject(MedicineReminder::class.java) } ?: emptyList()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }

    suspend fun getDietPlansOnce(): List<DietPlan> {
        val uid = currentUserUid ?: return emptyList()
        return try {
            fileDietPlansCollection(uid).get().await()
                .documents.mapNotNull { it.toObject(DietPlan::class.java) }
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Error fetching diet plans once", e)
            emptyList()
        }
    }

    private fun fileDietPlansCollection(uid: String) = firestore.collection("users").document(uid).collection("dietPlans")
    private fun fileMedicinesCollection(uid: String) = firestore.collection("users").document(uid).collection("medicines")
}
