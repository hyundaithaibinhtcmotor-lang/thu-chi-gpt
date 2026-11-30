package vn.thuchi.moc.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao interface TransactionDao {
 @Query("SELECT * FROM transactions ORDER BY dateMillis DESC") fun observeAll(): Flow<List<TransactionEntity>>
 @Insert suspend fun insert(item: TransactionEntity)
 @Delete suspend fun delete(item: TransactionEntity)
 @Query("DELETE FROM transactions") suspend fun clearAll()
}
