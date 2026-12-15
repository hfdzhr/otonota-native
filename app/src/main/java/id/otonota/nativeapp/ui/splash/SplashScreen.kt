package id.otonota.nativeapp.ui.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.otonota.nativeapp.R
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.BrandWash
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.OtoNotaTheme
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.otoShadow

/**
 * The opening mark on white paper stock, matching the white app bar of the
 * cashier screen so the transition does not flash a dark cover.
 */
@Composable
fun SplashRoute(
    onFinished: () -> Unit,
    viewModel: SplashViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(state.finished) {
        if (state.finished) {
            currentOnFinished()
        }
    }
    SplashScreen()
}

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val markShape = RoundedCornerShape(8.dp)
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .otoShadow(shape = markShape, elevation = 3.dp)
                    .clip(markShape)
                    .background(BrandWash, markShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.app_monogram),
                    style = OtoType.Amount,
                    color = BrandDeep,
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.app_name).uppercase(),
                style = OtoType.ShopName.copy(fontSize = 22.sp, letterSpacing = 3.sp),
                color = Ink,
            )
        }
    }
}

@Preview(name = "Splash", showBackground = true, widthDp = 392, heightDp = 860)
@Composable
private fun SplashPreview() {
    OtoNotaTheme {
        SplashScreen()
    }
}
