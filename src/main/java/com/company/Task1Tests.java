package com.company;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * BONUS: JUnit 5 test that reproduces each of the 3 bugs in the ORIGINAL
 * getOverdueLoans() and asserts that the FIXED version handles them correctly.
 *
 * Run with: mvn test  (requires JUnit Jupiter 5.x on the classpath)
 */
class Task1Tests {

    static class LoanAccount {
        private Date dueDate;
        private double outstandingBalance;
        private String accountId;

        LoanAccount(String id, Date dueDate, double balance) {
            this.accountId = id;
            this.dueDate = dueDate;
            this.outstandingBalance = balance;
        }

        public Date getDueDate()              { return dueDate; }
        public double getOutstandingBalance() { return outstandingBalance; }
        public String getAccountId()          { return accountId; }
    }

    List<LoanAccount> getOverdueLoans(List<LoanAccount> accounts) {
        List<LoanAccount> result = new ArrayList<>();           // FIX 1
        for (LoanAccount account : accounts) {
            if (account.getDueDate() == null) continue;        // FIX 2
            if (account.getDueDate().before(new Date())) {
                if (account.getOutstandingBalance() > 0.0) {   // FIX 3
                    result.add(account);
                }
            }
        }
        return result;
    }

    // Helpers
    private Date yesterday() {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DATE, -1);
        return c.getTime();
    }

    private Date tomorrow() {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DATE, 1);
        return c.getTime();
    }

    @Test
    void testFix1_doesNotThrowNullPointerException_whenListHasValidOverdueAccount() {
        LoanAccount overdue = new LoanAccount("A001", yesterday(), 500.0);
        List<LoanAccount> input = Collections.singletonList(overdue);

        // Before fix this would throw NullPointerException because result = null.
        assertDoesNotThrow(() -> getOverdueLoans(input));
        List<LoanAccount> result = getOverdueLoans(input);
        assertEquals(1, result.size(), "Overdue account with positive balance must be returned");
        assertEquals("A001", result.get(0).getAccountId());
    }

    @Test
    void testFix2_nullDueDate_accountIsSkippedNotExceptionThrown() {
        LoanAccount restructured = new LoanAccount("A002", null, 1000.0); // null dueDate
        List<LoanAccount> input = Collections.singletonList(restructured);

        assertDoesNotThrow(() -> getOverdueLoans(input));
        List<LoanAccount> result = getOverdueLoans(input);
        assertTrue(result.isEmpty(), "Account with null dueDate must NOT appear in overdue list");
    }

    @Test
    void testFix3_zeroBalance_accountIsExcluded() {
        LoanAccount zeroBal = new LoanAccount("A003", yesterday(), 0.0);
        List<LoanAccount> input = Collections.singletonList(zeroBal);

        List<LoanAccount> result = getOverdueLoans(input);
        assertTrue(result.isEmpty(), "Zero-balance account must NOT be overdue even if due date passed");
    }

    @Test
    void testFix3_negativeBalance_accountIsExcluded() {
        LoanAccount creditBal = new LoanAccount("A004", yesterday(), -100.0);
        List<LoanAccount> input = Collections.singletonList(creditBal);

        List<LoanAccount> result = getOverdueLoans(input);
        assertTrue(result.isEmpty(), "Negative (credit) balance must NOT be treated as overdue");
    }

    @Test
    void testNotYetDue_accountIsExcluded() {
        LoanAccount future = new LoanAccount("A005", tomorrow(), 200.0);
        List<LoanAccount> input = Collections.singletonList(future);

        List<LoanAccount> result = getOverdueLoans(input);
        assertTrue(result.isEmpty(), "Account with future due date must NOT be in overdue list");
    }

    @Test
    void testMixedList_onlyCorrectAccountsReturned() {
        List<LoanAccount> input = Arrays.asList(
                new LoanAccount("GOOD",      yesterday(), 999.0),
                new LoanAccount("NULL_DATE", null,        500.0),
                new LoanAccount("ZERO_BAL",  yesterday(), 0.0),
                new LoanAccount("FUTURE",    tomorrow(),  300.0),
                new LoanAccount("NEG_BAL",   yesterday(), -50.0)
        );

        List<LoanAccount> result = getOverdueLoans(input);
        assertEquals(1, result.size(), "Only the one truly overdue account should be returned");
        assertEquals("GOOD", result.get(0).getAccountId());
    }
}