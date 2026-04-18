import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class LoanAccountService {

    public List<LoanAccount> getOverdueLoans(List<LoanAccount> accounts) {
        // FIX: Bug 1 - result was null, causes NullPointerException on result.add()
        List<LoanAccount> result = new ArrayList<>();

        // FIX: Bug 2 - accounts list itself could be null, guard against it
        if (accounts == null) {
            return result;
        }

        for (LoanAccount account : accounts) {
            // FIX: Bug 3 - dueDate may be null (restructured accounts),
            // calling .before() on null throws NullPointerException
            if (account.getDueDate() != null && account.getDueDate().before(new Date())) {
                // FIX: Bug 4 - condition was > 0, excludes zero balance accounts
                // Zero outstanding balance is still overdue, should be >= 0
                if (account.getOutstandingBalance() >= 0) {
                    result.add(account);
                }
            }
        }
        return result;
    }

}