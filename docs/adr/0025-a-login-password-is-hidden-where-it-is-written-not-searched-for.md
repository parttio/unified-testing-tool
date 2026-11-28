---
status: accepted
---

# A login password is hidden where it is written, not searched for in every text

[ADR 0014](0014-secrets-are-masked-as-substrings-except-the-login-user-name-and-display-name.md) made a `UnifiedLogin.login(..)` password a Secret Value, masked as a substring in every text of the reports. Seeded test users often have their user name as password (`admin` / `admin`), so the reports read `sign in as “••••” in login` and `Log in as ••••`, and a workflow that switches users no longer said who acts (#683). The masking also gave the password away: `••••istration` tells a reader that the password is `admin`, and a masked user name tells them that the password is the user name.

We decide that a login password is hidden where the tool would write it, as a value typed into a password field already is, and is no longer a Secret Value. The login's User Step names the user and never the password. The password goes straight to the adapter. No other text is searched for it: step names, failure messages, log lines and the Findable View show what they say. A value passed through `page.secret(..)` is still masked everywhere, as ADR 0014 says: the author asked for that, and such values (API keys, tokens) are long enough not to match inside ordinary words.

## Considered Options

- **A `login(.., Password.NOT_SECRET)` overload** that turns the masking off for a test-data password. It fixed the user name by printing the password on purpose, and it was a new API whose only job was to turn off a protection.
- **Document a workaround** (name the user by role in a step, in words that don't contain the password). It shipped briefly in #745. It left the masking giving the password away, and it asked every suite to work around the tool.
- **A minimum length before a value is masked inside longer text.** Rejected again for `page.secret(..)` values, for the reason ADR 0014 gives.

## Consequences

- A password that the application itself echoes, in a server log line or an error message, shows in the reports in clear. Real applications and Spring Security don't log passwords.
- ADR 0014's exception for the login's user name has nothing left to except. A `page.secret(..)` value inside a user name is still masked there.
