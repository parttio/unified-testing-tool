# Profile

## The user saves a name and an email and sees a confirmation {#profile.save-name}
Actor: anonymous · Opens: /profile

- fill text field “Name” with “Alice”
- fill text field “Email” with “alice@example.com”
- click button “Save”
- see notification “Saved Alice” open
- see text field “Name” with value “Alice”

## Saving without an email marks the Email field as required {#profile.email-required}
Actor: anonymous · Opens: /profile

- click button “Save”
- see text field “Email” invalid
- see text field “Email” with error message “Email is required”

## The user changes the email in the dialog {#profile.change-email}
Actor: anonymous · Opens: /profile

### change the email to new@example.com
- click button “Change email”
- fill text field “Email” with “new@example.com” in dialog “Change email”
- click button “Save” in dialog “Change email”
- see notification “Email changed to new@example.com” open
- see text field “Email” with value “new@example.com”

## The user deletes the account with the icon-only button {#profile.delete-account}
Actor: anonymous · Opens: /profile · Data: the user has an account

- click button “Delete account”
- see notification “Account deleted” open
