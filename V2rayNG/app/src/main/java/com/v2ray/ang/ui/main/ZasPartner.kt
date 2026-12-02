package com.v2ray.ang.ui.main

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val ZAS_PARTNER_PHONE = "22677200109"

@Composable
fun ZasPartnerButton() {
    var open by remember { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFE0A800))
            .clickable { open = true }
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "🤝 Devenir Partenaire",
            color = Color.Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
    if (open) ZasPartnerDialog(onClose = { open = false })
}

@Composable
private fun PartnerRow(label: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF2A2A31))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(label, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ZasPartnerDialog(onClose: () -> Unit) {
    val context = LocalContext.current
    var page by remember { mutableStateOf(0) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    val fieldStyle = TextStyle(color = Color.White, fontSize = 16.sp)

    val title = when (page) {
        0 -> "Devenir Partenaire"
        1 -> "Conditions"
        2 -> "Avantages"
        else -> "Envoyer ma candidature"
    }

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Color(0xFF1C1C21),
        title = { Text(title, color = Color.White) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                when (page) {
                    0 -> {
                        PartnerRow("1. Conditions") { page = 1 }
                        PartnerRow("2. Avantages") { page = 2 }
                        PartnerRow("3. Envoyer ma candidature") { page = 3 }
                    }
                    1 -> Text(
                        "• Avoir déjà souscrit à un abonnement\n\n" +
                            "• Comprendre comment changer les IP\n\n" +
                            "• Être capable d'expliquer et de guider un client",
                        color = Color.White, fontSize = 16.sp
                    )
                    2 -> Text(
                        "• Connexion illimitée\n\n" +
                            "• 50 % sur l'achat du client\n\n" +
                            "• Formation",
                        color = Color.White, fontSize = 16.sp
                    )
                    else -> {
                        OutlinedTextField(
                            value = name, onValueChange = { name = it },
                            label = { Text("Nom") }, textStyle = fieldStyle,
                            singleLine = true, modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = phone, onValueChange = { phone = it },
                            label = { Text("Numéro") }, textStyle = fieldStyle,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = msg, onValueChange = { msg = it },
                            label = { Text("Message (motivation)") }, textStyle = fieldStyle,
                            minLines = 3, modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (page == 3) {
                TextButton(onClick = {
                    if (name.isBlank() || phone.isBlank()) {
                        Toast.makeText(context, "Remplissez le nom et le numéro", Toast.LENGTH_SHORT).show()
                    } else {
                        val text = "Candidature Partenaire ZAS VPN\n" +
                            "Nom : ${name.trim()}\n" +
                            "Numéro : ${phone.trim()}\n" +
                            "Motivation : ${msg.trim()}"
                        val url = "https://wa.me/$ZAS_PARTNER_PHONE?text=" + Uri.encode(text)
                        try {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                            onClose()
                        } catch (e: Exception) {
                            Toast.makeText(context, "WhatsApp introuvable", Toast.LENGTH_SHORT).show()
                        }
                    }
                }) { Text("Envoyer") }
            }
        },
        dismissButton = {
            TextButton(onClick = { if (page == 0) onClose() else page = 0 }) {
                Text(if (page == 0) "Fermer" else "Retour")
            }
        }
    )
}
