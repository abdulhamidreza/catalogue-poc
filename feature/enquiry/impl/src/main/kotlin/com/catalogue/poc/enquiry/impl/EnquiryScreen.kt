package com.catalogue.poc.enquiry.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.catalogue.poc.design.ActionButton
import com.catalogue.poc.design.ActionGreen
import com.catalogue.poc.design.BrandNavy
import com.catalogue.poc.design.CatalogueTheme
import com.catalogue.poc.design.CatalogueTopBar
import com.catalogue.poc.design.InkMuted
import com.catalogue.poc.design.NavyTint
import com.catalogue.poc.design.readableWidth
import com.catalogue.poc.enquiry.api.EnquiryField
import com.catalogue.poc.enquiry.api.THANK_YOU

@Composable
fun EnquiryScreen(
    onBack: () -> Unit,
    onContinueShopping: () -> Unit,
    viewModel: EnquiryViewModel = hiltViewModel(),
) {
    EnquiryForm(
        productTitle = viewModel.productTitle,
        name = viewModel.name,
        email = viewModel.email,
        message = viewModel.message,
        fieldErrors = viewModel.fieldErrors,
        error = viewModel.error,
        submitting = viewModel.submitting,
        thankYou = viewModel.thankYou,
        onName = viewModel::onName,
        onEmail = viewModel::onEmail,
        onMessage = viewModel::onMessage,
        onSubmit = viewModel::submit,
        onBack = onBack,
        onContinueShopping = onContinueShopping,
    )
}

@Composable
fun EnquiryForm(
    productTitle: String,
    name: String,
    email: String,
    message: String,
    fieldErrors: Map<EnquiryField, String>,
    error: String?,
    submitting: Boolean,
    thankYou: String?,
    onName: (String) -> Unit,
    onEmail: (String) -> Unit,
    onMessage: (String) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
    onContinueShopping: () -> Unit,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    Column(modifier = Modifier.fillMaxSize()) {
        CatalogueTopBar(title = stringResource(R.string.enquiry_title), onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .readableWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (thankYou != null) {
                ThankYou(thankYou, email, onBack, onContinueShopping)
            } else {
                if (productTitle.isNotBlank()) ProductContext(productTitle)
                Text(stringResource(R.string.enquiry_intro), color = InkMuted)
                FormField(
                    value = name,
                    onValueChange = onName,
                    label = stringResource(R.string.enquiry_name),
                    error = fieldErrors[EnquiryField.Name],
                    keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                    tag = "enquiry_name",
                )
                FormField(
                    value = email,
                    onValueChange = onEmail,
                    label = stringResource(R.string.enquiry_email),
                    error = fieldErrors[EnquiryField.Email],
                    keyboard = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                    tag = "enquiry_email",
                )
                FormField(
                    value = message,
                    onValueChange = onMessage,
                    label = stringResource(R.string.enquiry_message),
                    error = fieldErrors[EnquiryField.Message],
                    keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    tag = "enquiry_message",
                    multiLine = true,
                )
                if (error != null) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
                ActionButton(
                    text = stringResource(if (submitting) R.string.enquiry_sending else R.string.enquiry_submit),
                    onClick = {
                        keyboard?.hide()
                        onSubmit()
                    },
                    enabled = !submitting,
                    modifier = Modifier.fillMaxWidth().testTag("enquiry_submit"),
                )
            }
        }
    }
}

@Composable
private fun ProductContext(title: String) {
    Surface(color = NavyTint, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(stringResource(R.string.enquiry_about), style = MaterialTheme.typography.labelMedium, color = InkMuted)
            Text(title, style = MaterialTheme.typography.titleMedium, color = BrandNavy)
        }
    }
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    keyboard: KeyboardOptions,
    tag: String,
    multiLine: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        keyboardOptions = keyboard,
        singleLine = !multiLine,
        minLines = if (multiLine) 4 else 1,
        modifier = Modifier.fillMaxWidth().testTag(tag),
    )
}

@Composable
private fun ThankYou(thankYou: String, email: String, onBack: () -> Unit, onContinueShopping: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ActionGreen, modifier = Modifier.size(64.dp))
        Text(
            text = thankYou,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics {
                heading()
                liveRegion = LiveRegionMode.Polite
            },
        )
        Text(
            text = stringResource(R.string.enquiry_sent_body, email.trim()),
            color = InkMuted,
            textAlign = TextAlign.Center,
        )
        ActionButton(
            text = stringResource(R.string.enquiry_continue),
            onClick = onContinueShopping,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag("enquiry_continue"),
        )
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("enquiry_back"),
        ) {
            Text(stringResource(R.string.enquiry_back_to_product), color = BrandNavy)
        }
    }
}

@Preview(showBackground = true, name = "Enquiry form")
@Composable
private fun EnquiryFormPreview() {
    CatalogueTheme {
        EnquiryForm("Mens Cotton Jacket", "", "", "", emptyMap(), null, false, null, {}, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, name = "Enquiry errors")
@Composable
private fun EnquiryErrorPreview() {
    CatalogueTheme {
        EnquiryForm(
            productTitle = "Mens Cotton Jacket",
            name = "",
            email = "nope",
            message = "Hello",
            fieldErrors = mapOf(EnquiryField.Name to "Enter your name.", EnquiryField.Email to "Enter a valid email."),
            error = "We couldn't send your enquiry. Check your connection and try again.",
            submitting = false,
            thankYou = null,
            onName = {},
            onEmail = {},
            onMessage = {},
            onSubmit = {},
            onBack = {},
            onContinueShopping = {},
        )
    }
}

@Preview(showBackground = true, name = "Enquiry thank you")
@Composable
private fun EnquiryThanksPreview() {
    CatalogueTheme {
        EnquiryForm("Mens Cotton Jacket", "Ada", "ada@example.com", "Hello", emptyMap(), null, false, THANK_YOU, {}, {}, {}, {}, {}, {})
    }
}
