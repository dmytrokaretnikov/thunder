package com.dakar.thunder.core.ui

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.dakar.thunder.R

/**
 * App-wide top app bar: title centered, an optional action slot on the right.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThunderTopAppBar(
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    CenterAlignedTopAppBar(
        title = { Text(stringResource(R.string.app_name)) },
        actions = actions,
        modifier = modifier,
    )
}
