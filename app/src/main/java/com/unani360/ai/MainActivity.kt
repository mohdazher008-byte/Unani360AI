package com.unani360.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.net.URLEncoder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { UnaniApp() }
    }
}

data class Paper(
    val title: String,
    val year: String,
    val journal: String,
    val abstractText: String,
    val doi: String,
    val pmid: String,
    val url: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnaniApp() {
    var language by remember { mutableStateOf("Hinglish") }
    var query by remember { mutableStateOf("") }
    var papers by remember { mutableStateOf<List<Paper>>(emptyList()) }
    var status by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val isHindi = language == "Hinglish"
    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Unani360AI") },
                    actions = {
                        TextButton(onClick = {
                            language = if (language == "Hinglish") "English" else "Hinglish"
                        }) { Text(language) }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    if (isHindi) "Unani medicines aur research literature search karein"
                    else "Search Unani medicines and research literature",
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (isHindi) "Medicine ka naam ya research term" else "Medicine name or research term") },
                    singleLine = true
                )
                Button(
                    enabled = query.isNotBlank() && !loading,
                    onClick = {
                        scope.launch {
                            loading = true
                            status = if (isHindi) "Research search ho rahi hai..." else "Searching research..."
                            papers = emptyList()
                            try {
                                papers = searchEuropePmc(query.trim())
                                status = if (papers.isEmpty()) {
                                    if (isHindi) "Koi paper nahi mila." else "No papers found."
                                } else {
                                    if (isHindi) "${papers.size} results mile." else "${papers.size} results found."
                                }
                            } catch (e: Exception) {
                                status = (if (isHindi) "Search error: " else "Search error: ") +
                                    (e.localizedMessage ?: "Unknown error")
                            } finally {
                                loading = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (loading) "Please wait..." else if (isHindi) "Research Search" else "Search Research")
                }
                if (status.isNotBlank()) Text(status, style = MaterialTheme.typography.bodyMedium)
                Text(
                    if (isHindi) "Note: Ye research search hai, diagnosis ya prescription tool nahi."
                    else "Note: This is a research search, not a diagnosis or prescribing tool.",
                    style = MaterialTheme.typography.bodySmall
                )
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            if (isHindi) "About Unani360AI" else "About Unani360AI",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text("Created by", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Dr.Azhar  •  Dr.Adil",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(papers) { paper ->
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(paper.title, style = MaterialTheme.typography.titleSmall)
                                Text(listOf(paper.year, paper.journal).filter { it.isNotBlank() }.joinToString(" • "))
                                if (paper.abstractText.isNotBlank()) Text(paper.abstractText)
                                if (paper.doi.isNotBlank()) Text("DOI: ${paper.doi}")
                                if (paper.pmid.isNotBlank()) Text("PMID: ${paper.pmid}")
                                Text(paper.url, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

suspend fun searchEuropePmc(term: String): List<Paper> = withContext(Dispatchers.IO) {
    val encoded = URLEncoder.encode(term, "UTF-8")
    val endpoint = "https://www.ebi.ac.uk/europepmc/webservices/rest/search?query=$encoded&format=json&pageSize=20"
    val body = URL(endpoint).readText()
    val root = JSONObject(body)
    val results = root.getJSONObject("resultList").getJSONArray("result")
    buildList {
        for (i in 0 until results.length()) {
            val item = results.getJSONObject(i)
            val title = item.optString("title")
            val source = item.optString("source")
            val id = item.optString("id")
            val doi = item.optString("doi")
            val pmid = item.optString("pmid")
            val url = when {
                pmid.isNotBlank() -> "https://europepmc.org/article/MED/$pmid"
                doi.isNotBlank() -> "https://doi.org/$doi"
                else -> "https://europepmc.org/search?query=$encoded"
            }
            add(
                Paper(
                    title = title,
                    year = item.optString("pubYear"),
                    journal = item.optString("journalTitle"),
                    abstractText = item.optString("abstractText"),
                    doi = doi,
                    pmid = pmid,
                    url = url
                )
            )
        }
    }
}
