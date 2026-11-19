@file:OptIn(ExperimentalMaterial3Api::class)
@file:Suppress("UnusedPrivateMember")

package org.fossify.documents.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.fossify.commons.compose.extensions.MyDevices
import org.fossify.commons.compose.lists.SimpleColumnScaffold
import org.fossify.commons.compose.settings.SettingsGroup
import org.fossify.commons.compose.settings.SettingsHorizontalDivider
import org.fossify.commons.compose.settings.SettingsPreferenceComponent
import org.fossify.commons.compose.settings.SettingsSwitchComponent
import org.fossify.commons.compose.settings.SettingsTitleTextComponent
import org.fossify.commons.compose.theme.AppThemeSurface
import org.fossify.commons.compose.theme.SimpleTheme
import org.fossify.commons.helpers.isTiramisuPlus
import org.fossify.documents.R
import org.fossify.documents.helpers.DocPulseThemeMode

@Composable
internal fun SettingsScreen(
    themeMode: DocPulseThemeMode,
    onThemeModeChange: (DocPulseThemeMode) -> Unit,
    displayLanguage: String,
    isUseEnglishEnabled: Boolean,
    isUseEnglishChecked: Boolean,
    isShowingCheckmarksOnSwitches: Boolean,
    rememberPdfPage: Boolean,
    horizontalPdfPaging: Boolean,
    showPdfPageIndicator: Boolean,
    showFileLocations: Boolean,
    onUseEnglishPress: (Boolean) -> Unit,
    onSetupLanguagePress: () -> Unit,
    onRememberPdfPageChange: (Boolean) -> Unit,
    onHorizontalPdfPagingChange: (Boolean) -> Unit,
    onPdfPageIndicatorChange: (Boolean) -> Unit,
    onShowFileLocationsChange: (Boolean) -> Unit,
    goBack: () -> Unit,
) {
    SimpleColumnScaffold(title = stringResource(id = org.fossify.commons.R.string.settings), goBack = goBack) {
        SettingsGroup(title = {
            SettingsTitleTextComponent(text = stringResource(id = R.string.appearance))
        }) {
            val modes = DocPulseThemeMode.entries
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                modes.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = themeMode == mode,
                        onClick = { onThemeModeChange(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = SimpleTheme.colorScheme.primaryContainer,
                            activeContentColor = SimpleTheme.colorScheme.onPrimaryContainer,
                        ),
                    ) {
                        Text(
                            text = when (mode) {
                                DocPulseThemeMode.SYSTEM -> stringResource(id = R.string.theme_system)
                                DocPulseThemeMode.LIGHT -> stringResource(id = R.string.theme_light)
                                DocPulseThemeMode.DARK -> stringResource(id = R.string.theme_dark)
                            },
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        if (isUseEnglishEnabled || isTiramisuPlus()) {
            SettingsHorizontalDivider()
            SettingsGroup(title = {
                SettingsTitleTextComponent(text = stringResource(id = org.fossify.commons.R.string.general_settings))
            }) {
                if (isUseEnglishEnabled) {
                    SettingsSwitchComponent(
                        label = stringResource(id = org.fossify.commons.R.string.use_english_language),
                        initialValue = isUseEnglishChecked,
                        onChange = onUseEnglishPress,
                        showCheckmark = isShowingCheckmarksOnSwitches,
                    )
                }
                if (isTiramisuPlus()) {
                    SettingsPreferenceComponent(
                        label = stringResource(id = org.fossify.commons.R.string.language),
                        value = displayLanguage,
                        doOnPreferenceClick = onSetupLanguagePress,
                        preferenceLabelColor = SimpleTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        SettingsHorizontalDivider()
        SettingsGroup(title = {
            SettingsTitleTextComponent(text = stringResource(id = R.string.documents))
        }) {
            SettingsSwitchComponent(
                label = stringResource(id = R.string.show_file_locations),
                initialValue = showFileLocations,
                onChange = onShowFileLocationsChange,
                showCheckmark = isShowingCheckmarksOnSwitches,
            )
        }

        SettingsHorizontalDivider()
        SettingsGroup(title = {
            SettingsTitleTextComponent(text = stringResource(id = R.string.pdf_reading))
        }) {
            SettingsSwitchComponent(
                label = stringResource(id = R.string.pdf_horizontal_paging),
                initialValue = horizontalPdfPaging,
                onChange = onHorizontalPdfPagingChange,
                showCheckmark = isShowingCheckmarksOnSwitches,
            )
            SettingsSwitchComponent(
                label = stringResource(id = R.string.remember_pdf_page),
                initialValue = rememberPdfPage,
                onChange = onRememberPdfPageChange,
                showCheckmark = isShowingCheckmarksOnSwitches,
            )
            SettingsSwitchComponent(
                label = stringResource(id = R.string.pdf_page_indicator),
                initialValue = showPdfPageIndicator,
                onChange = onPdfPageIndicatorChange,
                showCheckmark = isShowingCheckmarksOnSwitches,
            )
        }
    }
}

@Composable
@MyDevices
private fun SettingsScreenPreview() {
    AppThemeSurface {
        SettingsScreen(
            themeMode = DocPulseThemeMode.SYSTEM,
            onThemeModeChange = {},
            displayLanguage = "English",
            isUseEnglishEnabled = false,
            isUseEnglishChecked = false,
            isShowingCheckmarksOnSwitches = false,
            rememberPdfPage = true,
            horizontalPdfPaging = false,
            showPdfPageIndicator = true,
            showFileLocations = false,
            onUseEnglishPress = {},
            onSetupLanguagePress = {},
            onRememberPdfPageChange = {},
            onHorizontalPdfPagingChange = {},
            onPdfPageIndicatorChange = {},
            onShowFileLocationsChange = {},
            goBack = {},
        )
    }
}
