package com.x8bit.bitwarden.data.platform.provider

import com.bitwarden.data.repository.util.baseApiUrl
import com.bitwarden.data.repository.util.baseEventsUrl
import com.bitwarden.data.repository.util.baseIdentityUrl
import com.bitwarden.data.repository.util.toEnvironmentUrlsOrDefault
import com.bitwarden.network.interceptor.BaseUrlsProvider
import com.x8bit.bitwarden.data.platform.datasource.disk.EnvironmentDiskSource

/**
 * The default implementation of [BaseUrlsProvider].
 */
class BaseUrlsProviderImpl(
    private val environmentDiskSource: EnvironmentDiskSource,
) : BaseUrlsProvider {

    override fun getBaseApiUrl(): String = environmentDiskSource
        .preAuthEnvironmentUrlData
        .toEnvironmentUrlsOrDefault()
        .baseApiUrl
        .orUnconfigured()

    override fun getBaseIdentityUrl(): String = environmentDiskSource
        .preAuthEnvironmentUrlData
        .toEnvironmentUrlsOrDefault()
        .baseIdentityUrl
        .orUnconfigured()

    override fun getBaseEventsUrl(): String = environmentDiskSource
        .preAuthEnvironmentUrlData
        .toEnvironmentUrlsOrDefault()
        .baseEventsUrl
        .orUnconfigured()

    override fun getBaseFillAssistUrl(): String? = environmentDiskSource.fillAssistRulesUrl
}

/**
 * Returns [this] when not blank, otherwise a non-resolvable placeholder that is never connected to
 * an official Bitwarden server. This prevents the SDK/network layer from crashing on an empty base
 * URL before a self-hosted server has been configured.
 */
private fun String.orUnconfigured(): String = if (this.isBlank()) UNCONFIGURED_URL else this

private const val UNCONFIGURED_URL: String = "https://self-hosted.invalid"
