package com.bitwarden.data.repository.util

import com.bitwarden.data.datasource.disk.model.EnvironmentUrlDataJson
import com.bitwarden.data.repository.model.Environment
import java.net.URI

/**
 * Returns the base api URL, or an empty string if a self-hosted URL is not configured.
 */
val Environment.baseApiUrl: String
    get() = when (this) {
        is Environment.SelfHosted -> {
            this.environmentUrlData.api.sanitizeUrl
                ?: this.environmentUrlData.base.sanitizeUrl?.let { "$it/api" }
                ?: ""
        }
    }

/**
 * Returns the base events URL, or an empty string if a self-hosted URL is not configured.
 */
val Environment.baseEventsUrl: String
    get() = when (this) {
        is Environment.SelfHosted -> {
            this.environmentUrlData.events.sanitizeUrl
                ?: this.environmentUrlData.base.sanitizeUrl?.let { "$it/events" }
                ?: ""
        }
    }

/**
 * Returns the base identity URL, or an empty string if a self-hosted URL is not configured.
 */
val Environment.baseIdentityUrl: String
    get() = when (this) {
        is Environment.SelfHosted -> {
            this.environmentUrlData.identity.sanitizeUrl
                ?: this.environmentUrlData.base.sanitizeUrl?.let { "$it/identity" }
                ?: ""
        }
    }

/**
 * Returns the base web vault URL. This will check for a custom [EnvironmentUrlDataJson.webVault]
 * before falling back to the [EnvironmentUrlDataJson.base]. This can still return null if both are
 * null or blank.
 */
val Environment.baseWebVaultUrlOrNull: String?
    get() = when (this) {
        is Environment.SelfHosted -> {
            this.environmentUrlData.webVault.sanitizeUrl ?: this.environmentUrlData.base.sanitizeUrl
        }
    }

/**
 * Returns the base web vault URL, or an empty string if a self-hosted URL is not configured.
 *
 * See [baseWebVaultUrlOrNull] for more details.
 */
val Environment.baseWebVaultUrlOrDefault: String
    get() = this.baseWebVaultUrlOrNull.orEmpty()

/**
 * Returns the base web send URL, or an empty string if a self-hosted URL is not configured.
 */
val Environment.baseWebSendUrl: String
    get() = this.baseWebVaultUrlOrNull?.let { "$it/#/send/" }.orEmpty()

/**
 * Returns the base web vault import URL, or an empty string if a self-hosted URL is not configured.
 */
val Environment.toBaseWebVaultImportUrl: String
    get() = this.baseWebVaultUrlOrDefault.let { "$it/#/tools/import" }

/**
 * Returns a base icon URL, or an empty string if a self-hosted URL is not configured.
 */
val Environment.baseIconUrl: String
    get() = when (this) {
        is Environment.SelfHosted -> {
            this.environmentUrlData.icon.sanitizeUrl
                ?: this.environmentUrlData.base.sanitizeUrl?.let { "$it/icons" }
                ?: ""
        }
    }

/**
 * Returns a human-readable label for the environment based on the host of the custom base URL.
 *
 * @see selfHostedUrlOrNull
 */
val Environment.labelOrBaseUrlHost: String
    get() = when (this) {
        is Environment.SelfHosted -> {
            // Grab the domain
            // Ex: "https://www.abc.com/path-1/path-1" -> "www.abc.com"
            URI
                .create(this.environmentUrlData.selfHostedUrlOrNull.orEmpty())
                .host
                .orEmpty()
        }
    }

/**
 * Returns the first self-hosted environment URL from
 * [EnvironmentUrlDataJson.webVault], [EnvironmentUrlDataJson.base],
 * [EnvironmentUrlDataJson.api], and finally [EnvironmentUrlDataJson.identity]. Returns `null` if
 * all self-host environment URLs are null.
 */
private val EnvironmentUrlDataJson.selfHostedUrlOrNull: String?
    get() = this.webVault.sanitizeUrl
        ?: this.base.sanitizeUrl
        ?: this.api.sanitizeUrl
        ?: this.identity.sanitizeUrl

/**
 * A helper method to filter out blank urls and remove any trailing forward slashes.
 */
private val String?.sanitizeUrl: String?
    get() = this?.trimEnd('/').takeIf { !it.isNullOrBlank() }
