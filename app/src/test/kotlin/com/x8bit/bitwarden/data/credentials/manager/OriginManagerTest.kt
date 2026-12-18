package com.x8bit.bitwarden.data.credentials.manager

import android.content.pm.Signature
import android.util.Base64
import androidx.credentials.provider.CallingAppInfo
import com.bitwarden.core.data.util.asSuccess
import com.x8bit.bitwarden.data.credentials.model.ValidateOriginResult
import com.x8bit.bitwarden.data.credentials.repository.PrivilegedAppRepository
import com.x8bit.bitwarden.data.platform.manager.AssetManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.security.MessageDigest

class OriginManagerTest {

    private val mockAssetManager = mockk<AssetManager>()
    private val mockPrivilegedAppInfo = mockk<CallingAppInfo> {
        every { isOriginPopulated() } returns true
        every { packageName } returns DEFAULT_PACKAGE_NAME
        every { getOrigin(any()) } returns DEFAULT_ORIGIN
    }
    private val mockNonPrivilegedAppInfo = mockk<CallingAppInfo> {
        every { isOriginPopulated() } returns false
        every { packageName } returns DEFAULT_PACKAGE_NAME
        every { getOrigin(any()) } returns null
        every { signingInfo } returns mockk {
            every { apkContentsSigners } returns arrayOf(Signature(DEFAULT_APP_SIGNATURE))
            every { hasMultipleSigners() } returns false
        }
    }
    private val mockPrivilegedAppRepository = mockk<PrivilegedAppRepository>()
    private val mockMessageDigest = mockk<MessageDigest> {
        every { digest(any()) } returns DEFAULT_APP_SIGNATURE.toByteArray()
    }

    private val originManager = OriginManagerImpl(
        assetManager = mockAssetManager,
        privilegedAppRepository = mockPrivilegedAppRepository,
    )

    @BeforeEach
    fun setUp() {
        mockkStatic(
            MessageDigest::class,
            Base64::class,
        )
        every { MessageDigest.getInstance(any()) } returns mockMessageDigest
    }

    @AfterEach
    fun tearDown() {
        unmockkStatic(
            MessageDigest::class,
            Base64::class,
        )
    }

    @Suppress("MaxLineLength")
    @Test
    fun `validateOrigin should return Success when calling app is Privileged and is in Google allow list`() =
        runTest {
            coEvery {
                mockAssetManager.readAsset(GOOGLE_ALLOW_LIST_FILENAME)
            } returns DEFAULT_ALLOW_LIST.asSuccess()

            val result = originManager.validateOrigin(
                relyingPartyId = DEFAULT_ORIGIN,
                callingAppInfo = mockPrivilegedAppInfo,
            )
            coVerify(exactly = 1) {
                mockAssetManager.readAsset(GOOGLE_ALLOW_LIST_FILENAME)
            }
            assertEquals(
                ValidateOriginResult.Success("https://$DEFAULT_ORIGIN"),
                result,
            )
        }

    @Suppress("MaxLineLength")
    @Test
    fun `validateOrigin should return Success when calling app is Privileged and is in the Community allow list but not the Google allow list`() =
        runTest {
            coEvery {
                mockAssetManager.readAsset(GOOGLE_ALLOW_LIST_FILENAME)
            } returns FAIL_ALLOW_LIST.asSuccess()
            coEvery {
                mockAssetManager.readAsset(COMMUNITY_ALLOW_LIST_FILENAME)
            } returns DEFAULT_ALLOW_LIST.asSuccess()

            val result = originManager.validateOrigin(
                relyingPartyId = DEFAULT_ORIGIN,
                callingAppInfo = mockPrivilegedAppInfo,
            )
            coVerify(exactly = 1) {
                mockAssetManager.readAsset(GOOGLE_ALLOW_LIST_FILENAME)
                mockAssetManager.readAsset(COMMUNITY_ALLOW_LIST_FILENAME)
            }
            assertEquals(
                ValidateOriginResult.Success(DEFAULT_ORIGIN),
                result,
            )
        }

    @Suppress("MaxLineLength")
    @Test
    fun `validateOrigin should return Success when calling app is Privileged and is in the User Trust list`() =
        runTest {
            coEvery {
                mockAssetManager.readAsset(GOOGLE_ALLOW_LIST_FILENAME)
            } returns FAIL_ALLOW_LIST.asSuccess()
            coEvery {
                mockAssetManager.readAsset(COMMUNITY_ALLOW_LIST_FILENAME)
            } returns FAIL_ALLOW_LIST.asSuccess()
            coEvery {
                mockPrivilegedAppRepository.getUserTrustedAllowListJson()
            } returns DEFAULT_ALLOW_LIST

            val result = originManager.validateOrigin(
                relyingPartyId = DEFAULT_ORIGIN,
                callingAppInfo = mockPrivilegedAppInfo,
            )
            coVerify(exactly = 1) {
                mockAssetManager.readAsset(GOOGLE_ALLOW_LIST_FILENAME)
                mockAssetManager.readAsset(COMMUNITY_ALLOW_LIST_FILENAME)
                mockPrivilegedAppRepository.getUserTrustedAllowListJson()
            }
            assertEquals(
                ValidateOriginResult.Success("https://$DEFAULT_ORIGIN"),
                result,
            )
        }

    @Suppress("MaxLineLength")
    @Test
    fun `validateOrigin should return ApplicationNotFound when calling app is Privileged but not present in an allow list`() =
        runTest {
            coEvery {
                mockAssetManager.readAsset(GOOGLE_ALLOW_LIST_FILENAME)
            } returns FAIL_ALLOW_LIST.asSuccess()
            coEvery {
                mockAssetManager.readAsset(COMMUNITY_ALLOW_LIST_FILENAME)
            } returns FAIL_ALLOW_LIST.asSuccess()
            coEvery {
                mockPrivilegedAppRepository.getUserTrustedAllowListJson()
            } returns FAIL_ALLOW_LIST

            val result = originManager.validateOrigin(
                relyingPartyId = DEFAULT_ORIGIN,
                callingAppInfo = mockPrivilegedAppInfo,
            )

            coVerify(exactly = 1) {
                mockAssetManager.readAsset(GOOGLE_ALLOW_LIST_FILENAME)
                mockAssetManager.readAsset(COMMUNITY_ALLOW_LIST_FILENAME)
            }
            assertEquals(
                ValidateOriginResult.Error.PrivilegedAppNotAllowed,
                result,
            )
        }

    @Test
    fun `validateOrigin should return AssetLinkNotFound when calling app is NonPrivileged`() =
        runTest {
            val result = originManager.validateOrigin(
                relyingPartyId = DEFAULT_RELYING_PARTY_ID,
                callingAppInfo = mockNonPrivilegedAppInfo,
            )

            assertEquals(
                ValidateOriginResult.Error.AssetLinkNotFound,
                result,
            )
        }
}

private const val DEFAULT_PACKAGE_NAME = "com.x8bit.bitwarden"
private const val DEFAULT_APP_SIGNATURE = "0987654321ABCDEF"
private const val DEFAULT_ORIGIN = "bitwarden.com"
private const val DEFAULT_RELYING_PARTY_ID = "www.bitwarden.com"
private const val GOOGLE_ALLOW_LIST_FILENAME = "fido2_privileged_google.json"
private const val COMMUNITY_ALLOW_LIST_FILENAME = "fido2_privileged_community.json"
private const val DEFAULT_ALLOW_LIST = """
{
  "apps": [
    {
      "type": "android",
      "info": {
        "package_name": "com.x8bit.bitwarden",
        "signatures": [
          {
            "build": "release",
            "cert_fingerprint_sha256": "F0:FD:6C:5B:41:0F:25:CB:25:C3:B5:33:46:C8:97:2F:AE:30:F8:EE:74:11:DF:91:04:80:AD:6B:2D:60:DB:83"
          },
          {
            "build": "userdebug",
            "cert_fingerprint_sha256": "19:75:B2:F1:71:77:BC:89:A5:DF:F3:1F:9E:64:A6:CA:E2:81:A5:3D:C1:D1:D5:9B:1D:14:7F:E1:C8:2A:FA:00"
          }
        ]
      }
    }
  ]
}
"""
private const val FAIL_ALLOW_LIST = """
{
  "apps": [
    {
      "type": "android",
      "info": {
        "package_name": "com.not.bitwarden",
        "signatures": [
          {
            "build": "release",
            "cert_fingerprint_sha256": "FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF"
          },
          {
            "build": "userdebug",
            "cert_fingerprint_sha256": "FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF:FF"
          }
        ]
      }
    }
   ]
}
"""
