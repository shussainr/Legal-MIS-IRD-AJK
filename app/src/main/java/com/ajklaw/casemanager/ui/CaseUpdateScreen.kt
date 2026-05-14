package com.ajklaw.casemanager.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.ajklaw.casemanager.BuildConfig
import com.ajklaw.casemanager.model.CaseStatus
import com.ajklaw.casemanager.model.CourtTier
import com.ajklaw.casemanager.ui.theme.*
import com.ajklaw.casemanager.ui.viewmodel.CaseEntryViewModel
import java.io.File
import java.io.FileOutputStream

import com.ajklaw.casemanager.model.UserRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseUpdateScreen(
    viewModel: CaseEntryViewModel,
    caseId: Long?,
    userRole: UserRole,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val caseNumber by viewModel.caseNumber.collectAsState()
    val caseYear by viewModel.caseYear.collectAsState()
    val title by viewModel.title.collectAsState()
    val forumTier by viewModel.forumTier.collectAsState()
    val judgeName by viewModel.judgeName.collectAsState()
    val caseType by viewModel.caseType.collectAsState()
    val status by viewModel.status.collectAsState()
    val attachments by viewModel.attachments.collectAsState()

    var showTierMenu by remember { mutableStateOf(false) }
    var showStatusMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Case Records") },
            text = { Text("This will permanently remove this case and all its attachments. This action is irreversible.") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteCase { onBack() } }) {
                    Text("DELETE", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("CANCEL")
                }
            }
        )
    }

    // Launcher for PDF
    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = "doc_${System.currentTimeMillis()}.pdf"
            val file = File(context.getExternalFilesDir(null), fileName)
            context.contentResolver.openInputStream(it)?.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            viewModel.addAttachment("PDF Document", file.absolutePath, "PDF")
        }
    }

    // Launcher for Gallery
    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = "img_${System.currentTimeMillis()}.jpg"
            val file = File(context.getExternalFilesDir(null), fileName)
            context.contentResolver.openInputStream(it)?.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            viewModel.addAttachment("Gallery Image", file.absolutePath, "IMAGE")
        }
    }

    // Camera Intent
    var cameraImageUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraImageUri?.let { uri ->
                val file = File(context.getExternalFilesDir(null), cameraImageUri?.lastPathSegment ?: "cam_img.jpg")
                viewModel.addAttachment("Camera Scan", file.absolutePath, "IMAGE")
            }
        }
    }

    LaunchedEffect(caseId) {
        if (caseId != null) {
            viewModel.loadCase(caseId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (caseId == null) "New Case Entry" else "Edit Case Details", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Slate700)
                    }
                },
                actions = {
                    if (caseId != null && userRole == UserRole.LAWYER) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Case", tint = Color.Red)
                        }
                    }
                    val canEdit = userRole == UserRole.LAWYER || status != CaseStatus.CONSIGNED
                    TextButton(
                        onClick = { if (canEdit) viewModel.saveCase { onBack() } },
                        enabled = canEdit,
                        colors = if (canEdit) ButtonDefaults.textButtonColors(contentColor = Blue600) else ButtonDefaults.textButtonColors(contentColor = Slate400)
                    ) {
                        Text("SAVE CHANGES", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Slate50
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            item {
                SectionTitle("Basic Case Info")
                SleekTextField(value = caseNumber, onValueChange = viewModel::updateCaseNumber, label = "Case Number (e.g. 124/2026)")
                Spacer(modifier = Modifier.height(8.dp))
                SleekTextField(value = caseYear, onValueChange = viewModel::updateCaseYear, label = "Filing Year")
                Spacer(modifier = Modifier.height(8.dp))
                SleekTextField(value = title, onValueChange = viewModel::updateTitle, label = "Case Title / Style")
                
                Spacer(modifier = Modifier.height(24.dp))
                SectionTitle("Legal Details")
                
                Text("COURT TIER", style = MaterialTheme.typography.labelSmall, color = Slate500, modifier = Modifier.padding(bottom = 6.dp))
                Box {
                    Surface(
                        onClick = { showTierMenu = true },
                        modifier = Modifier.fillMaxWidth().height(52.dp).border(1.dp, Slate200, RoundedCornerShape(10.dp)),
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(forumTier.displayName, style = MaterialTheme.typography.bodyMedium, color = Slate900, modifier = Modifier.weight(1f))
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Slate400)
                        }
                    }
                    DropdownMenu(expanded = showTierMenu, onDismissRequest = { showTierMenu = false }, modifier = Modifier.fillMaxWidth(0.9f)) {
                        CourtTier.values().forEach { tier ->
                            DropdownMenuItem(text = { Text(tier.displayName) }, onClick = { viewModel.updateForumTier(tier); showTierMenu = false })
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                SleekTextField(value = judgeName, onValueChange = viewModel::updateJudge, label = "Judge / Bench Name")
                Spacer(modifier = Modifier.height(8.dp))
                SleekTextField(value = caseType, onValueChange = viewModel::updateCaseType, label = "Case Type (Writ, Civil, etc.)")
                
                Spacer(modifier = Modifier.height(24.dp))
                SectionTitle("Case Status")
                Box {
                    Surface(
                        onClick = { showStatusMenu = true },
                        modifier = Modifier.fillMaxWidth().height(52.dp).border(1.dp, Slate200, RoundedCornerShape(10.dp)),
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(status.displayName, style = MaterialTheme.typography.bodyMedium, color = Slate900, modifier = Modifier.weight(1f))
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Slate400)
                        }
                    }
                    DropdownMenu(expanded = showStatusMenu, onDismissRequest = { showStatusMenu = false }) {
                        CaseStatus.values().forEach { s ->
                            DropdownMenuItem(text = { Text(s.displayName) }, onClick = { viewModel.updateStatus(s); showStatusMenu = false })
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                SectionTitle("Scheduling")
                
                Text("NEXT HEARING DATE", style = MaterialTheme.typography.labelSmall, color = Slate500, modifier = Modifier.padding(bottom = 6.dp))
                val nextHearing by viewModel.nextHearingDate.collectAsState()
                val reminderSet by viewModel.reminderSet.collectAsState()
                val reminderMinutes by viewModel.reminderMinutes.collectAsState()
                
                Surface(
                    onClick = { /* In a real app, show DatePickerDialog here. For now simulate setting current time + 1 day */
                        viewModel.updateNextHearing(System.currentTimeMillis() + 86400000L)
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp).border(1.dp, Slate200, RoundedCornerShape(10.dp)),
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White
                ) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (nextHearing == null) "Set Hearing Date" else formatDate(nextHearing),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (nextHearing == null) Slate400 else Slate900,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Slate400, modifier = Modifier.size(20.dp))
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("ENABLE DEADLINE REMINDERS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Slate700)
                        Text("Get notified before the hearing", style = MaterialTheme.typography.labelSmall, color = Slate400)
                    }
                    Switch(
                        checked = reminderSet,
                        onCheckedChange = viewModel::updateReminderSet,
                        colors = SwitchDefaults.colors(checkedThumbColor = Blue600, checkedTrackColor = Blue100)
                    )
                }
                
                if (reminderSet) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("REMIND ME BEFORE (MINUTES)", style = MaterialTheme.typography.labelSmall, color = Slate500)
                    Slider(
                        value = reminderMinutes.toFloat(),
                        onValueChange = { viewModel.updateReminderMinutes(it.toInt()) },
                        valueRange = 15f..1440f, // 15 mins to 24 hours
                        steps = 95,
                        colors = SliderDefaults.colors(thumbColor = Blue600, activeTrackColor = Blue600)
                    )
                    Text("${reminderMinutes} minutes before hearing", style = MaterialTheme.typography.labelSmall, color = Blue600, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(32.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("DOCUMENT VAULT", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Slate500, letterSpacing = 1.sp)
                    Text("${attachments.size} ATTACHED", style = MaterialTheme.typography.labelSmall, color = Slate400)
                }
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    VaultActionButton(
                        icon = Icons.Default.PictureAsPdf,
                        label = "UPLOAD PDF",
                        onClick = { pdfPickerLauncher.launch("application/pdf") },
                        modifier = Modifier.weight(1f)
                    )
                    VaultActionButton(
                        icon = Icons.Default.CameraAlt,
                        label = "SCAN DOC",
                        onClick = {
                            val fileName = "cam_${System.currentTimeMillis()}.jpg"
                            val file = File(context.getExternalFilesDir(null), fileName)
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                            cameraImageUri = uri
                            cameraLauncher.launch(uri)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            items(attachments) { attachment ->
                AttachmentItem(attachment)
            }
            
            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = Blue600,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
fun SleekTextField(value: String, onValueChange: (String) -> Unit, label: String) {
    Column {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = Slate500, modifier = Modifier.padding(bottom = 6.dp))
        Surface(
            modifier = Modifier.fillMaxWidth().height(52.dp).border(1.dp, Slate200, RoundedCornerShape(10.dp)),
            shape = RoundedCornerShape(10.dp),
            color = Color.White
        ) {
            TextField(
                value = value,
                onValueChange = onValueChange,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                textStyle = MaterialTheme.typography.bodyMedium,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun VaultActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit, modifier: Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(80.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = borderStroke()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = Slate400)
            Spacer(Modifier.height(8.dp))
            Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Slate500)
        }
    }
}

fun borderStroke() = androidx.compose.foundation.BorderStroke(1.dp, Slate200)

@Composable
fun AttachmentItem(attachment: com.ajklaw.casemanager.data.Attachment) {
    val (bgColor, iconColor, label) = when (attachment.fileType) {
        "PDF" -> Triple(Color(0xFFFFEBEE), Color(0xFFD32F2F), "PDF")
        else -> Triple(Color(0xFFE3F2FD), Color(0xFF1976D2), "IMG")
    }
    
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = borderStroke()
    ) {
        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(8.dp),
                color = bgColor
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(label, color = iconColor, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(attachment.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Slate900)
                Text(attachment.filePath.substringAfterLast("/"), style = MaterialTheme.typography.labelSmall, color = Slate400, maxLines = 1)
            }
        }
    }
}

private fun Modifier.size(size: androidx.compose.ui.unit.Dp) = this.width(size).height(size)
