Feature: Account Transfer Operations
  Customer wants to transfer money between active accounts

  Scenario: Successful transfer between active accounts
    Given sender account with balance "1000" and receiver account with balance "200" exist
    When "300" TL is transferred from sender account to receiver account
    Then sender account balance should be "700" TL
    And receiver account balance should be "500" TL

  Scenario: Transfer rejected due to insufficient balance
    Given sender account with balance "150" and receiver account with balance "200" exist
    When "500" TL is transferred from sender account to receiver account
    Then transfer operation should be rejected
    And sender account balance should be "150" TL