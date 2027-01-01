package pl.tebestudio.teg

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
fun Child.displayName() = stringResource(R.string.child_name, avatar.orEmpty(), name.ifBlank { stringResource(R.string.child) }, id)

@Composable
@OptIn(ExperimentalLayoutApi::class,androidx.compose.ui.ExperimentalComposeUiApi::class)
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
    val latest = java.time.Year.now().value
    val nameOk = validText(name,100)
    val yearOk = year.isEmpty() || (year.toIntOrNull() ?: 0) in 1000..latest
    val field = Modifier.fillMaxWidth().semantics { testTagsAsResourceId = true }
    OutlinedTextField(name,{ name = it },field.testTag("child_name_field"),singleLine = true,
        label = { Text(stringResource(R.string.b_person)) },isError = name.isNotEmpty() && !nameOk,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next))
    if (name.isNotEmpty() && !nameOk) Text(stringResource(R.string.b_name_error),color = MaterialTheme.colorScheme.error)
    OutlinedTextField(year,{ year = it },field.testTag("child_year_field"),singleLine = true,
        label = { Text(stringResource(R.string.birth_year)) },isError = !yearOk,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number,imeAction = ImeAction.Done))
    if (!yearOk) Text(stringResource(R.string.b_year_error,latest),color = MaterialTheme.colorScheme.error)
    Text(stringResource(R.string.avatar))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (symbol in avatars) FilterChip(selected = symbol == avatar,
            onClick = { avatar = if (avatar == symbol) null else symbol },
            label = { Text(symbol) },modifier = Modifier.sizeIn(minWidth = 48.dp,minHeight = 48.dp))
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(enabled = nameOk && yearOk, onClick = {
            save(Child(child?.id ?: 0, name, year.toIntOrNull(), avatar, child?.active ?: true))
            editing = false
        }) { Text(stringResource(R.string.save)) }
        TextButton(onClick = { editing = false }) { Text(stringResource(R.string.cancel)) }
    }
}
