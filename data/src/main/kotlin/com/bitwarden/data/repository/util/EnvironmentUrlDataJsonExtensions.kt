package com.bitwarden.data.repository.util

import com.bitwarden.data.datasource.disk.model.EnvironmentUrlDataJson
import com.bitwarden.data.repository.model.Environment
import java.net.URI

/**
 * The host domains owned by Bitwarden that represent hosted (non self-hosted) environments.
 */
private val BITWARDEN_HOSTED_HOSTS: List<String> = listOf(
    "bitwarden.com",
    "bitwarden.eu",
    "bitwarden-gov.com",
)

/**
 * Determines if the given base URL points to a Bitwarden-hosted environment. Self-hosted
 * environments that happen to share a Bitwarden subdomain are treated as hosted to ensure the app
 * never connects to an unconfigured Bitwarden server.
 */
private fun String.isBitwardenHosted(): Boolean {
    val host = runCatching { URI.create(this).host }.getOrNull() ?: return false
    return BITWARDEN_HOSTED_HOSTS.any { host == it || host.endsWith(".$it") }
}

/**
 * Converts a raw [EnvironmentUrlDataJson] to an externally-consumable [Environment].
 *
 * Only self-hosted environments are supported. Any Bitwarden-hosted URL is sanitized to an empty
 * base URL so the app never connects to an official Bitwarden server.
 */
fun EnvironmentUrlDataJson.toEnvironmentUrls(): Environment {
    val isBitwardenHosted = this.base.isBitwardenHosted()
    return if (isBitwardenHosted) {
        Environment.SelfHosted(environmentUrlData = EnvironmentUrlDataJson(base = ""))
    } else {
        Environment.SelfHosted(environmentUrlData = this)
    }
}

/**
 * Converts a nullable [EnvironmentUrlDataJson] to an [Environment], where `null` values default to
 * an empty self-hosted environment.
 */
fun EnvironmentUrlDataJson?.toEnvironmentUrlsOrDefault(): Environment =
    this?.toEnvironmentUrls() ?: Environment.SelfHosted(EnvironmentUrlDataJson(base = ""))
