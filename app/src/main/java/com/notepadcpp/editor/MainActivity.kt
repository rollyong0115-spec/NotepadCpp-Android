package com.notepadcpp.editor

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val Green = Color(0xFF68D391)
private val Bg = Color(0xFF151922)
private val Panel = Color(0xFF202631)
private data class Doc(val name: String, val text: String = "", val uri: Uri? = null)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NotepadCpp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotepadCpp() {
    val context = LocalContext.current
    var docs by remember { mutableStateOf(listOf(Doc("new 1"))) }
    var active by remember { mutableIntStateOf(0) }
    var editor by remember { mutableStateOf(TextFieldValue("")) }
    var dark by remember { mutableStateOf(true) }
    var lineNumbers by remember { mutableStateOf(true) }
    var fontSize by remember { mutableFloatStateOf(15f) }
    var showSearch by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var replace by remember { mutableStateOf("") }
    var showSettings by remember { mutableStateOf(false) }
    var showCopyRange by remember { mutableStateOf(false) }
    var copyStartLine by remember { mutableStateOf("1") }
    var copyEndLine by remember { mutableStateOf("1500") }
    var exportText by remember { mutableStateOf("") }
    val current = docs.getOrElse(active) { docs.first() }

    fun updateText(value: TextFieldValue) {
        editor = value
        docs = docs.toMutableList().also { it[active] = current.copy(text = value.text) }
    }
    fun newDoc() {
        docs = docs + Doc("new ${docs.size + 1}")
        active = docs.lastIndex
        editor = TextFieldValue("")
    }
    val openLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION) }
                val body = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                val name = uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':') ?: "opened.txt"
                docs = docs + Doc(name, body, uri)
                active = docs.lastIndex
                editor = TextFieldValue(body)
            }.onFailure { Toast.makeText(context, "Could not open file", Toast.LENGTH_SHORT).show() }
        }
    }
    val saveAsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri, "wt")!!.bufferedWriter(Charsets.UTF_8).use { it.write(editor.text) }
                docs = docs.toMutableList().also { it[active] = current.copy(uri = uri) }
                Toast.makeText(context, "Saved", Toast.LENGTH_SHORT).show()
            }.onFailure { Toast.makeText(context, "Save failed", Toast.LENGTH_SHORT).show() }
        }
    }
    val exportTxtLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri, "wt")
                    ?.bufferedWriter(Charsets.UTF_8)
                    ?.use { it.write(exportText) }
                    ?: error("Could not open destination")
                Toast.makeText(context, "Exported as TXT", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, "TXT export failed", Toast.LENGTH_SHORT).show()
            }
        }
    }
    fun save() {
        val uri = current.uri
        if (uri == null) saveAsLauncher.launch(if (current.name.contains('.')) current.name else "${current.name}.txt")
        else runCatching {
            context.contentResolver.openOutputStream(uri, "wt")!!.bufferedWriter(Charsets.UTF_8).use { it.write(editor.text) }
            Toast.makeText(context, "Saved", Toast.LENGTH_SHORT).show()
        }.onFailure { Toast.makeText(context, "Save failed", Toast.LENGTH_SHORT).show() }
    }

    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary = Green, background = Bg, surface = Panel, onSurface = Color(0xFFE7EDF5)) else lightColorScheme(primary = Color(0xFF197A4A))) {
        Scaffold(containerColor = MaterialTheme.colorScheme.background, topBar = {
            TopAppBar(
                title = { Column { Text("Notepad C++", fontSize = 18.sp); Text("Mobile code editor", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(.6f)) } },
                actions = {
                    IconButton(onClick = { newDoc() }) { Icon(Icons.Default.Add, "New") }
                    IconButton(onClick = { openLauncher.launch(arrayOf("*/*")) }) { Icon(Icons.Default.FolderOpen, "Open") }
                    IconButton(onClick = { save() }) { Icon(Icons.Default.Save, "Save") }
                    IconButton(onClick = {
                        exportText = editor.text
                        val baseName = current.name.substringBeforeLast('.', current.name).ifBlank { "document" }
                        exportTxtLauncher.launch("$baseName.txt")
                    }) { Icon(Icons.Default.FileDownload, "Export as TXT") }
                    IconButton(onClick = { showSearch = true }) { Icon(Icons.Default.Search, "Find") }
                    IconButton(onClick = { copyStartLine = "1"; copyEndLine = editor.text.lines().size.toString(); showCopyRange = true }) { Icon(Icons.Default.ContentCopy, "Copy line range") }
                    IconButton(onClick = { showSettings = true }) { Icon(Icons.Default.Settings, "Settings") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Panel)
            )
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).background(Panel), verticalAlignment = Alignment.CenterVertically) {
                    docs.forEachIndexed { index, doc ->
                        TextButton(onClick = {
                            docs = docs.toMutableList().also { it[active] = current.copy(text = editor.text) }
                            active = index
                            editor = TextFieldValue(docs[index].text)
                        }) {
                            Text((if (index == active) "● " else "") + doc.name, color = if (index == active) Green else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().background(Color(0xFF252E3B)).padding(horizontal = 12.dp, vertical = 7.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(languageName(current.name), color = Green, fontSize = 12.sp)
                    Text("UTF-8  •  ${editor.text.lines().size} lines", color = Color.LightGray, fontSize = 11.sp)
                }
                Row(Modifier.fillMaxSize().background(if (dark) Color(0xFF171D26) else Color.White)) {
                    if (lineNumbers) {
                        Column(Modifier.width(42.dp).fillMaxHeight().background(if (dark) Color(0xFF1D2530) else Color(0xFFF2F4F7)).verticalScroll(rememberScrollState()).padding(top = 12.dp, end = 8.dp), horizontalAlignment = Alignment.End) {
                            repeat(editor.text.count { it == '\n' } + 1) { Text("${it + 1}", color = Color.Gray, fontFamily = FontFamily.Monospace, fontSize = fontSize.sp, lineHeight = (fontSize * 1.55f).sp) }
                        }
                    }
                    BasicTextField(
                        value = editor,
                        onValueChange = { updateText(it) },
                        modifier = Modifier.fillMaxSize().weight(1f).padding(12.dp),
                        textStyle = TextStyle(color = if (dark) Color(0xFFE7EDF5) else Color(0xFF17202A), fontFamily = FontFamily.Monospace, fontSize = fontSize.sp, lineHeight = (fontSize * 1.55f).sp),
                        cursorBrush = SolidColor(Green)
                    )
                }
            }
        }
    }
    if (showSearch) AlertDialog(
        onDismissRequest = { showSearch = false },
        title = { Text("Find and replace") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(query, { query = it }, label = { Text("Find") }, singleLine = true)
            OutlinedTextField(replace, { replace = it }, label = { Text("Replace with") }, singleLine = true)
        } },
        confirmButton = { TextButton(onClick = { if (query.isNotEmpty()) updateText(TextFieldValue(editor.text.replace(query, replace))); showSearch = false }) { Text("Replace all") } },
        dismissButton = { TextButton(onClick = { showSearch = false }) { Text("Close") } }
    )
    if (showCopyRange) AlertDialog(
        onDismissRequest = { showCopyRange = false },
        title = { Text("Copy lines") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Choose an inclusive line range. Current document: ${editor.text.lines().size} lines.")
                OutlinedTextField(
                    value = copyStartLine,
                    onValueChange = { copyStartLine = it.filter(Char::isDigit) },
                    label = { Text("From line") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = copyEndLine,
                    onValueChange = { copyEndLine = it.filter(Char::isDigit) },
                    label = { Text("To line") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val start = copyStartLine.toIntOrNull()
                val end = copyEndLine.toIntOrNull()
                val lines = editor.text.lines()
                if (start == null || end == null || start < 1 || end < start || end > lines.size) {
                    Toast.makeText(context, "Enter a valid range from 1 to ${lines.size}", Toast.LENGTH_SHORT).show()
                } else {
                    val selectedText = lines.subList(start - 1, end).joinToString("\n")
                    val clipboard = context.getSystemService(ClipboardManager::class.java)
                    clipboard.setPrimaryClip(ClipData.newPlainText("Lines $start-$end", selectedText))
                    Toast.makeText(context, "Copied lines $start-$end", Toast.LENGTH_SHORT).show()
                    showCopyRange = false
                }
            }) { Text("Copy") }
        },
        dismissButton = { TextButton(onClick = { showCopyRange = false }) { Text("Cancel") } }
    )
    if (showSettings) AlertDialog(
        onDismissRequest = { showSettings = false },
        title = { Text("Editor settings") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Dark theme"); Switch(dark, { dark = it }) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Line numbers"); Switch(lineNumbers, { lineNumbers = it }) }
            Text("Font size: ${fontSize.toInt()} sp")
            Slider(fontSize, { fontSize = it }, valueRange = 11f..24f)
        } },
        confirmButton = { TextButton(onClick = { showSettings = false }) { Text("Done") } }
    )
}

private fun languageName(file: String): String = when (file.substringAfterLast('.', "").lowercase(Locale.ROOT)) {
    "lua" -> "Lua"; "c", "h" -> "C"; "cpp", "cc", "cxx", "hpp" -> "C++"; "py" -> "Python"
    "java" -> "Java"; "js", "ts" -> "JavaScript"; "json" -> "JSON"; "html", "htm" -> "HTML"
    "css" -> "CSS"; "xml" -> "XML"; "sql" -> "SQL"; "md" -> "Markdown"; else -> "Plain text"
}
