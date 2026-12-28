package org.monogram.feature.dialog.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.monogram.core.ui.components.AppModalSheet
import org.monogram.feature.dialog.R
import kotlinx.coroutines.launch
import android.content.ClipData

/** Everything a message's text yields when it is read as data instead of as prose. */
internal data class ExtractedLinks(
    val urls: List<String> = emptyList(),
    val usernames: List<String> = emptyList(),
    val emails: List<String> = emptyList(),
    val phones: List<String> = emptyList(),
    val hashtags: List<String> = emptyList(),
) {
    val isEmpty: Boolean
        get() = urls.isEmpty() && usernames.isEmpty() && emails.isEmpty() &&
            phones.isEmpty() && hashtags.isEmpty()
}

private val URL_PATTERN = Regex("""(https?://|www\.)[^\s<>"']+""", RegexOption.IGNORE_CASE)
private val EMAIL_PATTERN = Regex("""[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}""")
private val USERNAME_PATTERN = Regex("""(?<![A-Za-z0-9_@/])@([A-Za-z0-9_]{4,32})\b""")
private val HASHTAG_PATTERN = Regex("""(?<![\p{L}\p{N}_#])#([\p{L}\p{N}_]{2,})""")
private val PHONE_PATTERN = Regex("""\+?\d[\d\s()\-]{5,}\d""")

/**
 * Pulls links, usernames, emails, phone numbers and hashtags out of message text.
 *
 * Pure text work with no network and no Android dependency, so it can be read and checked on its
 * own. Order is kept and duplicates are dropped, because a message that names the same link twice
 * should offer it once.
 */
internal fun extractLinks(text: String): ExtractedLinks {
    if (text.isBlank()) return ExtractedLinks()
    val urls = URL_PATTERN.findAll(text).map { it.value.trimEnd('.', ',', ')', ']', ';', ':') }
    val emails = EMAIL_PATTERN.findAll(text).map { it.value }
    val usernames = USERNAME_PATTERN.findAll(text).map { "@" + it.groupValues[1] }
    val hashtags = HASHTAG_PATTERN.findAll(text).map { "#" + it.groupValues[1] }
    val phones =
        PHONE_PATTERN.findAll(text)
            .map { it.value.trim() }
            .filter { candidate -> candidate.count { it.isDigit() } in 7..15 }
    return ExtractedLinks(
        urls = urls.distinct().toList(),
        usernames = usernames.distinct().toList(),
        emails = emails.distinct().toList(),
        phones = phones.distinct().toList(),
        hashtags = hashtags.distinct().toList(),
    )
}

/**
 * Shows what [extractLinks] found, one section per kind, each copying its own list. Nothing here
 * opens a link: it only hands the text back so it can be pasted somewhere.
 */
@Composable
internal fun LinkExtractSheet(
    text: String,
    onDismiss: () -> Unit,
) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val extracted = extractLinks(text)

    AppModalSheet(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp)
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.dialog_extract_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            if (extracted.isEmpty) {
                Text(
                    text = stringResource(R.string.dialog_extract_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ExtractSection(
                label = stringResource(R.string.dialog_extract_links),
                values = extracted.urls,
                onCopy = { values -> scope.launch { clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("links", values.joinToString("\n")))) } },
            )
            ExtractSection(
                label = stringResource(R.string.dialog_extract_usernames),
                values = extracted.usernames,
                onCopy = { values -> scope.launch { clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("usernames", values.joinToString("\n")))) } },
            )
            ExtractSection(
                label = stringResource(R.string.dialog_extract_emails),
                values = extracted.emails,
                onCopy = { values -> scope.launch { clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("emails", values.joinToString("\n")))) } },
            )
            ExtractSection(
                label = stringResource(R.string.dialog_extract_phones),
                values = extracted.phones,
                onCopy = { values -> scope.launch { clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("phones", values.joinToString("\n")))) } },
            )
            ExtractSection(
                label = stringResource(R.string.dialog_extract_hashtags),
                values = extracted.hashtags,
                onCopy = { values -> scope.launch { clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("hashtags", values.joinToString("\n")))) } },
            )
        }
    }
}

@Composable
private fun ExtractSection(
    label: String,
    values: List<String>,
    onCopy: (List<String>) -> Unit,
) {
    if (values.isEmpty()) return
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(onClick = { onCopy(values) }) {
            Text(stringResource(R.string.dialog_extract_copy))
        }
    }
    values.forEach { value ->
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        )
    }
}
