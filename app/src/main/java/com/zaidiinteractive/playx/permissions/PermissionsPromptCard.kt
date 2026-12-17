package com.zaidiinteractive.playx.permissions

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zaidiinteractive.playx.app.theme.PlayXColors

/**
 * Interactive runtime permission and SAF fallback card for accessing local device media.
 */
@Composable
fun PermissionsPromptCard(
    snapshot: PermissionCheckSnapshot,
    onPermissionsEvaluated: () -> Unit,
    onAddSafFolderClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onPermissionsEvaluated()
    }

    val permissionsToRequest = buildList {
        addAll(MediaPermissionPolicy.requiredMediaPermissions())
        MediaPermissionPolicy.optionalNotificationPermission()?.let { add(it) }
    }.toTypedArray()

    Surface(
        color = PlayXColors.SurfaceElevated,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, PlayXColors.SurfaceBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (snapshot.videoAccess == MediaPermissionStatus.PARTIAL_VISUAL_GRANTED) {
                    "Partial Media Access Active"
                } else {
                    "Local Media Access Needed"
                },
                style = MaterialTheme.typography.titleMedium,
                color = PlayXColors.TextPrimary
            )

            Text(
                text = "Allow PlayX to scan your device video and audio collections via MediaStore, or mount a specific folder using Storage Access Framework.",
                style = MaterialTheme.typography.bodyMedium,
                color = PlayXColors.TextSecondary
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { permissionLauncher.launch(permissionsToRequest) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PlayXColors.PurplePrimary,
                        contentColor = PlayXColors.TextPrimary
                    )
                ) {
                    Text("Grant Access")
                }

                OutlinedButton(
                    onClick = onAddSafFolderClick,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = PlayXColors.CyanBright
                    )
                ) {
                    Text("Pick Folder (SAF)")
                }
            }
        }
    }
}
