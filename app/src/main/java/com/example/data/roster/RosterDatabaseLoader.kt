package com.example.data.roster

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.model.CompetitiveTier
import com.example.data.model.PlayerRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class ProPlayerRecord(
    val nickname: String,
    val fullName: String,
    val country: String,
    val role: PlayerRole,
    val aim: Int,
    val reflex: Int,
    val gameSense: Int,
    val clutch: Int,
    val overall: Int
)

data class ProTeamRecord(
    val teamId: String,
    val name: String,
    val tag: String,
    val country: String,
    val region: String,
    val tier: CompetitiveTier,
    val basePower: Int,
    val baseSalary: Int,
    val primaryColorHex: String,
    val secondaryColorHex: String,
    val rosterUpdatedAt: String,
    val coachName: String,
    val coachCountry: String,
    val players: List<ProPlayerRecord>,
    val isFictional: Boolean = false,
    val worldRank: Int = 16,
    val financesLabel: String = "Стабильные",
    val openPositions: List<PlayerRole> = listOf(PlayerRole.RIFLER, PlayerRole.SUPPORT)
) {
    val averageRating: Int
        get() = if (players.isEmpty()) basePower else (players.sumOf { it.overall } / players.size)
}

data class RosterDatabaseSnapshot(
    val schemaVersion: Int,
    val databaseUpdatedAt: String,
    val sourceNote: String,
    val loadedFromCache: Boolean,
    val teams: List<ProTeamRecord>
)

object RosterDatabaseLoader {

    private const val ASSET_FILE = "cs2_rosters.json"
    private const val CACHE_FILE = "cs2_rosters_cached.json"

    @Volatile
    private var cachedSnapshot: RosterDatabaseSnapshot? = null

    fun loadSync(context: Context): RosterDatabaseSnapshot {
        cachedSnapshot?.let { return it }
        val localCache = File(context.filesDir, CACHE_FILE)
        val parsed = runCatching {
            if (localCache.exists()) {
                parseJson(localCache.readText(), fromCache = true)
            } else {
                null
            }
        }.getOrNull() ?: parseJson(
            context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() },
            fromCache = false
        )
        cachedSnapshot = parsed
        return parsed
    }

    /**
     * Attempts to refresh the roster database from an optional user-provided JSON endpoint when online.
     * Falls back seamlessly to the local bundled cs2_rosters.json when offline or if URL is blank.
     */
    suspend fun refreshFromRemoteOrLocal(
        context: Context,
        customEndpointUrl: String? = null
    ): Pair<RosterDatabaseSnapshot, String> = withContext(Dispatchers.IO) {
        val online = isNetworkAvailable(context)
        if (!customEndpointUrl.isNullOrBlank() && online) {
            val remoteResult = runCatching {
                val conn = (URL(customEndpointUrl.trim()).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 5000
                    readTimeout = 5000
                    requestMethod = "GET"
                }
                val code = conn.responseCode
                if (code in 200..299) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val snapshot = parseJson(body, fromCache = true)
                    if (snapshot.teams.isNotEmpty()) {
                        File(context.filesDir, CACHE_FILE).writeText(body)
                        cachedSnapshot = snapshot
                        snapshot
                    } else null
                } else null
            }.getOrNull()

            if (remoteResult != null) {
                return@withContext remoteResult to "База составов обновлена по сети (${remoteResult.teams.size} команд, актуальность ${remoteResult.databaseUpdatedAt})."
            }
        }

        // Fallback: reload clean bundled database
        val bundled = parseJson(
            context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() },
            fromCache = false
        )
        cachedSnapshot = bundled
        val statusMsg = if (!online) {
            "Нет подключения к сети — загружена локальная база (${bundled.teams.size} команд, дата ${bundled.databaseUpdatedAt})."
        } else {
            "Локальная база CS2 2026 актуальна (${bundled.teams.size} команд, дата ${bundled.databaseUpdatedAt})."
        }
        bundled to statusMsg
    }

    fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun parseJson(rawJson: String, fromCache: Boolean): RosterDatabaseSnapshot {
        val root = JSONObject(rawJson)
        val version = root.optInt("schemaVersion", 2)
        val updatedAt = root.optString("databaseUpdatedAt", "2026-12-12")
        val sourceNote = root.optString("sourceNote", "CS2 Pro Rosters")
        val teamsJson = root.getJSONArray("teams")
        val teams = mutableListOf<ProTeamRecord>()

        for (i in 0 until teamsJson.length()) {
            val tObj = teamsJson.getJSONObject(i)
            val playersJson = tObj.getJSONArray("players")
            val players = mutableListOf<ProPlayerRecord>()
            for (j in 0 until playersJson.length()) {
                val pObj = playersJson.getJSONObject(j)
                val roleStr = pObj.optString("role", "RIFLER").uppercase()
                val role = PlayerRole.entries.find { it.name == roleStr } ?: PlayerRole.RIFLER
                players.add(
                    ProPlayerRecord(
                        nickname = pObj.getString("nickname"),
                        fullName = pObj.optString("fullName", pObj.getString("nickname")),
                        country = pObj.optString("country", "Европа"),
                        role = role,
                        aim = pObj.optInt("aim", 75),
                        reflex = pObj.optInt("reflex", 75),
                        gameSense = pObj.optInt("gameSense", 75),
                        clutch = pObj.optInt("clutch", 75),
                        overall = pObj.optInt("overall", 75)
                    )
                )
            }
            val teamId = tObj.getString("teamId")
            val tier = CompetitiveTier.fromLevel(tObj.optInt("tierLevel", 1))
            val isFictional = tObj.optBoolean(
                "isFictional",
                teamId.startsWith("t2_") || teamId.startsWith("t3_")
            )
            val financesLabel = tObj.optString(
                "financesLabel",
                when (tier) {
                    CompetitiveTier.MAJOR -> "Элитный бюджет"
                    CompetitiveTier.TIER_1 -> "Богатый клуб"
                    CompetitiveTier.TIER_2 -> "Уверенные финансы"
                    CompetitiveTier.TIER_3 -> "Скромный бюджет"
                }
            )
            val lowestRoles = players.sortedBy { it.overall }.take(2).map { it.role }.distinct()
            teams.add(
                ProTeamRecord(
                    teamId = teamId,
                    name = tObj.getString("name"),
                    tag = tObj.getString("tag"),
                    country = tObj.optString("country", "Европа"),
                    region = tObj.optString("region", "Европа"),
                    tier = tier,
                    basePower = tObj.optInt("basePower", 65),
                    baseSalary = tObj.optInt("baseSalary", 1000),
                    primaryColorHex = tObj.optString("primaryColorHex", "#14B8A6"),
                    secondaryColorHex = tObj.optString("secondaryColorHex", "#0F172A"),
                    rosterUpdatedAt = tObj.optString("rosterUpdatedAt", updatedAt),
                    coachName = tObj.optString("coachName", "Coach"),
                    coachCountry = tObj.optString("coachCountry", "Европа"),
                    players = players,
                    isFictional = isFictional,
                    worldRank = i + 1,
                    financesLabel = financesLabel,
                    openPositions = lowestRoles.ifEmpty { listOf(PlayerRole.RIFLER) }
                )
            )
        }

        return RosterDatabaseSnapshot(
            schemaVersion = version,
            databaseUpdatedAt = updatedAt,
            sourceNote = sourceNote,
            loadedFromCache = fromCache,
            teams = teams
        )
    }
}
