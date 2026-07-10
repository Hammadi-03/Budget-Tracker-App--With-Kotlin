with open("app/src/main/java/com/example/ui/screens/DashboardScreen.kt", "r") as f:
    content = f.read()

# Add imports for collectAsState
content = content.replace("import androidx.compose.runtime.Composable", "import androidx.compose.runtime.Composable\nimport androidx.compose.runtime.collectAsState\nimport androidx.compose.runtime.getValue\nimport com.example.data.model.TransactionType")

# update DashboardScreen function
content = content.replace("fun DashboardScreen(viewModel: com.example.ui.MainViewModel, ", "fun DashboardScreen(viewModel: com.example.ui.MainViewModel, ")

# Inject transactions state
content = content.replace("fun DashboardScreen(\n", "fun DashboardScreen(\n")

content = content.replace("    ) { padding ->", """    ) { padding ->
        val transactions by viewModel.transactions.collectAsState()
        
        val totalIncome = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
        val totalExpense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
        val balance = totalIncome - totalExpense""")

# Pass down to TopHeader and SummaryCards
content = content.replace("TopHeader()", "TopHeader(balance)")
content = content.replace("fun TopHeader() {", "fun TopHeader(balance: Double) {")
content = content.replace("Text(\"$ 4,023.67\",", 'Text("$ %.2f".format(balance),')

content = content.replace("SummaryCards()", "SummaryCards(totalIncome, totalExpense)")
content = content.replace("fun SummaryCards() {", "fun SummaryCards(income: Double, expense: Double) {")
content = content.replace('Text("$365.51", color = DarkGreenText', 'Text("$ %.2f".format(income), color = DarkGreenText')
content = content.replace('Text("$365.51", color = DarkGreenText', 'Text("$ %.2f".format(expense), color = DarkGreenText')

content = content.replace("TransactionsSection()", "TransactionsSection(transactions)")
content = content.replace("fun TransactionsSection() {", "fun TransactionsSection(transactions: List<com.example.data.model.TransactionEntity>) {")
content = content.replace("repeat(5) {", "transactions.take(5).forEach { transaction ->")
content = content.replace('Text("Maxwell James"', 'Text(transaction.description')
content = content.replace('Text("$150.00"', 'Text("${transaction.currency.symbol}${transaction.amount}"')

# Also fix the duplicate replacement for income/expense
# In python it replaced both Text("$365.51" with the first one... Wait, I need to do it precisely. Let's just rewrite the whole file via python.
