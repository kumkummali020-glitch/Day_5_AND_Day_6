/*javac -cp "lib\*" -d "practice_problem\06_Batch_Processing_and_DAO_Design_Pattern" "practice_problem\06_Batch_Processing_and_DAO_Design_Pattern\Account.java" "practice_problem\06_Batch_Processing_and_DAO_Design_Pattern\AccountDAO.java" "practice_problem\06_Batch_Processing_and_DAO_Design_Pattern\BatchProcessingAndDAODemo.java"
java -cp "practice_problem\06_Batch_Processing_and_DAO_Design_Pattern;lib\*" BatchProcessingAndDAODemo */
import java.math.BigDecimal;

public class Account {

    private int id;
    private String name;
    private String email;
    private BigDecimal balance;

    public Account(int id, String name, String email, BigDecimal balance) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.balance = balance;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
