package com.catalogue.poc.enquiry.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.catalogue.poc.design.CatalogueTheme
import com.catalogue.poc.design.ScreenTitle
import com.catalogue.poc.enquiry.api.THANK_YOU

@Composable
fun EnquiryScreen(viewModel: EnquiryViewModel = hiltViewModel()) {
    EnquiryForm(
        name = viewModel.name,
        email = viewModel.email,
        message = viewModel.message,
        error = viewModel.error,
        submitting = viewModel.submitting,
        thankYou = viewModel.thankYou,
        onName = viewModel::onName,
        onEmail = viewModel::onEmail,
        onMessage = viewModel::onMessage,
        onSubmit = viewModel::submit,
    )
}

@Composable
fun EnquiryForm(
    name: String,
    email: String,
    message: String,
    error: String?,
    submitting: Boolean,
    thankYou: String?,
    onName: (String) -> Unit,
    onEmail: (String) -> Unit,
    onMessage: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenTitle("Enquire")
        if (thankYou != null) {
            Text(text = thankYou, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            return
        }
        OutlinedTextField(value = name, onValueChange = onName, label = { Text("Name") }, modifier = Modifier.fillMaxWidth().testTag("enquiry_name"))
        OutlinedTextField(value = email, onValueChange = onEmail, label = { Text("Email") }, modifier = Modifier.fillMaxWidth().testTag("enquiry_email"))
        OutlinedTextField(value = message, onValueChange = onMessage, label = { Text("Message") }, modifier = Modifier.fillMaxWidth().testTag("enquiry_message"))
        if (error != null) {
            Text(text = error, color = MaterialTheme.colorScheme.error)
        }
        Button(onClick = onSubmit, enabled = !submitting, modifier = Modifier.testTag("enquiry_submit")) {
            Text(if (submitting) "Sending" else "Submit")
        }
    }
}

@Preview(showBackground = true, name = "Enquiry form")
@Composable
private fun EnquiryFormPreview() {
    CatalogueTheme {
        EnquiryForm("", "", "", null, false, null, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, name = "Enquiry error")
@Composable
private fun EnquiryErrorPreview() {
    CatalogueTheme {
        EnquiryForm("Ada", "nope", "Hello", "Enter a valid email.", false, null, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, name = "Enquiry thank you")
@Composable
private fun EnquiryThanksPreview() {
    CatalogueTheme {
        EnquiryForm("Ada", "ada@example.com", "Hello", null, false, THANK_YOU, {}, {}, {}, {})
    }
}
