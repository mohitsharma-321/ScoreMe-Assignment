package com.company;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Task1 {
    public List<LoanAccount> getOverdueLoans(List<LoanAccount> accounts) {

        // FIX 1: Initialized result as a new ArrayList instead of null.
        //         List<LoanAccount> result = null -> this caused NullPointerException on result.add(account) because we cannot call methods on a null reference.
        List<LoanAccount> result = new ArrayList<>();

        for (LoanAccount account : accounts) {

            // FIX 2:  account.getDueDate() can be null, so calling null.before(new Date()) throws NullPointerException.
            //         We can skip the accouonts with no due date.
            if (account.getDueDate() == null) {
                continue; // FIX 2: skip restructured accounts with no due date
            }

            if (account.getDueDate().before(new Date())) {

                // FIX 3: floating-point ambiguity , so >0 to >0.0 since getOutstandingBalance returns in double
                if (account.getOutstandingBalance() > 0.0) {
                    result.add(account);
                }
            }
        }
        return result;
    }

    // Added this for the code to compile successfully
    // Seprate Entity will be there is production
    static class LoanAccount {
        private Date dueDate;
        private double outstandingBalance;
        private String accountId;

        public Date getDueDate() {
            return dueDate;
        }

        public double getOutstandingBalance() {
            return outstandingBalance;
        }

        public String getAccountId() {
            return accountId;
        }
    }
}