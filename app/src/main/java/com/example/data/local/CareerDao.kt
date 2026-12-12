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
    @Query("SELECT * FROM match_history WHERE careerId = :careerId ORDER BY timestampMs DESC LIMIT 40")
    fun observeMatchHistory(careerId: Long): Flow<List<MatchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatchHistory(match: MatchHistoryEntity)

    @Query("DELETE FROM match_history WHERE careerId = :careerId")
    suspend fun deleteMatchHistoryForCareer(careerId: Long)

    // Social Posts
    @Query("SELECT * FROM social_posts WHERE careerId = :careerId ORDER BY timestampMs DESC LIMIT 35")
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
}
