package vn.thuchi.moc
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.room.Room
import kotlinx.coroutines.launch
import vn.thuchi.moc.data.*
import java.text.NumberFormat
import java.util.Locale

class MainActivity: ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState)
  val db=Room.databaseBuilder(applicationContext,AppDatabase::class.java,"thuchi_moc.db").build()
  setContent { ThuChiApp(db.transactionDao()) }
 }
}
private val moneyFmt=NumberFormat.getNumberInstance(Locale("vi","VN"))
private fun money(v:Long)=moneyFmt.format(v)+" ₫"
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun ThuChiApp(dao:TransactionDao) {
 val tx by dao.observeAll().collectAsState(initial=emptyList()); val scope= rememberCoroutineScope()
 var tab by remember { mutableStateOf(0) }; var showAdd by remember { mutableStateOf(false) }
 val income=tx.filter{it.isIncome}.sumOf{it.amount}; val expense=tx.filter{!it.isIncome}.sumOf{it.amount}
 MaterialTheme(colorScheme=lightColorScheme(primary=androidx.compose.ui.graphics.Color(0xFF16865B),secondary=androidx.compose.ui.graphics.Color(0xFF74B69A))) {
  Scaffold(topBar={TopAppBar(title={Text("Thu Chi Mộc",fontWeight=FontWeight.Bold)},actions={IconButton(onClick={showAdd=true}){Icon(Icons.Default.Add,"Thêm")}})},
   floatingActionButton={FloatingActionButton(onClick={showAdd=true}){Icon(Icons.Default.Add,"Thêm giao dịch")}},
   bottomBar={NavigationBar { NavigationBarItem(selected=tab==0,onClick={tab=0},icon={Icon(Icons.Default.Home,"Tổng quan")},label={Text("Tổng quan")}); NavigationBarItem(selected=tab==1,onClick={tab=1},icon={Icon(Icons.Default.List,"Lịch sử")},label={Text("Lịch sử")}); NavigationBarItem(selected=tab==2,onClick={tab=2},icon={Icon(Icons.Default.BarChart,"Thống kê")},label={Text("Thống kê")}) }}) { padding ->
    when(tab){0->HomeScreen(padding,income,expense,tx.take(5),{showAdd=true});1->HistoryScreen(padding,tx);else->StatsScreen(padding,income,expense,tx)}
   }
   if(showAdd) AddTransactionDialog(onDismiss={showAdd=false},onSave={item->scope.launch{dao.insert(item)};showAdd=false})
 }
}
@Composable private fun HomeScreen(p:PaddingValues,income:Long,expense:Long,latest:List<TransactionEntity>,add:()->Unit){
 Column(Modifier.fillMaxSize().padding(p).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
  Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primary)) { Column(Modifier.padding(20.dp)) { Text("Số dư thu chi",color=MaterialTheme.colorScheme.onPrimary); Text(money(income-expense),style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onPrimary); Spacer(Modifier.height(14.dp)); Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Column{Text("Tổng thu",color=MaterialTheme.colorScheme.onPrimary);Text(money(income),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onPrimary)};Column{Text("Tổng chi",color=MaterialTheme.colorScheme.onPrimary);Text(money(expense),fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.onPrimary)} } } }
  Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Button(onClick=add,modifier=Modifier.weight(1f)){Icon(Icons.Default.ArrowDownward,"Thu");Text("  Ghi thu")};OutlinedButton(onClick=add,modifier=Modifier.weight(1f)){Icon(Icons.Default.ArrowUpward,"Chi");Text("  Ghi chi")}}
 Text("Giao dịch gần đây",style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
 if(latest.isEmpty()) Box(Modifier.fillMaxWidth().weight(1f),contentAlignment=Alignment.Center){Text("Chưa có giao dịch. Bấm + để bắt đầu ghi chép.",color=MaterialTheme.colorScheme.onSurfaceVariant)}
 else LazyColumn { items(latest){TransactionRow(it)} }
 }
}
@Composable private fun HistoryScreen(p:PaddingValues,items:List<TransactionEntity>){ Column(Modifier.fillMaxSize().padding(p).padding(16.dp)){Text("Lịch sử giao dịch",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold);if(items.isEmpty())Text("Chưa có giao dịch.") else LazyColumn{items(items){TransactionRow(it)}}} }
@Composable private fun StatsScreen(p:PaddingValues,income:Long,expense:Long,items:List<TransactionEntity>){Column(Modifier.fillMaxSize().padding(p).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){Text("Thống kê",style=MaterialTheme.typography.titleSmall,fontWeight=FontWeight.Bold);SummaryCard("Tổng thu",money(income));SummaryCard("Tổng chi",money(expense));SummaryCard("Chênh lệch",money(income-expense));Text("Theo danh mục chi",fontWeight=FontWeight.Bold);items.filter{!it.isIncome}.groupBy{it.category}.toList().sortedByDescending{it.second.sumOf{t->t.amount}}.forEach{(cat,group)->Text("$cat — ${money(group.sumOf{it.amount})}")} } }
@Composable private fun SummaryCard(label:String,value:String){Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp)){Text(label,color=MaterialTheme.colorScheme.onSurfaceVariant);Text(value,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)}}}
@Composable private fun TransactionRow(t:TransactionEntity){
 ListItem(
  headlineContent={Text(t.category,fontWeight=FontWeight.Medium)},
  supportingContent={Text((if(t.note.isBlank()) t.wallet else t.note)+" • "+java.text.DateFormat.getDateInstance().format(t.dateMillis))},
  leadingContent={Icon(if(t.isIncome) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,if(t.isIncome)"Thu" else "Chi",tint=if(t.isIncome)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)},
  trailingContent={
   Text(
    (if (t.isIncome) "+" else "−") + money(t.amount),
    fontWeight=FontWeight.Bold,
    color=if(t.isIncome) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
   )
  }
 )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun AddTransactionDialog(onDismiss:()->Unit,onSave:(TransactionEntity)->Unit){var income by remember{mutableStateOf(false)};var amount by remember{mutableStateOf("")};var category by remember{mutableStateOf(if(income)"Lương" else "Ăn uống")};var note by remember{mutableStateOf("")};var wallet by remember{mutableStateOf("Tiền mặt")}
 AlertDialog(onDismissRequest=onDismiss,title={Text("Thêm giao dịch")},text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){Row{FilterChip(selected=!income,onClick={income=false;category="Ăn uống"},label={Text("Chi tiêu")});Spacer(Modifier.width(8.dp));FilterChip(selected=income,onClick={income=true;category="Lương"},label={Text("Thu nhập")})};OutlinedTextField(value=amount,onValueChange={amount=it.filter{ch->ch.isDigit()}},label={Text("Số tiền (VND)")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true);OutlinedTextField(value=category,onValueChange={category=it},label={Text("Danh mục")},singleLine=true);OutlinedTextField(value=wallet,onValueChange={wallet=it},label={Text("Ví")},singleLine=true);OutlinedTextField(value=note,onValueChange={note=it},label={Text("Ghi chú")},singleLine=true)}},confirmButton={Button(onClick={val value=amount.toLongOrNull();if(value!=null&&value>0&&category.isNotBlank())onSave(TransactionEntity(amount=value,category=category.trim(),note=note,dateMillis=System.currentTimeMillis(),isIncome=income,wallet=wallet.ifBlank{"Tiền mặt"}))},enabled=amount.toLongOrNull()?.let{it>0}==true&&category.isNotBlank()){Text("Lưu")}},dismissButton={TextButton(onClick=onDismiss){Text("Hủy")}})
}
