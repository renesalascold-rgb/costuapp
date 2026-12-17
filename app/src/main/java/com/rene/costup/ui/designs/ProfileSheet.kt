package com.rene.costup.ui.designs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.rene.costup.AppContainer
import com.rene.costup.data.ProfileEntity
import com.rene.costup.ui.common.QuietButton

/** Elegir con las medidas de quién se trazan los moldes. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSheet(app: AppContainer, profiles: List<ProfileEntity>, onNew: () -> Unit, onClose: () -> Unit) {
    val active = profiles.firstOrNull { it.id == app.prefs.profileId } ?: profiles.firstOrNull()
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 16.dp)) {
            Text("¿Para quién es?", Modifier.padding(horizontal = 20.dp), style = MaterialTheme.typography.headlineSmall)
            profiles.forEach { p ->
                val on = p.id == active?.id
                Row(
                    Modifier.fillMaxWidth().selectable(on, role = Role.RadioButton) { app.prefs.profileId = p.id; onClose() }
                        .heightIn(min = 56.dp).padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(p.name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    RadioButton(on, onClick = null)
                }
            }
            QuietButton("Medir a alguien más", onNew, Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp))
        }
    }
}
