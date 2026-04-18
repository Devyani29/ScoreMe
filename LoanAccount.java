// LoanAccount.java
// Included here only to allow compilation of LoanAccountService.java
import java.util.Date;

public class LoanAccount {
    private String accountId;
    private Date dueDate;
    private double outstandingBalance;

    public LoanAccount(String accountId, Date dueDate,
                       double outstandingBalance) {
        this.accountId = accountId;
        this.dueDate = dueDate;
        this.outstandingBalance = outstandingBalance;
    }

    public String getAccountId() { return accountId; }
    public Date getDueDate() { return dueDate; }
    public double getOutstandingBalance() { return outstandingBalance; }
}
