package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

interface ProgressRepository {
    val isCloudBacked: Boolean
    fun observeProfile(userId: String): Flow<PlayerProfile?>
    fun observeStageRecords(userId: String): Flow<Map<Int, StageRecord>>
    fun observeGlobalStageRecords(): Flow<Map<Int, GlobalStageRecord>>
    suspend fun ensureProfileInitialized(rawDisplayName: String?): Result<Unit>
    suspend fun updatePreferences(viewMode: BoardViewMode, language: AppLanguage): Result<Unit>
    suspend fun recordStageCompletion(
        stageNumber: Int,
        starsEarned: Int,
        scoreEarned: Int,
        elapsedSeconds: Int,
        pairCount: Int,
        maxComboInStage: Int,
        currentRecords: Map<Int, StageRecord>,
        currentProfile: PlayerProfile
    ): Result<StageRecordComparison?>
}

class PlayerProgressRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : ProgressRepository {
    override val isCloudBacked: Boolean = true

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun stageDocId(stageNumber: Int): String =
        "stage_%03d".format(stageNumber.coerceIn(1, 100))

    override fun observeProfile(userId: String): Flow<PlayerProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch for profile stream." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            PlayerProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    override fun observeStageRecords(userId: String): Flow<Map<Int, StageRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch for stageRecords stream." }
        val path = "users/$uid/stageRecords"
        emitAll(
            db.collection("users").document(uid).collection("stageRecords")
                .snapshots()
                .map { querySnapshot ->
                    querySnapshot.toObjects(
                        StageRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).associateBy { it.stageNumber.toInt() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override fun observeGlobalStageRecords(): Flow<Map<Int, GlobalStageRecord>> = flow {
        val uid = requireUserId()
        val path = "globalStageRecords"
        emitAll(
            db.collection("globalStageRecords")
                .snapshots()
                .map { querySnapshot ->
                    querySnapshot.toObjects(
                        GlobalStageRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).associateBy { it.stageNumber.toInt() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    // Gracefully degrade to empty map if global records fail rather than crashing core profile flow
                    emit(emptyMap())
                }
        )
    }

    override suspend fun ensureProfileInitialized(rawDisplayName: String?): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val cleanName = rawDisplayName
                    ?.trim()
                    ?.take(60)
                    ?.takeIf { it.isNotEmpty() }
                    ?: "हिमाली खेलाडी"
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "highestUnlockedStage" to 1,
                    "totalStars" to 0,
                    "totalScore" to 0,
                    "stagesCompleted" to 0,
                    "bestCombo" to 0,
                    "preferredViewMode" to BoardViewMode.ISO_3D.wireValue,
                    "preferredLanguage" to AppLanguage.NEPALI.wireValue,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updatePreferences(
        viewMode: BoardViewMode,
        language: AppLanguage
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "preferredViewMode" to viewMode.wireValue,
                    "preferredLanguage" to language.cloudWireValue,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun recordStageCompletion(
        stageNumber: Int,
        starsEarned: Int,
        scoreEarned: Int,
        elapsedSeconds: Int,
        pairCount: Int,
        maxComboInStage: Int,
        currentRecords: Map<Int, StageRecord>,
        currentProfile: PlayerProfile
    ): Result<StageRecordComparison?> {
        var activePath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val boundedStage = stageNumber.coerceIn(1, 100)
            val boundedStars = starsEarned.coerceIn(1, 3)
            val boundedScore = scoreEarned.coerceIn(0, 1_000_000)
            val boundedTime = elapsedSeconds.coerceIn(1, 86_400)
            val speedPpm = ((pairCount.coerceAtLeast(1) * 60) / boundedTime).coerceIn(1, 600)
            val safeName = currentProfile.displayName.trim().take(60).ifEmpty { "हिमाली खेलाडी" }

            val stageDoc = db.collection("users")
                .document(uid)
                .collection("stageRecords")
                .document(stageDocId(boundedStage))
            activePath = stageDoc.path

            val existingRecord = currentRecords[boundedStage]
            val previousPersonalBest = existingRecord?.bestTimeSeconds?.toInt()
            val isPersonalBest = previousPersonalBest == null || boundedTime < previousPersonalBest
            val newBestStars = maxOf(existingRecord?.stars?.toInt() ?: 0, boundedStars).coerceIn(1, 3)
            val newBestScore = maxOf(existingRecord?.bestScore?.toInt() ?: 0, boundedScore).coerceIn(0, 1_000_000)
            val newBestTime = if (existingRecord == null) {
                boundedTime
            } else {
                minOf(existingRecord.bestTimeSeconds.toInt(), boundedTime).coerceIn(1, 86_400)
            }
            val newPlays = ((existingRecord?.playsCount?.toInt() ?: 0) + 1).coerceIn(1, 100_000)

            if (existingRecord == null) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "stageNumber" to boundedStage,
                    "stars" to newBestStars,
                    "bestScore" to newBestScore,
                    "bestTimeSeconds" to newBestTime,
                    "playsCount" to newPlays,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                stageDoc.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "stars" to newBestStars,
                    "bestScore" to newBestScore,
                    "bestTimeSeconds" to newBestTime,
                    "playsCount" to newPlays,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                stageDoc.update(updatePayload).await()
            }

            // Recompute cumulative profile aggregates accurately
            val updatedMap = currentRecords.toMutableMap()
            updatedMap[boundedStage] = StageRecord(
                id = stageDocId(boundedStage),
                userId = uid,
                stageNumber = boundedStage.toLong(),
                stars = newBestStars.toLong(),
                bestScore = newBestScore.toLong(),
                bestTimeSeconds = newBestTime.toLong(),
                playsCount = newPlays.toLong()
            )

            val nextUnlocked = maxOf(
                currentProfile.highestUnlockedStage.toInt(),
                (boundedStage + 1).coerceAtMost(100)
            ).coerceIn(1, 100)
            val totalStars = updatedMap.values.sumOf { it.stars.toInt() }.coerceIn(0, 300)
            val totalScore = updatedMap.values.sumOf { it.bestScore }.coerceIn(0L, 100_000_000L).toInt()
            val stagesCompleted = updatedMap.size.coerceIn(0, 100)
            val bestCombo = maxOf(currentProfile.bestCombo.toInt(), maxComboInStage).coerceIn(0, 200)

            val profileDoc = db.collection("users").document(uid)
            activePath = profileDoc.path
            profileDoc.update(
                mapOf(
                    "displayName" to safeName,
                    "highestUnlockedStage" to nextUnlocked,
                    "totalStars" to totalStars,
                    "totalScore" to totalScore,
                    "stagesCompleted" to stagesCompleted,
                    "bestCombo" to bestCombo,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Atomically check & update Global Community Speed Record for this stage!
            val globalDoc = db.collection("globalStageRecords").document(stageDocId(boundedStage))
            activePath = globalDoc.path
            val comparison = try {
                db.runTransaction { txn ->
                    val snap = txn.get(globalDoc)
                    if (!snap.exists()) {
                        val createGlobal = mapOf(
                            "stageNumber" to boundedStage,
                            "recordHolderUid" to uid,
                            "recordHolderName" to safeName,
                            "fastestTimeSeconds" to boundedTime,
                            "bestScore" to boundedScore,
                            "speedPairsPerMin" to speedPpm,
                            "previousHolderName" to "",
                            "previousFastestSeconds" to 0,
                            "recordBreakCount" to 1,
                            "totalClearCount" to 1,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        txn.set(globalDoc, createGlobal)
                        StageRecordComparison(
                            elapsedSeconds = boundedTime,
                            speedPairsPerMin = speedPpm,
                            isPersonalBest = isPersonalBest,
                            previousPersonalBestSeconds = previousPersonalBest,
                            outcome = GlobalRecordOutcome.FIRST_GLOBAL_RECORD,
                            globalHolderName = safeName,
                            globalFastestSeconds = boundedTime,
                            globalSpeedPairsPerMin = speedPpm,
                            previousGlobalHolderName = "",
                            previousGlobalFastestSeconds = 0,
                            recordBreakCount = 1,
                            totalClearCount = 1
                        )
                    } else {
                        val existingGlobal = snap.toObject(
                            GlobalStageRecord::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: GlobalStageRecord(stageNumber = boundedStage.toLong())
                        val curFastest = existingGlobal.fastestTimeSeconds.toInt().coerceIn(1, 86_400)
                        val curHolderUid = existingGlobal.recordHolderUid
                        val curHolderName = existingGlobal.recordHolderName.trim().take(60).ifEmpty { "हिमाली विजेता" }
                        val nextClears = (existingGlobal.totalClearCount.toInt() + 1).coerceIn(1, 1_000_000)

                        if (boundedTime < curFastest) {
                            val nextBreaks = (existingGlobal.recordBreakCount.toInt() + 1).coerceIn(1, 1_000_000)
                            txn.update(
                                globalDoc,
                                mapOf(
                                    "recordHolderUid" to uid,
                                    "recordHolderName" to safeName,
                                    "fastestTimeSeconds" to boundedTime,
                                    "bestScore" to boundedScore,
                                    "speedPairsPerMin" to speedPpm,
                                    "previousHolderName" to curHolderName,
                                    "previousFastestSeconds" to curFastest,
                                    "recordBreakCount" to nextBreaks,
                                    "totalClearCount" to nextClears,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                            val outcome = if (curHolderUid == uid) {
                                GlobalRecordOutcome.IMPROVED_OWN_GLOBAL_RECORD
                            } else {
                                GlobalRecordOutcome.BROKE_OTHER_GLOBAL_RECORD
                            }
                            StageRecordComparison(
                                elapsedSeconds = boundedTime,
                                speedPairsPerMin = speedPpm,
                                isPersonalBest = isPersonalBest,
                                previousPersonalBestSeconds = previousPersonalBest,
                                outcome = outcome,
                                globalHolderName = safeName,
                                globalFastestSeconds = boundedTime,
                                globalSpeedPairsPerMin = speedPpm,
                                previousGlobalHolderName = curHolderName,
                                previousGlobalFastestSeconds = curFastest,
                                recordBreakCount = nextBreaks,
                                totalClearCount = nextClears
                            )
                        } else {
                            txn.update(
                                globalDoc,
                                mapOf(
                                    "totalClearCount" to nextClears,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                            val outcome = if (curHolderUid == uid) {
                                GlobalRecordOutcome.STILL_GLOBAL_HOLDER
                            } else {
                                GlobalRecordOutcome.BEHIND_GLOBAL_RECORD
                            }
                            StageRecordComparison(
                                elapsedSeconds = boundedTime,
                                speedPairsPerMin = speedPpm,
                                isPersonalBest = isPersonalBest,
                                previousPersonalBestSeconds = previousPersonalBest,
                                outcome = outcome,
                                globalHolderName = curHolderName,
                                globalFastestSeconds = curFastest,
                                globalSpeedPairsPerMin = existingGlobal.speedPairsPerMin.toInt(),
                                previousGlobalHolderName = existingGlobal.previousHolderName,
                                previousGlobalFastestSeconds = existingGlobal.previousFastestSeconds.toInt(),
                                recordBreakCount = existingGlobal.recordBreakCount.toInt(),
                                totalClearCount = nextClears
                            )
                        }
                    }
                }.await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, activePath)
                null
            }

            Result.success(comparison)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, activePath)
            Result.failure(e)
        }
    }
}

/**
 * Device-local Guest / Demo Mode repository used when the player taps "Continue without Login".
 * Never touches Firestore or anonymous auth; hides global community speed records until Gmail login!
 */
class LocalGuestProgressRepository(context: Context) : ProgressRepository {
    override val isCloudBacked: Boolean = false

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val profileFlow = kotlinx.coroutines.flow.MutableStateFlow(loadProfile())
    private val recordsFlow = kotlinx.coroutines.flow.MutableStateFlow(loadStageRecords())

    private fun loadProfile(): PlayerProfile {
        return PlayerProfile(
            id = GUEST_USER_ID,
            userId = GUEST_USER_ID,
            displayName = prefs.getString(KEY_DISPLAY_NAME, "अतिथि खेलाडी") ?: "अतिथि खेलाडी",
            highestUnlockedStage = prefs.getInt(KEY_HIGHEST_STAGE, 1).toLong(),
            totalStars = prefs.getInt(KEY_TOTAL_STARS, 0).toLong(),
            totalScore = prefs.getInt(KEY_TOTAL_SCORE, 0).toLong(),
            stagesCompleted = prefs.getInt(KEY_STAGES_COMPLETED, 0).toLong(),
            bestCombo = prefs.getInt(KEY_BEST_COMBO, 0).toLong(),
            preferredViewMode = prefs.getString(KEY_VIEW_MODE, BoardViewMode.ISO_3D.wireValue)
                ?: BoardViewMode.ISO_3D.wireValue,
            preferredLanguage = prefs.getString(KEY_LANGUAGE, AppLanguage.NEPALI.wireValue)
                ?: AppLanguage.NEPALI.wireValue
        )
    }

    private fun loadStageRecords(): Map<Int, StageRecord> {
        val result = mutableMapOf<Int, StageRecord>()
        for (stage in 1..100) {
            val raw = prefs.getString("stage_rec_$stage", null) ?: continue
            val parts = raw.split(",")
            if (parts.size == 4) {
                val stars = parts[0].toLongOrNull() ?: continue
                val bestScore = parts[1].toLongOrNull() ?: continue
                val bestTime = parts[2].toLongOrNull() ?: continue
                val plays = parts[3].toLongOrNull() ?: continue
                result[stage] = StageRecord(
                    id = "stage_%03d".format(stage),
                    userId = GUEST_USER_ID,
                    stageNumber = stage.toLong(),
                    stars = stars,
                    bestScore = bestScore,
                    bestTimeSeconds = bestTime,
                    playsCount = plays
                )
            }
        }
        return result
    }

    override fun observeProfile(userId: String): Flow<PlayerProfile?> = profileFlow

    override fun observeStageRecords(userId: String): Flow<Map<Int, StageRecord>> = recordsFlow

    override fun observeGlobalStageRecords(): Flow<Map<Int, GlobalStageRecord>> = flowOf(emptyMap())

    override suspend fun ensureProfileInitialized(rawDisplayName: String?): Result<Unit> {
        val cleanName = rawDisplayName?.trim()?.take(60)?.takeIf { it.isNotEmpty() } ?: "अतिथि खेलाडी"
        if (!prefs.contains(KEY_DISPLAY_NAME)) {
            prefs.edit().putString(KEY_DISPLAY_NAME, cleanName).apply()
            profileFlow.value = loadProfile()
        }
        return Result.success(Unit)
    }

    override suspend fun updatePreferences(
        viewMode: BoardViewMode,
        language: AppLanguage
    ): Result<Unit> {
        prefs.edit()
            .putString(KEY_VIEW_MODE, viewMode.wireValue)
            .putString(KEY_LANGUAGE, language.wireValue)
            .apply()
        profileFlow.value = profileFlow.value.copy(
            preferredViewMode = viewMode.wireValue,
            preferredLanguage = language.wireValue
        )
        return Result.success(Unit)
    }

    override suspend fun recordStageCompletion(
        stageNumber: Int,
        starsEarned: Int,
        scoreEarned: Int,
        elapsedSeconds: Int,
        pairCount: Int,
        maxComboInStage: Int,
        currentRecords: Map<Int, StageRecord>,
        currentProfile: PlayerProfile
    ): Result<StageRecordComparison?> {
        val boundedStage = stageNumber.coerceIn(1, 100)
        val boundedStars = starsEarned.coerceIn(1, 3)
        val boundedScore = scoreEarned.coerceIn(0, 1_000_000)
        val boundedTime = elapsedSeconds.coerceIn(1, 86_400)

        val existingRecord = currentRecords[boundedStage]
        val newBestStars = maxOf(existingRecord?.stars?.toInt() ?: 0, boundedStars).coerceIn(1, 3)
        val newBestScore = maxOf(existingRecord?.bestScore?.toInt() ?: 0, boundedScore).coerceIn(0, 1_000_000)
        val newBestTime = if (existingRecord == null) {
            boundedTime
        } else {
            minOf(existingRecord.bestTimeSeconds.toInt(), boundedTime).coerceIn(1, 86_400)
        }
        val newPlays = ((existingRecord?.playsCount?.toInt() ?: 0) + 1).coerceIn(1, 100_000)

        val updatedMap = currentRecords.toMutableMap()
        updatedMap[boundedStage] = StageRecord(
            id = "stage_%03d".format(boundedStage),
            userId = GUEST_USER_ID,
            stageNumber = boundedStage.toLong(),
            stars = newBestStars.toLong(),
            bestScore = newBestScore.toLong(),
            bestTimeSeconds = newBestTime.toLong(),
            playsCount = newPlays.toLong()
        )

        val nextUnlocked = maxOf(
            currentProfile.highestUnlockedStage.toInt(),
            (boundedStage + 1).coerceAtMost(100)
        ).coerceIn(1, 100)
        val totalStars = updatedMap.values.sumOf { it.stars.toInt() }.coerceIn(0, 300)
        val totalScore = updatedMap.values.sumOf { it.bestScore }.coerceIn(0L, 100_000_000L).toInt()
        val stagesCompleted = updatedMap.size.coerceIn(0, 100)
        val bestCombo = maxOf(currentProfile.bestCombo.toInt(), maxComboInStage).coerceIn(0, 200)

        prefs.edit()
            .putString("stage_rec_$boundedStage", "$newBestStars,$newBestScore,$newBestTime,$newPlays")
            .putInt(KEY_HIGHEST_STAGE, nextUnlocked)
            .putInt(KEY_TOTAL_STARS, totalStars)
            .putInt(KEY_TOTAL_SCORE, totalScore)
            .putInt(KEY_STAGES_COMPLETED, stagesCompleted)
            .putInt(KEY_BEST_COMBO, bestCombo)
            .apply()

        recordsFlow.value = updatedMap
        profileFlow.value = currentProfile.copy(
            highestUnlockedStage = nextUnlocked.toLong(),
            totalStars = totalStars.toLong(),
            totalScore = totalScore.toLong(),
            stagesCompleted = stagesCompleted.toLong(),
            bestCombo = bestCombo.toLong()
        )
        return Result.success(null)
    }

    companion object {
        const val GUEST_USER_ID = "guest_demo_player"
        private const val PREFS_NAME = "himjodi_guest_demo_prefs"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_HIGHEST_STAGE = "highest_stage"
        private const val KEY_TOTAL_STARS = "total_stars"
        private const val KEY_TOTAL_SCORE = "total_score"
        private const val KEY_STAGES_COMPLETED = "stages_completed"
        private const val KEY_BEST_COMBO = "best_combo"
        private const val KEY_VIEW_MODE = "view_mode"
        private const val KEY_LANGUAGE = "language"
    }
}
