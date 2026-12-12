package com.github.endertunc.azurepgauth.settings

import com.github.endertunc.azurepgauth.azCommand
import com.github.endertunc.azurepgauth.azOnPath
import com.github.endertunc.azurepgauth.azPath
import com.github.endertunc.azurepgauth.fetchToken
import com.intellij.openapi.ide.CopyPasteManager
import com.intellij.openapi.options.BoundConfigurable
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.ui.DialogBuilder
import com.intellij.openapi.ui.DialogPanel
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.util.ThrowableComputable
import com.intellij.ui.dsl.builder.Align
import com.intellij.ui.dsl.builder.bindText
import com.intellij.ui.dsl.builder.columns
import com.intellij.ui.dsl.builder.panel
import com.intellij.ui.dsl.builder.rows
import com.intellij.ui.dsl.builder.text
import java.awt.datatransfer.StringSelection

private const val TITLE = "Azure Entra PostgreSQL Passwordless Auth"

class AzureEntraConfigurable : BoundConfigurable(TITLE) {

    override fun createPanel(): DialogPanel = panel {
        row("Azure CLI path:") {
            textField().bindText(::azPath).columns(40).comment(
                azOnPath()?.let { "Leave blank to use az from PATH ($it)." } ?: "az was not found on PATH, so enter its full path.",
            )
        }
        row {
            button("Test token fetch") { testTokenFetch() }
        }
    }

    private fun testTokenFetch() {
        // fetchToken reads the saved path, so save what is on screen first.
        apply()
        runCatching {
            ProgressManager.getInstance().runProcessWithProgressSynchronously(
                ThrowableComputable<String, Exception> { fetchToken() }, "Fetching Azure token", false, null,
            )
        }
            .onSuccess { showToken(it) }
            .onFailure { Messages.showErrorDialog(it.message ?: it.toString(), TITLE) }
    }

    private fun showToken(token: String) {
        val content = panel {
            row("Command:") { text(azCommand().commandLineString) }
            row {
                textArea().text(token).rows(10).align(Align.FILL)
                    .applyToComponent { isEditable = false; lineWrap = true }
            }
            row {
                button("Copy token") { CopyPasteManager.getInstance().setContents(StringSelection(token)) }
            }
        }
        DialogBuilder().title(TITLE).centerPanel(content).show()
    }
}
