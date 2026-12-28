package com.northfield.evload.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.northfield.evload.BuildConfig
import com.northfield.evload.R
import com.northfield.evload.data.billing.BillingSku
import com.northfield.evload.data.billing.BillingUiState
import com.northfield.evload.data.prefs.EvLoadPreferences
import com.northfield.evload.data.prefs.ThemeMode
import com.northfield.evload.data.sync.CloudSyncState
import com.northfield.evload.domain.export.ExportFormatter
import com.northfield.evload.domain.model.PanelSurveyInput
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun PaywallModalSheet(
    billingState: BillingUiState,
    onDismiss: () -> Unit,
    onPurchaseSku: (Activity, BillingSku) -> Unit,
    onRestorePurchases: () -> Unit,
) {
    val activity = LocalContext.current as? Activity
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .testTag("sheet_paywall"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.paywall_title),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("btn_close_paywall"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }
            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            listOf(
                R.string.paywall_feat_ai,
                R.string.paywall_feat_pdf,
                R.string.paywall_feat_sync,
                R.string.paywall_feat_unlimited,
            ).forEach { resId ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(text = stringResource(resId), style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            SkuPlanButton(
                title = stringResource(R.string.plan_yearly_title),
                price = billingState.formattedPrices[BillingSku.YEARLY] ?: BillingSku.YEARLY.fallbackPrice,
                badge = stringResource(R.string.plan_yearly_badge),
                highlighted = true,
                onClick = { activity?.let { onPurchaseSku(it, BillingSku.YEARLY) } },
                tag = "btn_buy_yearly",
            )
            SkuPlanButton(
                title = stringResource(R.string.plan_monthly_title),
                price = billingState.formattedPrices[BillingSku.MONTHLY] ?: BillingSku.MONTHLY.fallbackPrice,
                badge = null,
                highlighted = false,
                onClick = { activity?.let { onPurchaseSku(it, BillingSku.MONTHLY) } },
                tag = "btn_buy_monthly",
            )
            SkuPlanButton(
                title = stringResource(R.string.plan_lifetime_title),
                price = billingState.formattedPrices[BillingSku.LIFETIME] ?: BillingSku.LIFETIME.fallbackPrice,
                badge = null,
                highlighted = false,
                onClick = { activity?.let { onPurchaseSku(it, BillingSku.LIFETIME) } },
                tag = "btn_buy_lifetime",
            )

            TextButton(
                onClick = onRestorePurchases,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_restore_purchases"),
            ) {
                Text(text = stringResource(R.string.action_restore_purchases))
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun SkuPlanButton(
    title: String,
    price: String,
    badge: String?,
    highlighted: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag(tag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (badge != null) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Text(text = price, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun SettingsModalSheet(
    preferences: EvLoadPreferences,
    cloudSyncState: CloudSyncState,
    onDismiss: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetDebugProPreview: (Boolean) -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .testTag("sheet_settings"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("btn_close_settings"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }

            Text(
                text = stringResource(R.string.settings_appearance),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = preferences.themeMode == ThemeMode.SYSTEM,
                    onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                    label = { Text(text = stringResource(R.string.theme_system)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_theme_system"),
                )
                FilterChip(
                    selected = preferences.themeMode == ThemeMode.LIGHT,
                    onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                    label = { Text(text = stringResource(R.string.theme_light)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_theme_light"),
                )
                FilterChip(
                    selected = preferences.themeMode == ThemeMode.DARK,
                    onClick = { onSetThemeMode(ThemeMode.DARK) },
                    label = { Text(text = stringResource(R.string.theme_dark)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_theme_dark"),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_dynamic_color),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = preferences.useDynamicColor,
                    onCheckedChange = onSetDynamicColor,
                    modifier = Modifier.testTag("switch_dynamic_color"),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_pro_preview),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = stringResource(R.string.settings_pro_preview_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = preferences.debugProPreview,
                    onCheckedChange = onSetDebugProPreview,
                    modifier = Modifier.testTag("switch_pro_preview"),
                )
            }

            HorizontalDivider()

            Text(
                text = stringResource(R.string.settings_cloud_section),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (cloudSyncState.signedInUid != null) {
                Text(
                    text = stringResource(
                        R.string.settings_signed_in_as,
                        cloudSyncState.signedInEmail ?: cloudSyncState.signedInUid,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_sign_out"),
                ) {
                    Text(text = stringResource(R.string.action_sign_out))
                }
            } else {
                Text(
                    text = stringResource(R.string.settings_offline_local),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = { activity?.let(onSignInGoogle) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_google_sign_in"),
                ) {
                    Text(text = stringResource(R.string.action_google_sign_in))
                }
            }

            TextButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL))
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_privacy_policy"),
            ) {
                Text(text = stringResource(R.string.action_privacy_policy))
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SavedSurveysModalSheet(
    surveys: List<PanelSurveyInput>,
    isProUnlocked: Boolean,
    onDismiss: () -> Unit,
    onSelectSurvey: (PanelSurveyInput) -> Unit,
    onDeleteSurvey: (String) -> Unit,
    onNewSurvey: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .testTag("sheet_saved_surveys"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.saved_surveys_title),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("btn_close_saved_surveys"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }

            if (!isProUnlocked) {
                Text(
                    text = stringResource(R.string.free_limit_banner),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            if (surveys.isEmpty()) {
                Text(
                    text = stringResource(R.string.saved_surveys_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                surveys.forEach { survey ->
                    Surface(
                        onClick = { onSelectSurvey(survey) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = survey.projectName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${survey.serviceRating.amps}A · ${survey.evseAmperage.continuousAmps}A EVSE · ${survey.oneWayRunFeet} ft",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = { onDeleteSurvey(survey.id) },
                                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.Delete,
                                    contentDescription = stringResource(R.string.cd_delete_survey),
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onDismiss()
                    onNewSurvey()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(text = stringResource(R.string.action_new_survey))
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ExportModalSheet(
    currentSurvey: PanelSurveyInput,
    permitSummaryText: String,
    csvText: String,
    onDismiss: () -> Unit,
    onGeneratePdf: ((File) -> Unit) -> Unit,
    onImportJson: (String) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var importText by rememberSaveable { mutableStateOf("") }
    val copiedMsg = stringResource(R.string.copied_to_clipboard)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .testTag("sheet_export"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.export_sheet_title),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("btn_close_export"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }

            Button(
                onClick = {
                    clipboard.setText(AnnotatedString(permitSummaryText))
                    onShowMessage(copiedMsg)
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, currentSurvey.projectName)
                        putExtra(Intent.EXTRA_TEXT, permitSummaryText)
                    }
                    runCatching { context.startActivity(Intent.createChooser(sendIntent, currentSurvey.projectName)) }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_share_text"),
            ) {
                Icon(Icons.Rounded.Description, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.action_share_text))
            }

            OutlinedButton(
                onClick = {
                    clipboard.setText(AnnotatedString(csvText))
                    onShowMessage(copiedMsg)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_share_csv"),
            ) {
                Icon(Icons.Rounded.TableChart, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.action_share_csv))
            }

            OutlinedButton(
                onClick = {
                    onGeneratePdf { file ->
                        val uri = FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            file,
                        )
                        val pdfIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        runCatching { context.startActivity(Intent.createChooser(pdfIntent, file.name)) }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_generate_pdf"),
            ) {
                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.action_generate_pdf))
            }

            OutlinedButton(
                onClick = {
                    clipboard.setText(AnnotatedString(ExportFormatter.toSurveyJson(currentSurvey)))
                    onShowMessage(copiedMsg)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_copy_json"),
            ) {
                Text(text = stringResource(R.string.action_copy_json))
            }

            OutlinedTextField(
                value = importText,
                onValueChange = { importText = it },
                label = { Text(text = stringResource(R.string.field_import_json)) },
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_import_json"),
            )

            OutlinedButton(
                onClick = { onImportJson(importText) },
                enabled = importText.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_import_json"),
            ) {
                Text(text = stringResource(R.string.action_import_json))
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
