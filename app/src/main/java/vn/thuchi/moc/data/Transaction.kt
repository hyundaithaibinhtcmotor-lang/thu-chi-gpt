package vn.thuchi.moc.data
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "transactions")
data class TransactionEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val amount: Long, val category: String, val note: String, val dateMillis: Long, val isIncome: Boolean, val wallet: String = "Tiền mặt")
