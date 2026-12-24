package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.mail.folders.components.FolderName
import com.otusfoss.core.designsystem.mail.folders.components.FolderNameGlyph
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_add
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.folders.elements.FolderPath
import com.otusfoss.core.designsystem.shared.people.components.PersonPillFrame
import com.otusfoss.core.designsystem.shared.people.components.PersonPillSize
import com.otusfoss.core.designsystem.shared.people.components.Recipient
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.MailDetailsTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/**
 * The [people] of one field of a mail, such as To, as chips after its [label]. The chips wrap, and
 * the next line starts under the label. A tap on one runs [onPerson] with its index. A [date] ends
 * the first line, or takes the next one where a long name or large text leaves it no room.
 */
@Composable
public fun MailPeople(
    label: String,
    people: List<Recipient>,
    onPerson: ((Int) -> Unit)?,
    modifier: Modifier = Modifier,
    date: String? = null,
) {
    FlowRow(
        modifier.fillMaxWidth().padding(vertical = MailDetailsTokens.padding),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        LabeledFlow(label, Sizes.chipHeight) {
            people.forEachIndexed { index, person ->
                PersonFact(person, onClick = onPerson?.let { { it(index) } })
            }
        }
        if (date != null) DetailText(date)
    }
}

/** One [person] of a mail. Screen readers read a person without an [onClick] once, as text. */
@Composable
private fun PersonFact(
    person: Recipient,
    onClick: (() -> Unit)?,
) {
    PersonPillFrame(
        person.name,
        person.avatar,
        PersonPillSize.Compact,
        if (onClick == null) Modifier.semantics(mergeDescendants = true) {} else Modifier,
        person.description,
        if (onClick == null) Modifier else Modifier.clickable(role = Role.Button, onClick = onClick),
    )
}

/** A fact about a mail as [text] after its [label], such as the domain it is verified for, with an [icon] before it. */
@Composable
public fun MailDetail(
    label: String,
    text: String,
    modifier: Modifier = Modifier,
    icon: DrawableResource? = null,
) {
    LabeledFlow(label, MailDetailsTokens.lineHeight, modifier) {
        if (icon == null) DetailText(text) else MailMark(icon, text)
    }
}

/** The [marks] of a mail, such as Flagged, each as a symbol and a word. */
@Composable
public fun MailMarks(
    marks: List<Pair<DrawableResource, String>>,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier.fillMaxWidth().heightIn(min = MailDetailsTokens.lineHeight),
        horizontalArrangement = Arrangement.spacedBy(MailDetailsTokens.markGap),
        verticalArrangement = Arrangement.spacedBy(MailDetailsTokens.gap, Alignment.CenterVertically),
    ) {
        marks.forEach { (icon, text) -> MailMark(icon, text) }
    }
}

/**
 * The [folders] a mail is in, by path, side by side while they fit. A tap on them runs [onFolders]. A
 * round add button after the last one runs [onAdd]; it is absent while that is null, as for a server
 * that allows one folder per mail.
 */
@Composable
public fun MailFolders(
    folders: List<FolderName>,
    onFolders: () -> Unit,
    onAdd: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier
            .fillMaxWidth()
            .padding(top = MailDetailsTokens.padding)
            .heightIn(min = MailDetailsTokens.foldersHeight)
            .clickable(onClickLabel = "Change folders", role = Role.Button, onClick = onFolders),
        horizontalArrangement = Arrangement.spacedBy(MailDetailsTokens.markGap),
        verticalArrangement = Arrangement.spacedBy(MailDetailsTokens.gap, Alignment.CenterVertically),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        folders.forEach { folder ->
            IconLine {
                FolderNameGlyph(folder, MailDetailsTokens.markIconSize)
                FolderPath(folder.path, fontSize = MailDetailsTokens.textSize)
            }
        }
        if (onAdd != null) AddButton(onAdd)
    }
}

@Composable
private fun AddButton(onClick: () -> Unit) {
    Box(
        Modifier
            .size(Sizes.chipHeight)
            .clip(CircleShape)
            .background(OtusColors.selectedFill)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Add to a folder" },
        contentAlignment = Alignment.Center,
    ) { Symbol(Res.drawable.symbol_add) }
}

/** A muted [label], then [content] after it on lines at least [height] tall, which wrap under the label. */
@Composable
private fun LabeledFlow(
    label: String,
    height: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    FlowRow(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(MailDetailsTokens.gap),
        verticalArrangement = Arrangement.spacedBy(MailDetailsTokens.gap),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.heightIn(min = height), contentAlignment = Alignment.Center) {
            Text(
                label,
                style = panelTextStyle(),
                color = OtusColors.text3,
                fontSize = MailDetailsTokens.labelSize,
                maxLines = 1,
            )
        }
        content()
    }
}

@Composable
private fun MailMark(
    icon: DrawableResource,
    text: String,
) {
    IconLine {
        Symbol(icon, size = MailDetailsTokens.markIconSize)
        DetailText(text, primary = true)
    }
}

@Composable
private fun IconLine(content: @Composable () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(MailDetailsTokens.markIconGap),
        verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}

@Composable
private fun DetailText(
    text: String,
    primary: Boolean = false,
) {
    Text(
        text,
        style = panelTextStyle(),
        color = if (primary) OtusColors.text1 else OtusColors.text2,
        fontSize = MailDetailsTokens.textSize,
        lineHeight = MailDetailsTokens.textLineHeight,
    )
}
