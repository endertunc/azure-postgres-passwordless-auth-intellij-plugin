package com.github.endertunc.azurepgauth

import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.configurations.PathEnvironmentVariableUtil
import com.intellij.execution.process.CapturingProcessHandler
import com.intellij.ide.util.PropertiesComponent
import com.intellij.util.execution.ParametersListUtil

private const val AZ_PATH_KEY = "com.github.endertunc.azurepgauth.azPath"

var azPath: String
    get() = PropertiesComponent.getInstance().getValue(AZ_PATH_KEY, "")
    set(value) = PropertiesComponent.getInstance().setValue(AZ_PATH_KEY, value, "")

fun azOnPath(): String? = PathEnvironmentVariableUtil.findInPath("az")?.path

fun azCommand(extraArgs: String = ""): GeneralCommandLine {
    val az = azPath.ifBlank { azOnPath() ?: "az" }
    return GeneralCommandLine(
        az, "account", "get-access-token", "--resource-type", "oss-rdbms", "--query", "accessToken", "--output", "tsv",
    ).withParameters(ParametersListUtil.parse(extraArgs))
}

fun fetchToken(extraArgs: String = ""): String {
    val command = azCommand(extraArgs)
    val output = CapturingProcessHandler(command).runProcess(10_000)
    if (output.isTimeout) error("${command.commandLineString}\ndid not finish within 10 seconds.")
    if (output.exitCode != 0) error("${command.commandLineString}\nfailed (exit ${output.exitCode}):\n${output.stderr}")
    return output.stdout.trim()
}
