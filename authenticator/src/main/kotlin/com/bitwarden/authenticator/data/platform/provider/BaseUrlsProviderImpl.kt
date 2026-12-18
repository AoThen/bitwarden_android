package com.bitwarden.authenticator.data.platform.provider

import com.bitwarden.annotation.OmitFromCoverage
import com.bitwarden.network.interceptor.BaseUrlsProvider

/**
 * Default implementation of [BaseUrlsProvider].
 *
 * Only self-hosted environments are supported. The Authenticator app has no server configuration
 * UI, so a non-resolvable placeholder is returned to ensure the app never connects to an official
 * Bitwarden server and does not crash on initialization. A self-hosted URL must be provided by a
 * future configuration flow before the app can connect to a server.
 */
@OmitFromCoverage
object BaseUrlsProviderImpl : BaseUrlsProvider {
    override fun getBaseApiUrl(): String = UNCONFIGURED_URL
    override fun getBaseIdentityUrl(): String = UNCONFIGURED_URL
    override fun getBaseEventsUrl(): String = UNCONFIGURED_URL
    override fun getBaseFillAssistUrl(): String? = null
}

private const val UNCONFIGURED_URL: String = "https://self-hosted.invalid"
