package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ClaimIncidentType
import com.example.data.InsuranceApplication
import com.example.data.InsuranceClaim
import com.example.data.UiState
import com.example.ui.theme.RaagBorder
import com.example.ui.theme.RaagCrimson
import com.example.ui.theme.RaagDarkRed
import com.example.ui.theme.RaagGold
import com.example.ui.theme.RaagGoldSoft
import com.example.ui.theme.RaagInk
import com.example.ui.theme.RaagMuted
import com.example.ui.theme.RaagWhite
import com.example.ui.theme.StatusDangerInk
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusSuccessInk
import com.example.viewmodel.ClaimFormState
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun CustomerClaimSection(
    claimForm: ClaimFormState,
    applications: List<InsuranceApplication>,
    claimsState: UiState<List<InsuranceClaim>>,
    busy: Boolean,
    onSelectApplication: (InsuranceApplication) -> Unit,
    onUpdateClaimForm: ((ClaimFormState) -> ClaimFormState) -> Unit,
    onPickClaimPhotoGallery: () -> Unit,
    onCaptureClaimPhotoCamera: () -> Unit,
    onRemoveClaimPhoto: (Int) -> Unit,
    onSubmitClaim: () -> Unit,
    onResetClaimForm: () -> Unit
) {
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        // Header Banner
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = RaagDarkRed),
            border = BorderStroke(1.5.dp, RaagGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.ReportProblem,
                    contentDescription = null,
                    tint = RaagGold,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "EV एक्सीडेंट / डैमेज क्लेम (File Insurance Claim)",
                        style = MaterialTheme.typography.titleMedium,
                        color = RaagWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "दुर्घटना, आग, चोरी या बैटरी नुकसान की फोटो अपलोड करें और विवरण भरें। एडमिन जाँच व Approval के बाद स्टेटस यहीं दिखेगा।",
                        style = MaterialTheme.typography.bodySmall,
                        color = RaagGoldSoft
                    )
                }
            }
        }

        // Claim Filing Form Card
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = RaagWhite),
            border = BorderStroke(1.dp, RaagBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "नया क्लेम दर्ज करें (Submit New EV Claim)",
                    style = MaterialTheme.typography.titleMedium,
                    color = RaagDarkRed,
                    fontWeight = FontWeight.Bold
                )

                // Quick-link existing application / policy
                if (applications.isNotEmpty()) {
                    Text(
                        text = "अपनी पॉलिसी / आवेदन चुनें (Auto-Fill):",
                        style = MaterialTheme.typography.labelMedium,
                        color = RaagMuted
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        applications.forEach { app ->
                            val selected = claimForm.selectedApplicationId == app.id
                            Surface(
                                onClick = { onSelectApplication(app) },
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) RaagCrimson else RaagGoldSoft.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, if (selected) RaagCrimson else RaagGold)
                            ) {
                                Text(
                                    text = "${app.applicationCode} · ${app.registrationNumber.ifBlank { app.fullName }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) RaagWhite else RaagDarkRed,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                // Incident Type Selector
                Text(
                    text = "घटना का प्रकार चुनें (Incident Type) *",
                    style = MaterialTheme.typography.labelLarge,
                    color = RaagDarkRed
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ClaimIncidentType.entries.forEach { type ->
                        val active = claimForm.incidentType == type
                        Surface(
                            onClick = { onUpdateClaimForm { it.copy(incidentType = type) } },
                            shape = RoundedCornerShape(20.dp),
                            color = if (active) RaagCrimson else RaagWhite,
                            border = BorderStroke(1.dp, if (active) RaagCrimson else RaagBorder)
                        ) {
                            Text(
                                text = "${type.labelHi} (${type.labelEn})",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) RaagWhite else RaagInk,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = claimForm.customerName,
                    onValueChange = { v -> onUpdateClaimForm { it.copy(customerName = v) } },
                    label = { Text("ग्राहक का पूरा नाम * (Customer Name)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("claim_customer_name")
                )

                OutlinedTextField(
                    value = claimForm.customerMobile,
                    onValueChange = { v -> onUpdateClaimForm { it.copy(customerMobile = v.filter { ch -> ch.isDigit() || ch == '+' }.take(15)) } },
                    label = { Text("मोबाइल नंबर * (Mobile Number)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("claim_mobile")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = claimForm.vehicleRegistration,
                        onValueChange = { v -> onUpdateClaimForm { it.copy(vehicleRegistration = v) } },
                        label = { Text("स्कूटी 26 / Reg No.") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = claimForm.policyNumber,
                        onValueChange = { v -> onUpdateClaimForm { it.copy(policyNumber = v) } },
                        label = { Text("Policy No. (यदि हो)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = claimForm.incidentDate,
                        onValueChange = { v -> onUpdateClaimForm { it.copy(incidentDate = v) } },
                        label = { Text("घटना की तारीख * (Date)") },
                        placeholder = { Text("YYYY-MM-DD") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("claim_date")
                    )
                    OutlinedTextField(
                        value = claimForm.estimatedLossText,
                        onValueChange = { v -> onUpdateClaimForm { it.copy(estimatedLossText = v.filter { ch -> ch.isDigit() }.take(7)) } },
                        label = { Text("अनुमानित नुकसान ₹") },
                        placeholder = { Text("e.g. 5000") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = claimForm.incidentLocation,
                    onValueChange = { v -> onUpdateClaimForm { it.copy(incidentLocation = v) } },
                    label = { Text("घटना का स्थान * (Incident Location)") },
                    placeholder = { Text("शहर / सड़क / नजदीकी जगह का नाम") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("claim_location")
                )

                OutlinedTextField(
                    value = claimForm.damageDescription,
                    onValueChange = { v -> onUpdateClaimForm { it.copy(damageDescription = v) } },
                    label = { Text("दुर्घटना / नुकसान का विवरण * (Damage Details)") },
                    placeholder = { Text("कैसे और कितना नुकसान हुआ, विस्तार से लिखें...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("claim_description")
                )

                // Accident / Damage Photo Upload Section (up to 3 photos)
                Text(
                    text = "दुर्घटना / नुकसान की फोटो अपलोड करें (${claimForm.uploadedPhotos.size}/3) *",
                    style = MaterialTheme.typography.labelLarge,
                    color = RaagDarkRed
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCaptureClaimPhotoCamera,
                        enabled = !busy && claimForm.uploadedPhotos.size < 3,
                        border = BorderStroke(1.dp, RaagDarkRed),
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("claim_photo_camera_btn")
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = RaagDarkRed, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("कैमरा फोटो", color = RaagDarkRed)
                    }
                    OutlinedButton(
                        onClick = onPickClaimPhotoGallery,
                        enabled = !busy && claimForm.uploadedPhotos.size < 3,
                        border = BorderStroke(1.dp, RaagCrimson),
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("claim_photo_gallery_btn")
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = RaagCrimson, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("गैलरी से चुनें", color = RaagCrimson)
                    }
                }

                if (claimForm.uploadedPhotos.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        claimForm.uploadedPhotos.forEachIndexed { index, photo ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(116.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, RaagGold, RoundedCornerShape(10.dp))
                                    .background(Color(0xFFFCF9F7))
                                    .padding(6.dp)
                            ) {
                                if (photo.previewBitmap != null) {
                                    Image(
                                        bitmap = photo.previewBitmap.asImageBitmap(),
                                        contentDescription = "Damage photo ${index + 1}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(92.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Photo #${index + 1}", style = MaterialTheme.typography.labelSmall, color = RaagDarkRed)
                                    IconButton(
                                        onClick = { onRemoveClaimPhoto(index) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Remove photo", tint = StatusDangerInk, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSubmitClaim,
                        enabled = !busy,
                        colors = ButtonDefaults.buttonColors(containerColor = RaagCrimson, contentColor = RaagWhite),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("claim_submit_button")
                    ) {
                        if (busy) {
                            CircularProgressIndicator(color = RaagGold, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Submitting...")
                        } else {
                            Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("क्लेम सबमिट करें (Submit Claim)", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    OutlinedButton(
                        onClick = onResetClaimForm,
                        enabled = !busy,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Text("साफ", color = RaagMuted)
                    }
                }
            }
        }

        // My Submitted Claims & Approval Tracking List
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = RaagWhite),
            border = BorderStroke(1.dp, RaagBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val claimList = (claimsState as? UiState.Success)?.data.orEmpty()
                Text(
                    text = "मेरे क्लेम व Approval स्टेटस (${claimList.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = RaagDarkRed,
                    fontWeight = FontWeight.Bold
                )
                when (claimsState) {
                    is UiState.Loading -> {
                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = RaagCrimson)
                        }
                    }
                    is UiState.Error -> {
                        Text(claimsState.message, style = MaterialTheme.typography.bodySmall, color = RaagCrimson)
                    }
                    is UiState.Success -> {
                        if (claimList.isEmpty()) {
                            Text(
                                text = "अभी कोई क्लेम दर्ज नहीं है। दुर्घटना या नुकसान होने पर ऊपर फॉर्म भरकर क्लेम सबमिट करें।",
                                style = MaterialTheme.typography.bodySmall,
                                color = RaagMuted
                            )
                        } else {
                            claimList.forEach { claim ->
                                Surface(
                                    color = Color(0xFFFCF9F7),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, RaagBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${claim.claimCode} · ${claim.parsedIncidentType.labelHi}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = RaagDarkRed,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            ClaimStatusBadge(claim.parsedStatus)
                                        }
                                        Text(
                                            text = "तारीख: ${claim.incidentDate}  |  स्थान: ${claim.incidentLocation}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = RaagInk
                                        )
                                        if (claim.vehicleRegistration.isNotBlank() || claim.policyNumber.isNotBlank()) {
                                            Text(
                                                text = "वाहन: ${claim.vehicleRegistration.ifBlank { "—" }}  |  पॉलिसी: ${claim.policyNumber.ifBlank { "—" }}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RaagMuted
                                            )
                                        }
                                        Text(
                                            text = claim.damageDescription,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = RaagMuted
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "अनुमानित: ₹${claim.estimatedLoss.toLong()} · ${claim.photoDocIds.size} photos",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RaagMuted
                                            )
                                            val timeStr = claim.createdAt?.toDate()?.let { dateFmt.format(it) } ?: "Just now"
                                            Text(timeStr, style = MaterialTheme.typography.labelSmall, color = RaagMuted)
                                        }
                                        if (claim.approvedAmount > 0.0) {
                                            Surface(
                                                color = StatusSuccessBg,
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "✓ स्वीकृत क्लेम राशि (Approved Amount): ₹${claim.approvedAmount.toLong()}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = StatusSuccessInk,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                        if (claim.adminRemarks.isNotBlank()) {
                                            Surface(
                                                color = RaagGoldSoft.copy(alpha = 0.65f),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "Admin Note: ${claim.adminRemarks}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = RaagDarkRed,
                                                    fontWeight = FontWeight.Medium,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
