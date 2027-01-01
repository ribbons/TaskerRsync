/*
 * Copyright © 2021-2027 Matt Robinson
 *
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.nerdoftheherd.tasker.rsync

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.joaomgcd.taskerpluginlibrary.input.TaskerInput
import com.joaomgcd.taskerpluginlibrary.runner.TaskerPluginResultErrorWithOutput
import com.joaomgcd.taskerpluginlibrary.runner.TaskerPluginResultSucess
import com.nerdoftheherd.tasker.rsync.output.PublicKeyOutput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class PublicKeyRunnerTest {
    @Test
    fun noPrivateKey() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val keyFile = File(context.filesDir, "id_dropbear")
        keyFile.delete()

        val output = PublicKeyRunner().run(context, TaskerInput(Unit))
        assertFalse(output.success)

        val error = output as TaskerPluginResultErrorWithOutput<PublicKeyOutput>
        assertEquals(context.getString(R.string.no_private_key), error.message)
    }

    @Test
    fun errorFromFailure() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        with(File(context.filesDir, "id_dropbear")) {
            delete()
            createNewFile()
        }

        val output = PublicKeyRunner().run(context, TaskerInput(Unit))
        assertFalse(output.success)

        val error = output as TaskerPluginResultErrorWithOutput<PublicKeyOutput>
        assertEquals("Exited: Bad buf_getptr\n", error.message)
    }

    @Test
    fun pubkeyFromPrivateEd25519() {
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val context = ApplicationProvider.getApplicationContext<Context>()

        File(context.filesDir, "id_dropbear").outputStream().use { fileOut ->
            assets.open("private_key_ed25519").copyTo(fileOut)
        }

        val result = PublicKeyRunner().run(context, TaskerInput(Unit))
        assertTrue(result.success)

        val output = result as TaskerPluginResultSucess<PublicKeyOutput>
        assertEquals(
            "ssh-ed25519 AAAAC3NzaC1lZDI1NTE5AAAAIIhSZ6CSqV74qSOMgd3dZOGufal" +
                "53zMe1CVTEpdyXrMY rsync-for-tasker@android",
            output.regular?.pubkey,
        )
    }

    @Test
    fun pubkeyFromPrivateEcdsa384() {
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val context = ApplicationProvider.getApplicationContext<Context>()

        File(context.filesDir, "id_dropbear").outputStream().use { fileOut ->
            assets.open("private_key_ecdsa_384").copyTo(fileOut)
        }

        val result = PublicKeyRunner().run(context, TaskerInput(Unit))
        assertTrue(result.success)

        val output = result as TaskerPluginResultSucess<PublicKeyOutput>
        assertEquals(
            "ecdsa-sha2-nistp384 AAAAE2VjZHNhLXNoYTItbmlzdHAzODQAAAAIbmlzdHA" +
                "zODQAAABhBAnQ581VZSQu5goIj820jEGzx3ECphlrrYKqeE15w23tYlMpBg" +
                "UGhRN/MBfdq+Xof9IwIRLRRklb3XoxELy8MlRTdOhIulmK94HiTGgmBqg04" +
                "eNP3+/o9bw3+koVeQDilg== rsync-for-tasker@android",
            output.regular?.pubkey,
        )
    }

    @Test
    fun pubkeyFromPrivateEcdsa521() {
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val context = ApplicationProvider.getApplicationContext<Context>()

        File(context.filesDir, "id_dropbear").outputStream().use { fileOut ->
            assets.open("private_key_ecdsa_521").copyTo(fileOut)
        }

        val result = PublicKeyRunner().run(context, TaskerInput(Unit))
        assertTrue(result.success)

        val output = result as TaskerPluginResultSucess<PublicKeyOutput>
        assertEquals(
            "ecdsa-sha2-nistp521 AAAAE2VjZHNhLXNoYTItbmlzdHA1MjEAAAAIbmlzdHA" +
                "1MjEAAACFBABch5kdHlhGowKwhg4CQ6GjpAaiw5gUKB0f1ivKOvxRbGHmXs" +
                "kjiXEfb5vBYmxBku1wPo7RwXEXOu+KXLVUE5pEEgChqnnkys/dXJ9XNQAax" +
                "+30XDJFeCD7brpJPIEm3FDEk+zh+f7ZHInLH3yEtKZ4T58r4leAnFKtCI2v" +
                "nmLaUyUBqw== rsync-for-tasker@android",
            output.regular?.pubkey,
        )
    }

    @Test
    fun pubkeyFromPrivateRsa2048() {
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val context = ApplicationProvider.getApplicationContext<Context>()

        File(context.filesDir, "id_dropbear").outputStream().use { fileOut ->
            assets.open("private_key_rsa_2048").copyTo(fileOut)
        }

        val result = PublicKeyRunner().run(context, TaskerInput(Unit))
        assertTrue(result.success)

        val output = result as TaskerPluginResultSucess<PublicKeyOutput>
        assertEquals(
            "ssh-rsa AAAAB3NzaC1yc2EAAAADAQABAAABAQCCnoShmnzfV7/RTRhyyxj4pOi" +
                "xDdvccObvlsrIYoGW7eTq1ByTEDOvJfOW20Xpw3GTvV8qih6ofUFrpzLAw+" +
                "kq+FBwynAOl5f8Ucdp/Nr57RSU5D+hwuDphd15GS7oMQ01iXXkfSYlJwaBW" +
                "v++wMy9pZgxUOmPOqz/8OfLb9UBJ2B6qnq6oNGth0w8S0nyw5RQT14atymX" +
                "NaoFN56fPRkPhR9KYMgjg4LQUtbl9ZFLozs+NlZcyTAQVpfjDq8xC+gdXbt" +
                "s1lLGK/DeINxUmBy3rYd6c9o4dPm2+e8ExoKuO/m/Sg8AeJnHZapVtDxvFp" +
                "K0FzC07oYpvWAZyzXcw7GV rsync-for-tasker@android",
            output.regular?.pubkey,
        )
    }

    @Test
    fun pubkeyFromPrivateRsa4096() {
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val context = ApplicationProvider.getApplicationContext<Context>()

        File(context.filesDir, "id_dropbear").outputStream().use { fileOut ->
            assets.open("private_key_rsa_4096").copyTo(fileOut)
        }

        val result = PublicKeyRunner().run(context, TaskerInput(Unit))
        assertTrue(result.success)

        val output = result as TaskerPluginResultSucess<PublicKeyOutput>
        assertEquals(
            "ssh-rsa AAAAB3NzaC1yc2EAAAADAQABAAACAQDnOJ1OavvDoIEBb5JXJFfhgEb" +
                "bgfXwhQBIK9lrD9oJP5ZunJAb/PvWzRXmRwBPpgKdigbH/8fv1Fa/pZCR9C" +
                "igSysjHJ3lDFP5z9mxAogaqVnLUKAE0j543bFhpNttgfeu2U1QHWbcOkD2v" +
                "9orxhksa3ttiywkyqhfFvme5ZCqlAlwWnek6d8e35RA2zxpJA7i6WMb0tAu" +
                "39IrkXT9AL1Fro37Fa6uol+LnQ4kL1rXB9VDABDTv6bC8I1oappRK0L6IbN" +
                "uSowtYweX3QquQRSilW3Hc7yPGmuh23q2JKUjvug57pRE5sNCPRaL2LEHku" +
                "Vzd7nkr/srIt0nGCo797U5zpscPuOsiMAe4kfUpB8RJN61fxVARj6dPQeji" +
                "HOB47Vd89JD2M6LEE3U/a+e3/BppkdZZvBnlrb+kbMfWeGJXH3VSM1y6cfr" +
                "eamwVXBcMq1bzsEsZtAy8xqF6Dg9VyAoYdY5foakXzgRCdaH9wf0yclnQsq" +
                "vluKGgBVEtzp5MxxBMiqc7DtdUEg2abTb3SOPoOWPxDeSxgpjfezDlxexi3" +
                "qM8sGyR6E/6G8RWO+aZ2BAEXtOW4VrE/VhCQ+mYQS18c3epczsxb1lIsHwQ" +
                "cMCHfQZ/ir0J/vYtuzejQCrsHSuUfVaA3fNhgb3IQMc0HhlkgsqZn0SzzN7" +
                "qEUf+ughVw== rsync-for-tasker@android",
            output.regular?.pubkey,
        )
    }
}
