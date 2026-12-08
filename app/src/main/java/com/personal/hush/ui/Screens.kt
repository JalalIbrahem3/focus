package com.personal.hush.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.personal.hush.R

@Composable
fun PermissionsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 28.dp, vertical = 40.dp),
    ) {
        HushText(
            text = stringResource(R.string.permissions_title),
            style = HushTypography.Title,
        )
        Spacer(modifier = Modifier.height(12.dp))
        HushText(
            text = stringResource(R.string.permissions_subtitle),
            style = HushTypography.BodyDim,
        )
    }
}

@Composable
fun HomeScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 28.dp, vertical = 40.dp),
    ) {
        HushText(
            text = stringResource(R.string.home_title),
            style = HushTypography.Title,
        )
        Spacer(modifier = Modifier.height(12.dp))
        HushText(
            text = stringResource(R.string.home_subtitle),
            style = HushTypography.LabelDim,
        )
    }
}

@Composable
fun FocusHubScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 28.dp, vertical = 40.dp),
    ) {
        HushText(
            text = stringResource(R.string.hub_session_label),
            style = HushTypography.LabelDim,
        )
        Spacer(modifier = Modifier.height(16.dp))
        HushText(
            text = "00:00",
            style = HushTypography.Timer,
        )
    }
}

@Composable
fun EndConfirmScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 28.dp, vertical = 40.dp),
    ) {
        HushText(
            text = stringResource(R.string.end_confirm_title),
            style = HushTypography.Title,
        )
        Spacer(modifier = Modifier.height(12.dp))
        HushText(
            text = stringResource(R.string.end_confirm_subtitle),
            style = HushTypography.LabelDim,
        )
    }
}
