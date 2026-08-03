package com.eventickets.app.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.eventickets.app.R

fun Modifier.accessibleButton(
    label: String,
    enabled: Boolean = true,
    state: String? = null,
    mergeDescendants: Boolean = true,
): Modifier = semantics(mergeDescendants = mergeDescendants) {
    role = Role.Button
    contentDescription = label
    onClick(label = label, action = null)
    if (!enabled) disabled()
    if (state != null) stateDescription = state
}

fun Modifier.accessibleStatus(
    description: String,
): Modifier = semantics(mergeDescendants = true) {
    liveRegion = LiveRegionMode.Polite
    contentDescription = description
    stateDescription = description
}

@Composable
fun Modifier.accessibleSelection(
    label: String,
    isSelected: Boolean,
    roleValue: Role = Role.Tab,
): Modifier {
    val selectedLabel = stringResource(R.string.state_selected)
    val notSelectedLabel = stringResource(R.string.state_not_selected)
    return semantics(mergeDescendants = true) {
        role = roleValue
        contentDescription = label
        selected = isSelected
        stateDescription = if (isSelected) selectedLabel else notSelectedLabel
    }
}

/** Marca o nó como cabeçalho, permitindo navegação por cabeçalhos no TalkBack. */
fun Modifier.accessibleHeading(): Modifier = semantics { heading() }

fun requiredFieldDescription(label: String): String = "$label, campo obrigatório"
