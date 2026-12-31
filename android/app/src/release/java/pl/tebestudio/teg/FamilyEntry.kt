package pl.tebestudio.teg

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource

@Composable
fun FamilyEntry() {
    Image(painterResource(R.drawable.brand), stringResource(R.string.app_name))
}
