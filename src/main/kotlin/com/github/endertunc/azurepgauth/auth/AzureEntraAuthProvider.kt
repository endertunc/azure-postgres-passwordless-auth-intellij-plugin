package com.github.endertunc.azurepgauth.auth

import com.github.endertunc.azurepgauth.fetchToken
import com.intellij.database.dataSource.DatabaseAuthParameterBuilderHelper
import com.intellij.database.dataSource.DatabaseAuthProvider
import com.intellij.database.dataSource.DatabaseAuthProvider.ApplicabilityLevel
import com.intellij.database.dataSource.DatabaseAuthProviderParam
import com.intellij.database.dataSource.DatabaseConnectionConfig
import com.intellij.database.dataSource.DatabaseConnectionInterceptor.ProtoConnection
import com.intellij.database.dataSource.DatabaseConnectionPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val EXTRA_ARGS = "az.entra.extraArgs"

@Suppress("UnstableApiUsage")
class AzureEntraAuthProvider : DatabaseAuthProvider {

    override fun getId(): String = "az-entra-pg"

    override fun getDisplayName(): String = "Azure Entra (az CLI)"

    override fun getApplicability(point: DatabaseConnectionPoint, level: ApplicabilityLevel): ApplicabilityLevel.Result =
        if (point.dbms.isPostgres) ApplicabilityLevel.Result.APPLICABLE else ApplicabilityLevel.Result.NOT_APPLICABLE

    override fun getAuthParams(config: DatabaseConnectionConfig): List<DatabaseAuthProviderParam<*>> =
        DatabaseAuthProviderParam.buildParams {
            userParam()
            textParam(EXTRA_ARGS, "Extra az arguments:", serializer = DatabaseAuthParameterBuilderHelper.additionalPropertySerializer(EXTRA_ARGS))
        }

    override suspend fun interceptConnection(proto: ProtoConnection, silent: Boolean): Boolean {
        val user = proto.connectionPoint.dataSource.username
        // Without a user the JDBC driver falls back to the OS user name.
        if (user.isNullOrBlank()) error("Enter the Postgres role or group to connect as in the User field.")
        val extraArgs = proto.connectionPoint.getAdditionalProperty(EXTRA_ARGS).orEmpty()
        proto.connectionProperties["user"] = user
        proto.connectionProperties["password"] = withContext(Dispatchers.IO) { fetchToken(extraArgs) }
        return true
    }
}
