package com.example.ela.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ela.ui.theme.ElaTheme

@Composable
fun InputComponent(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    trailingIconDescription: String? = null,
    onTrailingIconClick: () -> Unit = {},
    readOnly: Boolean = false,
    isError: Boolean = false,
    errorMessage: String? = null,
    supportingText: String? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    testTag: String? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag != null) androidx.compose.ui.Modifier.testTag(testTag) else Modifier),
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            leadingIcon = leadingIcon?.let {
                { Icon(imageVector = it, contentDescription = null) }
            },
            isError = isError,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            ),
            supportingText = {
                if (supportingText != null) {
                    Text(supportingText)
                }
            },
            readOnly = readOnly,
            trailingIcon = trailingIcon?.let {
                {
                    IconButton (onClick = onTrailingIconClick) {
                        Icon(trailingIcon, contentDescription = trailingIconDescription)
                    }
                }
            }
        )
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "Estados do Input")
@Composable
fun InputPreview() {
    ElaTheme {
        Column (Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            InputComponent(
                value = "",
                onValueChange = {},
                label = "E-mail",
                placeholder = "exemplo@email.com",
                leadingIcon = androidx.compose.material.icons.Icons.Default.Email
            )
            InputComponent(
                value = "Senha incorreta",
                onValueChange = {},
                label = "Senha",
                isError = true,
                errorMessage = "A senha deve ter 6 caracteres"
            )
        }
    }
}
@Preview(
    showBackground = false, name = "Estados do Input",
    backgroundColor = 0xFF000000, showSystemUi = true
)
@Composable
fun InputPreviewDark() {
    ElaTheme(
        darkTheme = true
    ) {
        Column (Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            InputComponent(
                value = "",
                onValueChange = {},
                label = "E-mail",
                placeholder = "exemplo@email.com",
                leadingIcon = androidx.compose.material.icons.Icons.Default.Email
            )
            InputComponent(
                value = "Senha incorreta",
                onValueChange = {},
                label = "Senha",
                isError = true,
                errorMessage = "A senha deve ter 6 caracteres"
            )
        }
    }
}