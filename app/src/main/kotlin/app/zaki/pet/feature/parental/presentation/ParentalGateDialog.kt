package app.zaki.pet.feature.parental.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import app.zaki.pet.R
import app.zaki.pet.core.designsystem.theme.ZakiSpacing
import app.zaki.pet.feature.parental.domain.MathChallengeGenerator

private const val MAX_ANSWER_LENGTH = 4

@Composable
fun ParentalGateDialog(
    onSuccess: () -> Unit,
    onDismiss: () -> Unit,
    generator: MathChallengeGenerator = remember { MathChallengeGenerator() }
) {
    var challenge by remember { mutableStateOf(generator.nextChallenge()) }
    var answer by rememberSaveable { mutableStateOf("") }
    var showError by rememberSaveable { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val expressionText = stringResource(R.string.parental_gate_expression, challenge.expression)
    val expressionDescription = stringResource(R.string.parental_gate_expression_cd, challenge.expression)

    val submit: () -> Unit = {
        if (challenge.matches(answer)) {
            keyboardController?.hide()
            onSuccess()
        } else {
            showError = true
            answer = ""
            challenge = generator.nextChallenge()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null
            )
        },
        title = {
            Text(
                text = stringResource(R.string.parental_gate_title),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(ZakiSpacing.md)) {
                Text(
                    text = stringResource(R.string.parental_gate_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = expressionText,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = ZakiSpacing.md, horizontal = ZakiSpacing.sm)
                                .semantics { contentDescription = expressionDescription }
                        )
                    }
                }
                OutlinedTextField(
                    value = answer,
                    onValueChange = { value ->
                        if (value.length <= MAX_ANSWER_LENGTH && value.all { character -> character.isDigit() }) {
                            answer = value
                            if (showError) showError = false
                        }
                    },
                    label = { Text(text = stringResource(R.string.parental_gate_answer_label)) },
                    singleLine = true,
                    isError = showError,
                    supportingText = if (showError) {
                        {
                            Text(
                                text = stringResource(R.string.parental_gate_error),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = submit,
                enabled = answer.isNotBlank()
            ) {
                Text(text = stringResource(R.string.parental_gate_continue))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.parental_gate_cancel))
            }
        }
    )

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}
