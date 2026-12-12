package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CareerDao {

    @Query("SELECT * FROM careers ORDER BY lastUpdatedMs DESC")
    fun observeAllCareers(): Flow<List<CareerEntity>>

    @Query("SELECT * FROM careers WHERE id = :careerId")
    fun observeCareer(careerId: Long): Flow<CareerEntity?>

    @Query("SELECT * FROM careers WHERE id = :careerId")
    suspend fun getCareerById(careerId: Long): CareerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCareer(career: CareerEntity): Long

    @Update
    suspend fun updateCareer(career: CareerEntity)

    @Query("DELETE FROM careers WHERE id = :careerId")
    suspend fun deleteCareerById(careerId: Long)

    // Teammates
    @Query("SELECT * FROM teammates WHERE careerId = :careerId ORDER BY isCoach ASC, rating DESC")
    fun observeTeammates(careerId: Long): Flow<List<TeammateEntity>>

    @Query("SELECT * FROM teammates WHERE careerId = :careerId")
    suspend fun getTeammates(careerId: Long): List<TeammateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeammates(teammates: List<TeammateEntity>)

    @Update
    suspend fun updateTeammate(teammate: TeammateEntity)

    @Query("DELETE FROM teammates WHERE careerId = :careerId")
    suspend fun deleteTeammatesForCareer(careerId: Long)

    // Transfer Offers
    @Query("SELECT * FROM transfer_offers WHERE careerId = :careerId ORDER BY teamTierLevel DESC, weeklySalary DESC")
    fun observeOffers(careerId: Long): Flow<List<TransferOfferEntity>>

    @Query("SELECT * FROM transfer_offers WHERE careerId = :careerId")
    suspend fun getOffers(careerId: Long): List<TransferOfferEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffer(offer: TransferOfferEntity)

    @Update
    suspend fun updateOffer(offer: TransferOfferEntity)

    @Query("DELETE FROM transfer_offers WHERE id = :offerId")
    suspend fun deleteOffer(offerId: Long)

    @Query("DELETE FROM transfer_offers WHERE careerId = :careerId")
    suspend fun deleteOffersForCareer(careerId: Long)

    // Match History
    @Query("SELECT * FROM match_history WHERE careerId = :careerId ORDER BY timestampMs DESC LIMIT 50")
    fun observeMatchHistory(careerId: Long): Flow<List<MatchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatchHistory(match: MatchHistoryEntity)

    @Query("DELETE FROM match_history WHERE careerId = :careerId")
    suspend fun deleteMatchHistoryForCareer(careerId: Long)

    // Social Posts & News
    @Query("SELECT * FROM social_posts WHERE careerId = :careerId ORDER BY timestampMs DESC LIMIT 45")
    fun observeSocialPosts(careerId: Long): Flow<List<SocialPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSocialPost(post: SocialPostEntity)

    @Query("DELETE FROM social_posts WHERE careerId = :careerId")
    suspend fun deleteSocialPostsForCareer(careerId: Long)

    // League Teams Ranking
    @Query("SELECT * FROM league_teams WHERE careerId = :careerId ORDER BY points DESC, power DESC")
    fun observeLeagueTeams(careerId: Long): Flow<List<LeagueTeamEntity>>

    @Query("SELECT * FROM league_teams WHERE careerId = :careerId")
    suspend fun getLeagueTeams(careerId: Long): List<LeagueTeamEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeagueTeams(teams: List<LeagueTeamEntity>)

    @Update
    suspend fun updateLeagueTeams(teams: List<LeagueTeamEntity>)

    @Query("DELETE FROM league_teams WHERE careerId = :careerId")
    suspend fun deleteLeagueTeamsForCareer(careerId: Long)

    // Training Logs
    @Query("SELECT * FROM training_logs WHERE careerId = :careerId ORDER BY timestampMs DESC LIMIT 20")
    fun observeTrainingLogs(careerId: Long): Flow<List<TrainingLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrainingLog(log: TrainingLogEntity)

    @Query("DELETE FROM training_logs WHERE careerId = :careerId")
    suspend fun deleteTrainingLogsForCareer(careerId: Long)

    // Tournament Bracket
    @Query("SELECT * FROM tournament_brackets WHERE careerId = :careerId ORDER BY roundStage ASC, slotIndex ASC")
    fun observeTournamentBracket(careerId: Long): Flow<List<TournamentMatchEntity>>

    @Query("SELECT * FROM tournament_brackets WHERE careerId = :careerId")
    suspend fun getTournamentBracket(careerId: Long): List<TournamentMatchEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournamentMatches(matches: List<TournamentMatchEntity>)

    @Query("DELETE FROM tournament_brackets WHERE careerId = :careerId")
    suspend fun deleteTournamentBracketForCareer(careerId: Long)

    // Career Backups
    @Query("SELECT * FROM career_backups WHERE careerId = :careerId ORDER BY createdAtMs DESC LIMIT 10")
    fun observeBackups(careerId: Long): Flow<List<CareerBackupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBackup(backup: CareerBackupEntity)

    @Query("DELETE FROM career_backups WHERE id = :backupId")
    suspend fun deleteBackup(backupId: Long)

    @Query("DELETE FROM career_backups WHERE careerId = :careerId")
    suspend fun deleteBackupsForCareer(careerId: Long)
}
