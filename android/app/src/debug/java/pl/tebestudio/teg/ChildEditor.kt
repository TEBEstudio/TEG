package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
fun Child.displayName() = stringResource(R.string.child_name, avatar.orEmpty(), name.ifBlank { stringResource(R.string.child) }, id)

@Composable
fun ChildEditor(child: Child? = null, save: (Child) -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    if (!editing) {
        TextButton(onClick = { editing = true }) {
            Text(stringResource(if (child == null) R.string.add_child else R.string.edit_child))
        }
        return
    }
    var name by rememberSaveable { mutableStateOf(child?.name.orEmpty()) }
    var year by rememberSaveable { mutableStateOf(child?.year?.toString().orEmpty()) }
    var avatar by rememberSaveable { mutableStateOf(child?.avatar) }
    OutlinedTextField(name, { name = it }, singleLine = true, label = { Text(stringResource(R.string.name)) })
    OutlinedTextField(year, { year = it }, singleLine = true, label = { Text(stringResource(R.string.birth_year)) })
    Text(stringResource(R.string.avatar))
    for (group in avatars.chunked(3)) Row {
        for (symbol in group) FilterChip(selected = symbol == avatar,
            onClick = { avatar = if (avatar == symbol) null else symbol },
            label = { Text(symbol) }, modifier = Modifier.padding(horizontal = 4.dp))
    }
    val valid = validText(name, 100) && (year.isEmpty() || (year.toIntOrNull() ?: 0) in 1000..java.time.Year.now().value)
    Row {
        Button(enabled = valid, onClick = {
            save(Child(child?.id ?: 0, name, year.toIntOrNull(), avatar, child?.active ?: true))
            editing = false
        }) { Text(stringResource(R.string.save)) }
        TextButton(onClick = { editing = false }) { Text(stringResource(R.string.cancel)) }
    }
}
