package com.otusfoss.core.jmap.login

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.ProviderInfo
import android.content.pm.Signature
import android.content.pm.SigningInfo
import android.os.Bundle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowApplicationPackageManager
import org.robolectric.shadows.ShadowContentResolver
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull

private const val MAIL = "com.otusfoss.mail.dev"
private const val CALENDAR = "com.otusfoss.calendar.dev"
private const val OUR_KEY = "aa"
private const val OTHER_KEY = "bb"

/** Mail offers its logins, and Calendar reads them. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], manifest = Config.NONE)
class LoginProviderTest {
    private val application: Application = RuntimeEnvironment.getApplication()
    private val login = JmapLogin("a", "https://example.org/session", "ada", "Ada", setOf("https://api.example.org"))
    private val token = login.copy(id = "t", method = AuthMethod.Bearer)
    private val saved =
        InMemoryLoginStore().apply {
            save(login, "secret of a")
            save(token, "secret of t")
        }
    private val offers get() = AppLoginOffers(app(CALENDAR), OtusApp.Mail)

    @Before
    fun installBoth() {
        install(MAIL)
        install(CALENDAR)
    }

    @Test
    fun aPartnerIsTheBuildOfTheSameChannel() {
        assertEquals("com.otusfoss.mail", OtusApp.Mail.packageBeside("com.otusfoss.calendar"))
        assertEquals(MAIL, OtusApp.Mail.packageBeside(CALENDAR))
        assertEquals("com.otusfoss.calendar.nightly", OtusApp.Calendar.packageBeside("com.otusfoss.mail.nightly"))
    }

    @Test
    fun theListHoldsNoPasswordAndOnlyLoginsThatHaveOne() {
        val provider = mail(saved)
        val list = provider.call("logins", null, null)?.getString("logins").orEmpty()
        assertFalse("secret" in list)
        assertEquals("secret of a", provider.call("password", "a", null)?.getString("password"))
        assertNull(provider.call("password", "t", null))
        assertNull(provider.call("password", "gone", null))
    }

    @Test
    fun tokensSavedBetweenTheCheckAndTheReadAreNotHandedOver() {
        val signingIn =
            object : LoginStore by saved {
                override fun secret(id: String): LoginSecret {
                    saved.save(login.copy(method = AuthMethod.OAuth), "tokens")
                    return saved.secret(id)
                }
            }
        assertNull(mail(signingIn).call("password", "a", null))
    }

    @Test
    @Config(shadows = [RotatedKeyPackageManager::class])
    fun calendarWithoutTheCurrentCertificateIsTurnedAway() {
        install(CALENDAR, OTHER_KEY)
        assertTurnsAway(mail(saved))
    }

    @Test
    fun onlyCalendarOfTheSameChannelIsLetIn() {
        listOf("com.otusfoss.calendar", "com.otusfoss.calendar.nightly", "com.example.app", null).forEach { caller ->
            assertTurnsAway(mail(saved, caller))
        }
    }

    @Test
    fun calendarWithAnotherKeyIsTurnedAway() {
        install(CALENDAR, OTHER_KEY)
        assertTurnsAway(mail(saved))
    }

    @Test
    fun offersReachCalendar() =
        runTest {
            announce(mail(saved))
            assertEquals(listOf(login), offers.logins())
            assertEquals("secret of a", offers.password("a"))
            assertEquals("picture of a", offers.picture("a")?.decodeToString())
            assertNull(offers.picture("t"))
        }

    @Test
    fun mailThatIsMissingOrHasNothingToOfferGivesNoLogins() =
        runTest {
            assertEquals(emptyList(), offers.logins())
            announce(mail(LockedLogins))
            assertEquals(emptyList(), offers.logins())
            assertNull(offers.password("a"))
        }

    @Test
    fun mailWithAnotherKeyIsNotAsked() =
        runTest {
            install(MAIL, OTHER_KEY)
            announce(TestProvider(saved, checked = false))
            assertEquals(emptyList(), offers.logins())
            assertNull(offers.password("a"))
        }

    private fun assertTurnsAway(provider: LoginProvider) {
        assertFailsWith<SecurityException> { provider.call("logins", null, null) }
        assertFailsWith<SecurityException> { provider.call("password", "a", null) }
        assertFailsWith<SecurityException> { provider.call("picture", "a", null) }
    }

    /** Mail's provider, asked by [caller]. */
    private fun mail(
        logins: LoginStore,
        caller: String? = CALENDAR,
    ) = TestProvider(logins).apply {
        attachInfo(app(MAIL), ProviderInfo().apply { authority = "$MAIL.logins" })
        shadowOf(this).setCallingPackage(caller)
    }

    private fun announce(provider: LoginProvider) {
        val info =
            ProviderInfo().apply {
                authority = "$MAIL.logins"
                packageName = MAIL
                name = "Logins"
            }
        shadowOf(application.packageManager).apply {
            addProviderIfNotPresent(ComponentName(MAIL, "Logins"))
            addOrUpdateProvider(info)
        }
        ShadowContentResolver.registerProviderInternal("$MAIL.logins", provider)
    }

    private fun install(
        name: String,
        key: String = OUR_KEY,
    ) = shadowOf(application.packageManager).installPackage(
        PackageInfo().apply {
            packageName = name
            signingInfo = SigningInfo()
            shadowOf(signingInfo).setSignatures(arrayOf(Signature(key)))
        },
    )

    /** The test's process as the app with the id [name]. */
    private fun app(name: String): Context =
        object : ContextWrapper(application) {
            override fun getPackageName() = name

            override fun getApplicationContext() = this
        }

    private class TestProvider(
        override val logins: LoginStore,
        private val checked: Boolean = true,
    ) : LoginProvider() {
        override val reader = OtusApp.Calendar

        override suspend fun picture(login: JmapLogin) = "picture of ${login.id}".encodeToByteArray()

        override fun call(
            method: String,
            arg: String?,
            extras: Bundle?,
        ) = if (checked) super.call(method, arg, extras) else error("A stranger must not be asked.")
    }

    private object LockedLogins : LoginStore by InMemoryLoginStore() {
        override fun logins(): List<JmapLogin> = throw LoginStoreException("locked")
    }
}

/**
 * As Android 9 and later answer after a key rotation, where an app signed with the retired key still
 * matches. Robolectric compares the current certificates only.
 */
@Implements(className = "android.app.ApplicationPackageManager", isInAndroidSdk = false)
class RotatedKeyPackageManager : ShadowApplicationPackageManager() {
    @Implementation
    override fun checkSignatures(
        packageName1: String,
        packageName2: String,
    ) = PackageManager.SIGNATURE_MATCH
}
