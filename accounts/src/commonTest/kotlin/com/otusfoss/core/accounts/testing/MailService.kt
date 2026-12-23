package com.otusfoss.core.accounts.testing

import com.otusfoss.core.accounts.data.JmapAccountRepository
import com.otusfoss.core.accounts.domain.AccountService
import com.otusfoss.core.jmap.JmapCapability
import com.otusfoss.core.jmap.JmapClient
import com.otusfoss.core.jmap.JmapConnections
import com.otusfoss.core.jmap.login.LoginLifecycle
import com.otusfoss.core.jmap.login.LoginStore

/** JMAP Mail (RFC 8621), checked with `Mailbox/get`, as Otus Mail asks for it. */
val MailService = AccountService("mail", JmapCapability.MAIL, "Mailbox")

/** A repository over this client and [store], with its own connections. */
fun JmapClient.accountRepository(
    store: LoginStore,
    service: AccountService = MailService,
    lifecycles: List<LoginLifecycle> = emptyList(),
): JmapAccountRepository = JmapAccountRepository(this, JmapConnections(this, store), store, service, lifecycles)
