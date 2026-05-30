package com.example.ui

import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppSettings
import com.example.data.Client
import com.example.data.MessageGenerator
import com.example.data.PaymentHistory
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentApp(viewModel: PaymentViewModel) {
    val context = LocalContext.current
    val clients by viewModel.clients.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(0) }
    
    // Add/Edit Client Form state
    var showClientForm by remember { mutableStateOf(false) }
    var editingClient by remember { mutableStateOf<Client?>(null) }

    // Alert dialog state for preparing the message
    var activeMessageClient by remember { mutableStateOf<Client?>(null) }
    var activeMessageType by remember { mutableStateOf<MessageGenerator.ReminderType?>(null) }
    var showMessageDialog by remember { mutableStateOf(false) }

    // Record Payment Dialog state
    var activePaymentClient by remember { mutableStateOf<Client?>(null) }
    var showPaymentDialog by remember { mutableStateOf(false) }

    // Client detailed file modal
    var detailedClient by remember { mutableStateOf<Client?>(null) }

    // Backup CSV interactive inspection list helper
    var showBackupDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column(modifier = Modifier.padding(start = 4.dp)) {
                        Text(
                            text = "Tamil Payment",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "GESTION DES RAPPELS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B), // Slate500
                            letterSpacing = 1.5.sp
                        )
                    }
                },
                actions = {
                    Row(
                        modifier = Modifier.padding(end = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF1F5F9)) // Slate100
                                .clickable { /* Notification tap */ },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🔔", fontSize = 16.sp)
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF1F5F9)) // Slate100
                                .clickable { /* User tap */ },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("👤", fontSize = 16.sp)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color(0xFF0F172A) // Slate900
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("primary_navigation_bar"),
                containerColor = Color.White,
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Text("🏠", fontSize = 20.sp) },
                    label = { Text("Accueil", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF2563EB),
                        selectedTextColor = Color(0xFF2563EB),
                        indicatorColor = Color(0xFFDBEAFE),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Text("👥", fontSize = 20.sp) },
                    label = { Text("Clients", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF2563EB),
                        selectedTextColor = Color(0xFF2563EB),
                        indicatorColor = Color(0xFFDBEAFE),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Text("📜", fontSize = 20.sp) },
                    label = { Text("Historique", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF2563EB),
                        selectedTextColor = Color(0xFF2563EB),
                        indicatorColor = Color(0xFFDBEAFE),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Text("⚙️", fontSize = 20.sp) },
                    label = { Text("Paramètres", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF2563EB),
                        selectedTextColor = Color(0xFF2563EB),
                        indicatorColor = Color(0xFFDBEAFE),
                        unselectedIconColor = Color(0xFF94A3B8),
                        unselectedTextColor = Color(0xFF94A3B8)
                    )
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == 1) {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingClient = null
                        showClientForm = true
                    },
                    modifier = Modifier.testTag("add_client_fab"),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { Icon(Icons.Default.Add, contentDescription = "Ajouter Client") },
                    text = { Text("Ajouter Client") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (selectedTab) {
                0 -> DashboardScreen(
                    clients = clients,
                    viewModel = viewModel,
                    onOpenMessageGenerator = { client, type ->
                        activeMessageClient = client
                        activeMessageType = type
                        viewModel.triggerDynamicMessageGeneration(client, type)
                        showMessageDialog = true
                    },
                    onOpenPaymentRecord = { client ->
                        activePaymentClient = client
                        showPaymentDialog = true
                    },
                    onOpenClientDetails = { client ->
                        detailedClient = client
                    }
                )
                1 -> ClientsScreen(
                    clients = clients,
                    viewModel = viewModel,
                    onEditClient = { client ->
                        editingClient = client
                        showClientForm = true
                    },
                    onDeleteClient = { client ->
                        viewModel.deleteClient(client)
                        Toast.makeText(context, "Client supprimé", Toast.LENGTH_SHORT).show()
                    },
                    onOpenClientDetails = { client ->
                        detailedClient = client
                    }
                )
                2 -> HistoryScreen(
                    history = history
                )
                3 -> SettingsScreen(
                    settings = settings,
                    viewModel = viewModel,
                    onOpenBackupDialog = {
                        showBackupDialog = true
                    }
                )
            }
        }
    }

    // Modal: Clients Creation Form Sheet
    if (showClientForm) {
        ClientFormDialog(
            client = editingClient,
            onDismiss = { showClientForm = false },
            onSave = { name, phone, email, language, amount, dueDay, note, method, isPaid ->
                viewModel.saveClient(
                    id = editingClient?.id ?: 0,
                    name = name,
                    phone = phone,
                    email = email,
                    language = language,
                    monthlyAmount = amount,
                    dueDay = dueDay,
                    note = note,
                    isPaid = isPaid,
                    paymentMethod = method
                )
                showClientForm = false
                val label = if (editingClient == null) "Client ajouté" else "Client mis à jour"
                Toast.makeText(context, label, Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Modal: AI Message Composer Dialog
    if (showMessageDialog && activeMessageClient != null && activeMessageType != null) {
        MessageComposerDialog(
            client = activeMessageClient!!,
            reminderType = activeMessageType!!,
            viewModel = viewModel,
            onDismiss = {
                showMessageDialog = false
                activeMessageClient = null
                activeMessageType = null
            }
        )
    }

    // Modal: Trigger Receipt Payment Form Dialog
    if (showPaymentDialog && activePaymentClient != null) {
        RecordPaymentDialog(
            client = activePaymentClient!!,
            onDismiss = {
                showPaymentDialog = false
                activePaymentClient = null
            },
            onConfirm = { amount, method ->
                viewModel.markClientAsPaid(activePaymentClient!!, amount, method)
                showPaymentDialog = false
                activePaymentClient = null
                Toast.makeText(context, "Paiement enregistré avec succès !", Toast.LENGTH_LONG).show()
            }
        )
    }

    // Modal: Detailed client timeline and personal note file card
    if (detailedClient != null) {
        ClientDetailsDialog(
            client = detailedClient!!,
            history = history.filter { it.clientId == detailedClient!!.id },
            onDismiss = { detailedClient = null },
            onEdit = {
                editingClient = detailedClient
                detailedClient = null
                showClientForm = true
            },
            onToggleStatus = {
                if (detailedClient!!.isPaid) {
                    viewModel.markClientAsUnpaid(detailedClient!!)
                    Toast.makeText(context, "Marqué comme non payé", Toast.LENGTH_SHORT).show()
                } else {
                    activePaymentClient = detailedClient
                    detailedClient = null
                    showPaymentDialog = true
                }
            }
        )
    }

    // Modal: Inspection backup modal
    if (showBackupDialog) {
        BackupInspectorDialog(
            clients = clients,
            history = history,
            viewModel = viewModel,
            onDismiss = { showBackupDialog = false }
        )
    }
}

// ----------------------------------------------------
// SCREEN 1: TABLEAU DE BORD (DASHBOARD)
// ----------------------------------------------------
@Composable
fun DashboardScreen(
    clients: List<Client>,
    viewModel: PaymentViewModel,
    onOpenMessageGenerator: (Client, MessageGenerator.ReminderType) -> Unit,
    onOpenPaymentRecord: (Client) -> Unit,
    onOpenClientDetails: (Client) -> Unit
) {
    val calendar = Calendar.getInstance()
    val todayDay = calendar.get(Calendar.DAY_OF_MONTH)
    
    // Statistics computations
    val totalCount = clients.size
    val paidClients = clients.filter { it.isPaid }
    val unpaidClients = clients.filter { !it.isPaid }

    val totalExpected = clients.sumOf { it.monthlyAmount }
    val totalReceived = paidClients.sumOf { it.monthlyAmount }

    // Identify delinquent / overdue clients
    val overdueClients = unpaidClients.filter { todayDay > it.dueDay }

    // Identify clients due today, or due in 5 days
    val alertClients = unpaidClients.filter {
        val daysBefore = it.dueDay - todayDay
        daysBefore == 5 || todayDay == it.dueDay || todayDay > it.dueDay
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_scroll_column")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Aperçu Financier",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = Color(0xFF64748B), // Slate500
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Statistiques Mensuelles",
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    color = Color(0xFF0F172A), // Slate900
                    letterSpacing = (-0.5).sp
                )
            }
        }

        // Summary KPI Display
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Total Reçu Card (White)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0F172A)
                    ),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "À recevoir",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B) // Slate500
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = String.format(Locale.FRENCH, "%.0f €", totalExpected),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${clients.size} Clients inscrits",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEA580C) // Orange text
                        )
                    }
                }

                // Total Restant / Retard Card (Red/Orange soft background)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(
                            width = 1.dp,
                            color = if (overdueClients.isNotEmpty()) Color(0xFFFCA5A5) else Color(0xFFFED7AA),
                            shape = RoundedCornerShape(24.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (overdueClients.isNotEmpty()) Color(0xFFFEF2F2) else Color(0xFFFFF7ED),
                        contentColor = if (overdueClients.isNotEmpty()) Color(0xFF991B1B) else Color(0xFF9A3412)
                    ),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "En retard",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (overdueClients.isNotEmpty()) Color(0xFFB91C1C) else Color(0xFFC2410C)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val remainingAmount = overdueClients.sumOf { it.monthlyAmount }
                        Text(
                            text = String.format(Locale.FRENCH, "%.0f €", remainingAmount),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = if (overdueClients.isNotEmpty()) Color(0xFF991B1B) else Color(0xFF9A3412)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (overdueClients.isNotEmpty()) "${overdueClients.size} Rappels urgents" else "0 retards critiques",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (overdueClients.isNotEmpty()) Color(0xFFB91C1C) else Color(0xFFC2410C)
                        )
                    }
                }
            }
        }

        // Quick Alarm State warning card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF7ED)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⏰", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1.0f)) {
                        Text(
                            text = "Rappels quotidiens automatisés",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF0F172A)
                        )
                        val active = alertClients.size
                        Text(
                            text = if (active > 0) "$active alertes programmées aujourd'hui" else "Tous les clients sont en règle aujourd'hui !",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        }

        // Alerts Header
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Column {
                Text(
                    text = "ACTIONS DU JOUR",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8), // Slate400
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Rappels Recommandés (${alertClients.size})",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = Color(0xFF0F172A)
                )
            }
        }

        // Empty state placeholder
        if (alertClients.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🎉", fontSize = 42.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Zéro rappel en attente",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tous vos clients sont à jour ou hors période d'alerte !",
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        }

        // Delinquent alerts list items
        items(alertClients) { client ->
            val daysBefore = client.dueDay - todayDay
            val overdue = todayDay > client.dueDay
            val dueToday = todayDay == client.dueDay

            val colorAndLabel = when {
                overdue -> Triple(Color(0xFFFEF2F2), Color(0xFFDC2626), "${todayDay - client.dueDay} jour(s) de retard ⚠️")
                dueToday -> Triple(Color(0xFFFFF7ED), Color(0xFFEA580C), "Dû aujourd'hui 🛑")
                else -> Triple(Color(0xFFEFF6FF), Color(0xFF2563EB), "Échéance dans $daysBefore jour(s) ℹ️")
            }

            val dotColor = when {
                overdue -> Color(0xFFDC2626) // RedBadge
                dueToday -> Color(0xFFEA580C) // OrangeBadge
                else -> Color(0xFF2563EB) // BrandBlue
            }

            // Real-time offline message generation for preview box
            val type = when {
                overdue -> MessageGenerator.ReminderType.OVERDUE
                dueToday -> MessageGenerator.ReminderType.TODAY
                else -> MessageGenerator.ReminderType.BEFORE_5_DAYS
            }
            val currentMonthIndex = calendar.get(Calendar.MONTH)
            val monthFr = when (currentMonthIndex) {
                0 -> "Janvier"
                1 -> "Février"
                2 -> "Mars"
                3 -> "Avril"
                4 -> "Mai"
                5 -> "Juin"
                6 -> "Juillet"
                7 -> "Août"
                8 -> "Septembre"
                9 -> "Octobre"
                10 -> "Novembre"
                else -> "Décembre"
            }
            val monthTa = when (currentMonthIndex) {
                0 -> "Jan"
                1 -> "Feb"
                2 -> "Mar"
                3 -> "Apr"
                4 -> "May"
                5 -> "Jun"
                6 -> "Jul"
                7 -> "Aug"
                8 -> "Sep"
                9 -> "Oct"
                10 -> "Nov"
                else -> "Dec"
            }
            val daysOverdue = if (overdue) todayDay - client.dueDay else 0
            val fallbackMsg = MessageGenerator.getFallbackMessage(
                clientName = client.name,
                amount = client.monthlyAmount,
                dueDay = client.dueDay,
                daysOverdue = daysOverdue,
                language = client.language,
                type = type,
                monthNameFr = monthFr,
                monthNameTa = monthTa
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenClientDetails(client) }
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Item top row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1.0f)) {
                            // Sub title badge circle + title date
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                                Text(
                                    text = colorAndLabel.third,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = dotColor,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = client.name,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = Color(0xFF0F172A)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Montant : ${String.format(Locale.FRENCH, "%.0f", client.monthlyAmount)}€ • Mensuel",
                                fontSize = 13.sp,
                                color = Color(0xFF64748B)
                            )
                        }

                        // Language badge tag
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFF1F5F9), shape = RoundedCornerShape(20.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            val languageMapLabel = when (client.language) {
                                "FR_TA" -> "FR + தமிழ்"
                                "TA" -> "தமிழ்"
                                else -> "FR"
                            }
                            Text(
                                text = languageMapLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF334155)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // AI Prepared Message Box Replicating layout
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF8FAFC), shape = RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "MESSAGE IA PRÉPARÉ :",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF94A3B8), // Slate400
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "\"$fallbackMsg\"",
                                fontSize = 12.sp,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                color = Color(0xFF334155), // Slate700
                                lineHeight = 16.sp,
                                maxLines = 3
                            )
                        }
                    }

                    if (client.note.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "💡 Note: ${client.note}",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Action buttons with highly polished color systems
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Prepare remind message (WhatsApp styled bg-[#25D366])
                        Button(
                            onClick = {
                                val type = when {
                                    overdue -> MessageGenerator.ReminderType.OVERDUE
                                    dueToday -> MessageGenerator.ReminderType.TODAY
                                    else -> MessageGenerator.ReminderType.BEFORE_5_DAYS
                                }
                                onOpenMessageGenerator(client, type)
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(40.dp)
                                .testTag("remind_btn_${client.id}"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("💬", fontSize = 12.sp)
                                Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        // Mark as Paid
                        Button(
                            onClick = { onOpenPaymentRecord(client) },
                            modifier = Modifier
                                .weight(1.0f)
                                .height(40.dp)
                                .testTag("mark_paid_btn_${client.id}"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Payé 💰", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        // Snooze alert
                        OutlinedButton(
                            onClick = { 
                                viewModel.snoozeClientAlert(client) 
                                Toast.makeText(viewModel.getApplication(), "Snoozé pour aujourd'hui", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .weight(0.9f)
                                .height(40.dp)
                                .testTag("snooze_btn_${client.id}"),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF64748B)),
                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Snoozer", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// SCREEN 2: GESTION DES CLIENTS (CLIENTS SCREEN)
// ----------------------------------------------------
@Composable
fun ClientsScreen(
    clients: List<Client>,
    viewModel: PaymentViewModel,
    onEditClient: (Client) -> Unit,
    onDeleteClient: (Client) -> Unit,
    onOpenClientDetails: (Client) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filterLanguage by viewModel.filterLanguage.collectAsStateWithLifecycle()
    val filterStatus by viewModel.filterStatus.collectAsStateWithLifecycle()

    val filteredClients = clients.filter { client ->
        val matchesSearch = client.name.contains(searchQuery, ignoreCase = true) ||
                client.phone.contains(searchQuery) ||
                client.note.contains(searchQuery, ignoreCase = true)
        
        val matchesLang = filterLanguage == null || client.language == filterLanguage
        val matchesStatus = filterStatus == null || client.isPaid == filterStatus

        matchesSearch && matchesLang && matchesStatus
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "GESTION CLIENTS",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = Color(0xFF94A3B8), // Slate400
                letterSpacing = 1.5.sp
            )
            Text(
                text = "Liste des Membres",
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
                color = Color(0xFF0F172A), // Slate900
                letterSpacing = (-0.5).sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Search Bar (Rounded-full search)
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("client_search_input"),
            placeholder = { Text("Rechercher par nom, tél, note...", color = Color(0xFF94A3B8)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color(0xFF64748B)) },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color(0xFF64748B))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color(0xFF2563EB),
                unfocusedBorderColor = Color(0xFFE2E8F0),
                cursorColor = Color(0xFF2563EB)
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Language Filter Selection
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Langue :", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    null to "Tous",
                    "FR" to "Français",
                    "TA" to "Tamoul",
                    "FR_TA" to "Mixte"
                ).forEach { (lang, label) ->
                    val selected = filterLanguage == lang
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setFilterLanguage(lang) },
                        label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFDBEAFE),
                            selectedLabelColor = Color(0xFF2563EB)
                        )
                    )
                }
            }
        }

        // Status Filter Selection
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Statut :", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    null to "Tous",
                    true to "Payés",
                    false to "Non payés"
                ).forEach { (status, label) ->
                    val selected = filterStatus == status
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setFilterStatus(status) },
                        label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFDBEAFE),
                            selectedLabelColor = Color(0xFF2563EB)
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Total Counts info
        Text(
            text = "Total : ${filteredClients.size} client(s) affiché(s)",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF94A3B8)
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Clients scroll list
        if (filteredClients.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.0f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Aucun client trouvé pour ces critères. 👥",
                    textAlign = TextAlign.Center,
                    color = Color(0xFF64748B)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .testTag("clients_lazy_column"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredClients) { client ->
                    ClientCardItem(
                        client = client,
                        onClick = { onOpenClientDetails(client) },
                        onEdit = { onEditClient(client) },
                        onDelete = { onDeleteClient(client) }
                    )
                }
            }
        }
    }
}

@Composable
fun ClientCardItem(
    client: Client,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showConfirmDelete by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("client_card_${client.id}")
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1.0f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = client.name,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = Color(0xFF0F172A)
                        )
                        
                        // Small language tag badge
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFF1F5F9), shape = RoundedCornerShape(20.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            val languageLabel = when (client.language) {
                                "FR_TA" -> "FR+TA"
                                "TA" -> "தமிழ்"
                                else -> "FR"
                            }
                            Text(
                                text = languageLabel,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "📱 ${client.phone} • 📅 Échéance : ${client.dueDay} du mois",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                }

                // Balance display chip
                Box(
                    modifier = Modifier
                        .background(
                            color = if (client.isPaid) Color(0xFFE8F5E9) else Color(0xFFFEF2F2),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = String.format(Locale.FRENCH, "%.0f €", client.monthlyAmount),
                        color = if (client.isPaid) Color(0xFF2E7D32) else Color(0xFFDC2626),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = Color(0xFFE2E8F0))
            Spacer(modifier = Modifier.height(10.dp))

            // Sub-bar layout actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Payment preferential chip badge
                val methodLabel = when (client.paymentMethod) {
                    "virement" -> "🏦 Virement"
                    "espèces" -> "💵 Espèces"
                    "carte" -> "💳 Carte"
                    else -> "💼 Autre"
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (client.isPaid) Color(0xFF25D366) else Color(0xFFEA580C))
                    )
                    Text(
                        text = if (client.isPaid) "PAYÉ" else "EN ATTENTE ($methodLabel)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = if (client.isPaid) Color(0xFF2E7D32) else Color(0xFFEA580C),
                        letterSpacing = 0.5.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF1F5F9))
                            .testTag("edit_client_btn_${client.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Modifier",
                            tint = Color(0xFF2563EB),
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    IconButton(
                        onClick = { showConfirmDelete = true },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFEF2F2))
                            .testTag("delete_client_btn_${client.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Supprimer",
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }

    // Safety delete logic confirmation prompt dialog
    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            title = { Text("Supprimer le client ⚠️") },
            text = { Text("Voulez-vous vraiment supprimer définitivement ${client.name} ? Cela effacera également son historique de paiement de l'application.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showConfirmDelete = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFC62828))
                ) {
                    Text("Oui, supprimer", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDelete = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

// ----------------------------------------------------
// SCREEN 3: HISTORIQUE DE DIRECTORY (HISTORY LIST)
// ----------------------------------------------------
@Composable
fun HistoryScreen(history: List<PaymentHistory>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "REGISTRE DES TRANSACTIONS",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = Color(0xFF94A3B8), // Slate400
                letterSpacing = 1.5.sp
            )
            Text(
                text = "Historique Mensuel",
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
                color = Color(0xFF0F172A), // Slate900
                letterSpacing = (-0.5).sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.0f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Aucun paiement n'a encore été enregistré dans l'historique de l'application. 📜",
                    textAlign = TextAlign.Center,
                    color = Color(0xFF64748B)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.0f)
                    .testTag("history_lazy_column"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(history) { logItem ->
                    val dateFormatted = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date(logItem.paymentDate))
                    
                    val delayInfo = if (logItem.delayDays > 0) {
                        "⚠️ Retard de ${logItem.delayDays}j"
                    } else {
                        "✅ À temps"
                    }

                    // Compute clean initials for the circular badge
                    val initials = logItem.clientName.trim().split(Regex("\\s+"))
                        .filter { it.isNotBlank() }
                        .take(2)
                        .mapNotNull { it.firstOrNull()?.uppercase() }
                        .joinToString("")
                        .ifEmpty { "?" }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Circular Avatar Badge
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE8F5E9)), // Light green bg
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initials,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF1B5E20), // Dark green text
                                        fontSize = 13.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                // Middle column content
                                Column(modifier = Modifier.weight(1.0f)) {
                                    Text(
                                        text = logItem.clientName,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        color = Color(0xFF0F172A)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Mois payé : ${logItem.paymentMonth}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }

                                // Amount display tag
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFE8F5E9), shape = RoundedCornerShape(16.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = String.format(Locale.FRENCH, "+ %.0f €", logItem.amountPaid),
                                        color = Color(0xFF2E7D32),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Divider(color = Color(0xFFE2E8F0))
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Méthode • ${logItem.paymentMethod.replaceFirstChar { it.uppercase() }}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF64748B)
                                    )
                                    Text(
                                        text = "Payé le $dateFormatted",
                                        fontSize = 10.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = if (logItem.delayDays > 0) Color(0xFFFEF2F2) else Color(0xFFE8F5E9),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = delayInfo,
                                        color = if (logItem.delayDays > 0) Color(0xFFDC2626) else Color(0xFF2E7D32),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// SCREEN 4: PARAMETRES & BACKUP CONFIGURATION (SETTINGS SCREEN)
// ----------------------------------------------------
@Composable
fun SettingsScreen(
    settings: AppSettings,
    viewModel: PaymentViewModel,
    onOpenBackupDialog: () -> Unit
) {
    val context = LocalContext.current
    val isPlaying by viewModel.isAlarmPlaying.collectAsStateWithLifecycle()

    var inputHour by remember(settings.alarmHour) { mutableStateOf(settings.alarmHour.toString()) }
    var inputMinute by remember(settings.alarmMinute) { mutableStateOf(settings.alarmMinute.toString()) }
    var keyOverrideInput by remember(settings.geminiApiKeyOverride) { mutableStateOf(settings.geminiApiKeyOverride) }
    var keyVisible by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_scroll_column")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "SYSTÈME & INTEGRATIONS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8), // Slate400
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Paramètres de l'application",
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    color = Color(0xFF0F172A), // Slate900
                    letterSpacing = (-0.5).sp
                )
            }
        }

        // Alarm configuration section card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Notification de Rappel Quotidien",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Heure système automatique pour l'affichage des alertes.",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = inputHour,
                            onValueChange = { if (it.length <= 2) inputHour = it },
                            label = { Text("Heure (0-23)", fontSize = 11.sp) },
                            modifier = Modifier.weight(1.0f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF2563EB),
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            )
                        )

                        Text(":", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color(0xFF64748B))

                        OutlinedTextField(
                            value = inputMinute,
                            onValueChange = { if (it.length <= 2) inputMinute = it },
                            label = { Text("Minute (0-59)", fontSize = 11.sp) },
                            modifier = Modifier.weight(1.0f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF2563EB),
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF8FAFC), shape = RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.0f)) {
                            Text("🔊 Alarme sonore active", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                            Text("Sonne en direct en cas de retard de paiement", fontSize = 11.sp, color = Color(0xFF64748B))
                        }

                        Switch(
                            checked = settings.isAlarmSoundEnabled,
                            onCheckedChange = { active ->
                                val h = inputHour.toIntOrNull() ?: 9
                                val m = inputMinute.toIntOrNull() ?: 0
                                viewModel.updateAlarmPreferences(h, m, active, keyOverrideInput)
                                Toast.makeText(context, if (active) "Alarme programmée" else "Alarme muette", Toast.LENGTH_SHORT).show()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF2563EB)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val h = inputHour.toIntOrNull()
                            val m = inputMinute.toIntOrNull()
                            if (h != null && h in 0..23 && m != null && m in 0..59) {
                                viewModel.updateAlarmPreferences(h, m, settings.isAlarmSoundEnabled, keyOverrideInput)
                                Toast.makeText(context, "Heure d'alarme mise à jour à $h:${String.format(Locale.FRENCH, "%02d", m)} !", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Heure invalide ! (0-23 pour heures, 0-59 pour minutes)", Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("save_alarm_time_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Enregistrer l'Horaire", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Interactive Audio preview simulator
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (isPlaying) Color(0xFFFCA5A5) else Color(0xFFA7F3D0),
                        shape = RoundedCornerShape(24.dp)
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isPlaying) Color(0xFFFEF2F2) else Color(0xFFECFDF5)
                ),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isPlaying) Color(0xFFFCA5A5) else Color(0xFFA7F3D0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (isPlaying) "🔊" else "🔉", fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1.0f)) {
                            Text(
                                text = "Testeur de Son d'Alarme",
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = if (isPlaying) Color(0xFF991B1B) else Color(0xFF065F46)
                            )
                            Text(
                                text = if (isPlaying) "Test actif... Le haut-parleur sonne !" else "Cliquez pour tester le son système",
                                fontSize = 11.sp,
                                color = if (isPlaying) Color(0xFFB91C1C) else Color(0xFF047857)
                            )
                        }
                        
                        Button(
                            onClick = { viewModel.toggleAlarmTest(context) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPlaying) Color(0xFFDC2626) else Color(0xFF059669)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("test_alarm_sound_btn")
                        ) {
                            Text(if (isPlaying) "Arrêter 🛑" else "Tester 🔔", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        // Gemini custom settings section card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Intégration d'IA Gemini",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "L'application fonctionne à 100% sans connexion Internet. Pour un traitement plus personnalisé, entrez une clé API ci-dessous.",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = keyOverrideInput,
                        onValueChange = { keyOverrideInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gemini_key_input"),
                        label = { Text("Clé API Gemini (Optionnelle)", fontSize = 11.sp) },
                        placeholder = { Text("Clé d'utilisateur...") },
                        visualTransformation = if (keyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { keyVisible = !keyVisible }) {
                                Text(if (keyVisible) "👁️" else "🔒", fontSize = 16.sp)
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF2563EB),
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            val h = inputHour.toIntOrNull() ?: settings.alarmHour
                            val m = inputMinute.toIntOrNull() ?: settings.alarmMinute
                            viewModel.updateAlarmPreferences(h, m, settings.isAlarmSoundEnabled, keyOverrideInput)
                            Toast.makeText(context, "Clé API mise à jour !", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF000000)), // Cosmic black button
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Enregistrer la Clé API", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // Backup database & CSV export action buttons
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Export de Données & Diagnostics",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Générer un rapport CSV complet de vos clients et transactions, partagé par e-mail ou WhatsApp.",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { viewModel.exportToCsv(context) },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(40.dp)
                                .testTag("export_csv_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("📤", fontSize = 12.sp)
                                Text("Exporter CSV", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        Button(
                            onClick = onOpenBackupDialog,
                            modifier = Modifier
                                .weight(1.0f)
                                .height(40.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64748B)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Inspecter Fiche", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// POPUP DIALOGS SUITE
// ----------------------------------------------------

// 1. Client Add / Edit Form Dialog
@Composable
fun ClientFormDialog(
    client: Client?,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, email: String, language: String, amount: Double, dueDay: Int, note: String, method: String, isPaid: Boolean) -> Unit
) {
    var name by remember { mutableStateOf(client?.name ?: "") }
    var phone by remember { mutableStateOf(client?.phone ?: "") }
    var email by remember { mutableStateOf(client?.email ?: "") }
    var language by remember { mutableStateOf(client?.language ?: "FR") }
    var amountStr by remember { mutableStateOf(client?.monthlyAmount?.toString() ?: "") }
    var dueDayStr by remember { mutableStateOf(client?.dueDay?.toString() ?: "5") }
    var note by remember { mutableStateOf(client?.note ?: "") }
    var method by remember { mutableStateOf(client?.paymentMethod ?: "virement") }
    var isPaid by remember { mutableStateOf(client?.isPaid ?: false) }

    // Dropdown visibility states
    var langDropdownExpanded by remember { mutableStateOf(false) }
    var methodDropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (client == null) "Ajouter un Client" else "Modifier le Client",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Box(modifier = Modifier.width(360.dp)) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.heightIn(max = 420.dp).testTag("client_form_column")
                ) {
                    item {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Nom du client *") },
                            modifier = Modifier.fillMaxWidth().testTag("form_name_input"),
                            singleLine = true
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Téléphone (WhatsApp/SMS) *") },
                            placeholder = { Text("+33612345678") },
                            modifier = Modifier.fillMaxWidth().testTag("form_phone_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email (optionnel)") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true
                        )
                    }

                    item {
                        // Language Chip-Selection UI instead of dropdown to make it bullet-proof in Compose
                        Text("Langue de rappel :", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "FR" to "Français",
                                "TA" to "Tamoul",
                                "FR_TA" to "Mixte"
                            ).forEach { (langVal, label) ->
                                val sel = language == langVal
                                FilterChip(
                                    selected = sel,
                                    onClick = { language = langVal },
                                    label = { Text(label, fontSize = 10.sp) }
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = amountStr,
                                onValueChange = { amountStr = it },
                                label = { Text("Montant mensuel *") },
                                modifier = Modifier.weight(1.0f).testTag("form_amount_input"),
                                placeholder = { Text("150.00") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = dueDayStr,
                                onValueChange = { if (it.length <= 2) dueDayStr = it },
                                label = { Text("Jour Limite * (1-31)") },
                                modifier = Modifier.weight(1.0f).testTag("form_dueday_input"),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                        }
                    }

                    item {
                        // Payment Method Selection Chips
                        Text("Méthode préférée :", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "virement" to "Virement",
                                "espèces" to "Espèces",
                                "carte" to "Carte",
                                "autre" to "Autre"
                            ).forEach { (mVal, label) ->
                                val sel = method == mVal
                                FilterChip(
                                    selected = sel,
                                    onClick = { method = mVal },
                                    label = { Text(label, fontSize = 10.sp) }
                                )
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text("Notes privées (Optionnel)") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )
                    }

                    if (client == null) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isPaid,
                                    onCheckedChange = { isPaid = it }
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Déjà payé pour le mois en cours ?", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val doubleAmount = amountStr.toDoubleOrNull()
                    val dueDayInt = dueDayStr.toIntOrNull()

                    if (name.isBlank() || phone.isBlank()) {
                        // Validation error
                    } else if (doubleAmount == null || doubleAmount <= 0.0) {
                        // Validation error
                    } else if (dueDayInt == null || dueDayInt !in 1..31) {
                        // Validation error
                    } else {
                        onSave(
                            name.trim(),
                            phone.trim(),
                            email.trim(),
                            language,
                            doubleAmount,
                            dueDayInt,
                            note.trim(),
                            method,
                            isPaid
                        )
                    }
                },
                modifier = Modifier.testTag("submit_client_form")
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

// 2. Custom Record Payment Dialog Form
@Composable
fun RecordPaymentDialog(
    client: Client,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, method: String) -> Unit
) {
    var amountText by remember { mutableStateOf(client.monthlyAmount.toString()) }
    var selectedMethod by remember { mutableStateOf(client.paymentMethod) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Enregistrer paiement - ${client.name}",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Montant mensuel habituel : ${client.monthlyAmount} €",
                    fontSize = 11.sp,
                    color = Color.DarkGray
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Montant reçu (€)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Méthode d'encaissement :", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "virement" to "Virement",
                        "espèces" to "Espèces",
                        "carte" to "Carte",
                        "autre" to "Autre"
                    ).forEach { (code, label) ->
                        val selected = selectedMethod == code
                        FilterChip(
                            selected = selected,
                            onClick = { selectedMethod = code },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: client.monthlyAmount
                    onConfirm(amount, selectedMethod)
                }
            ) {
                Text("Confirmer l'encaissement ✅", fontSize = 12.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

// 3. AI Dynamic Text generated view dialog
@Composable
fun MessageComposerDialog(
    client: Client,
    reminderType: MessageGenerator.ReminderType,
    viewModel: PaymentViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val generatedText by viewModel.generatedMessage.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGeneratingMessage.collectAsStateWithLifecycle()
    val aiTone by viewModel.aiTone.collectAsStateWithLifecycle()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Message Rappel intelligent 🤖", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                val strLabel = when (reminderType) {
                    MessageGenerator.ReminderType.BEFORE_5_DAYS -> "Alerte 5 jours avant"
                    MessageGenerator.ReminderType.TODAY -> "Alerte Échéance - Jour J"
                    MessageGenerator.ReminderType.OVERDUE -> "Alerte Retard - Overdue"
                }
                Text("Type : $strLabel • Langue r.: ${client.language}", fontSize = 11.sp, color = Color.Gray)
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("ai_reminder_prompt_sheet")
            ) {
                // Tone modifier selections chips
                Text("Ajuster le style du message :", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Poli", "Direct", "Poétique", "Urgent").forEach { tone ->
                        val isSel = aiTone == tone
                        FilterChip(
                            selected = isSel,
                            onClick = {
                                viewModel.setAiTone(tone)
                                viewModel.triggerDynamicMessageGeneration(client, reminderType)
                            },
                            label = { Text(tone, fontSize = 10.sp) }
                        )
                    }
                }

                Divider(color = Color.LightGray.copy(alpha = 0.5f))

                // Output container text area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF5F5F5))
                        .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    if (isGenerating) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Génération de l'IA...", fontSize = 11.sp, color = Color.DarkGray)
                        }
                    } else {
                        Text(
                            text = generatedText,
                            fontSize = 12.sp,
                            color = Color.Black,
                            modifier = Modifier.testTag("ai_generated_message_box")
                        )
                    }
                }

                Text(
                    text = "* Note : Aucun message n'est envoyé de l'application sans votre accord. Cliquez ci-dessous pour copier ou ouvrir l'application cible.",
                    fontSize = 10.sp,
                    color = Color.DarkGray,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Quick Copy To clipboard
                    Button(
                        onClick = {
                            if (generatedText.isNotBlank()) {
                                clipboardManager.setText(AnnotatedString(generatedText))
                                Toast.makeText(context, "Copié dans le presse-papiers !", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                        modifier = Modifier.weight(1.0f).testTag("copy_text_api_btn")
                    ) {
                        Text("Copier 📋", fontSize = 11.sp, color = Color.White)
                    }

                    // Share to WhatsApp
                    Button(
                        onClick = {
                            viewModel.triggerWhatsAppShare(context, client.phone, generatedText)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                        modifier = Modifier.weight(1.0f).testTag("share_whatsapp_btn")
                    ) {
                        Text("WhatsApp 📱", fontSize = 11.sp, color = Color.White)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Send SMS
                    Button(
                        onClick = {
                            viewModel.triggerSmsShare(context, client.phone, generatedText)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                        modifier = Modifier.weight(1.0f)
                    ) {
                        Text("SMS 💬", fontSize = 11.sp, color = Color.White)
                    }

                    // Send Email
                    Button(
                        onClick = {
                            viewModel.triggerEmailShare(context, client.email, client.name, generatedText)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                        modifier = Modifier.weight(1.0f)
                    ) {
                        Text("Email 📧", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Quitter")
            }
        }
    )
}

// 4. Client detailed comprehensive sheet dialgue
@Composable
fun ClientDetailsDialog(
    client: Client,
    history: List<PaymentHistory>,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onToggleStatus: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(client.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(2.dp))
                val methodLabel = when (client.paymentMethod) {
                    "virement" -> "🏦 Virement bancaire"
                    "espèces" -> "💵 Espèces"
                    "carte" -> "💳 Carte"
                    else -> "💼 Autre moyen"
                }
                Text("Mode préféré : $methodLabel", fontSize = 11.sp, color = Color.Gray)
            }
        },
        text = {
            Box(modifier = Modifier.width(360.dp)) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.heightIn(max = 380.dp)
                ) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))) {
                            Column(modifier = Modifier.padding(10.dp).fillMaxWidth()) {
                                Text("Informations de Contact", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("📞 Téléphone : ${client.phone}", fontSize = 11.sp)
                                if (client.email.isNotBlank()) {
                                    Text("📧 Email : ${client.email}", fontSize = 11.sp)
                                }
                                Text("🌐 Langue : ${if (client.language == "FR") "Français" else if (client.language == "TA") "Tamoul" else "Mixte (Français + Tamoul)"}", fontSize = 11.sp)
                            }
                        }
                    }

                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFBF8EB))) {
                            Column(modifier = Modifier.padding(10.dp).fillMaxWidth()) {
                                Text("Détails facturation", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Montant récurrent : ${client.monthlyAmount} € par mois", fontSize = 11.sp)
                                Text("Limte chaque mois : le ${client.dueDay} du mois", fontSize = 11.sp)
                                
                                val lastPaymentString = client.lastPaymentDate?.let {
                                    SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date(it))
                                } ?: "Jamais enregistré"
                                Text("Date dernier paiement : $lastPaymentString", fontSize = 11.sp)
                            }
                        }
                    }

                    if (client.note.isNotBlank()) {
                        item {
                            Column {
                                Text("Note personnelle privée :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(client.note, fontSize = 11.sp, color = Color.DarkGray)
                            }
                        }
                    }

                    // Individual logs list timeline
                    item {
                        Text("Registre des encaissements (${history.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    if (history.isEmpty()) {
                        item {
                            Text("Aucun paiement historique trouvé pour ce client.", fontSize = 11.sp, color = Color.Gray)
                        }
                    } else {
                        items(history) { log ->
                            val datePaid = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date(log.paymentDate))
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                color = Color(0xFFE8F5E9),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("${log.paymentMonth} : + ${log.amountPaid} €", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                                        Text("Reçu le $datePaid via ${log.paymentMethod}", fontSize = 9.sp, color = Color.DarkGray)
                                    }
                                    if (log.delayDays > 0) {
                                        Text("${log.delayDays} jours retard", fontSize = 9.sp, color = Color(0xFFC62828), fontWeight = FontWeight.SemiBold)
                                    } else {
                                        Text("À l'heure", fontSize = 9.sp, color = Color(0xFF2E7D32))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onEdit,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                    modifier = Modifier.weight(1.0f)
                ) {
                    Text("Taper modif", fontSize = 11.sp, color = Color.White)
                }

                Button(
                    onClick = onToggleStatus,
                    colors = ButtonDefaults.buttonColors(containerColor = if (client.isPaid) Color.DarkGray else Color(0xFF2E7D32)),
                    modifier = Modifier.weight(1.3f)
                ) {
                    Text(if (client.isPaid) "Reporter impayé 🔴" else "Saisir payé 🟢", fontSize = 11.sp, color = Color.White)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Retour")
            }
        }
    )
}

// 5. Excel-style CSV inspect backup raw dialogue previewer
@Composable
fun BackupInspectorDialog(
    clients: List<Client>,
    history: List<PaymentHistory>,
    viewModel: PaymentViewModel,
    onDismiss: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    // Build immediate CSV payload text for convenient local copy / review
    val csvHeader = "Type;Id;Nom;Telephone;Email;MontantMensuel;JourLimite;Note;StatutPaiement;DernierPaiement;MethodePreferee;MoisPaye;DatePaiement;JoursDeRetard\n"
    val csvText = remember(clients, history) {
        val csvBuilder = StringBuilder(csvHeader)
        for (c in clients) {
            val lastPayStr = c.lastPaymentDate?.let {
                SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date(it))
            } ?: "N/A"
            val cleanedNote = c.note.replace("\n", " ").replace(";", ",")
            val cleanedName = c.name.replace(";", ",")
            val cleanedEmail = c.email.replace(";", ",")
            csvBuilder.append("CLIENT;${c.id};\"$cleanedName\";\"${c.phone}\";\"$cleanedEmail\";${c.monthlyAmount};${c.dueDay};\"$cleanedNote\";${if (c.isPaid) "Payé" else "Non Payé"};$lastPayStr;\"${c.paymentMethod}\";;;;\n")
        }
        for (h in history) {
            val payDateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date(h.paymentDate))
            val cleanedName = h.clientName.replace(";", ",")
            csvBuilder.append("HISTORIQUE;${h.clientId};\"$cleanedName\";;;${h.amountPaid};;;;\"$payDateStr\";\"${h.paymentMethod}\";\"${h.paymentMonth}\";\"$payDateStr\";${h.delayDays}\n")
        }
        csvBuilder.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Données brutes de l'application (CSV)", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Aperçu du texte structuré prêt pour Excel / Numbers :", fontSize = 11.sp)
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFEEEEEE))
                        .border(1.dp, Color.Gray, RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    LazyColumn {
                        item {
                            Text(
                                text = csvText,
                                fontSize = 10.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(csvText))
                        Toast.makeText(context, "Copie intégrale effectuée ! Prêt à être collé dans Gmail / Excel.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                    modifier = Modifier.weight(1.0f)
                ) {
                    Text("Tout copier 📋", fontSize = 11.sp, color = Color.White)
                }

                Button(
                    onClick = {
                        viewModel.exportToCsv(context)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                    modifier = Modifier.weight(1.0f)
                ) {
                    Text("Partager 📤", fontSize = 11.sp, color = Color.White)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Quitter")
            }
        }
    )
}
