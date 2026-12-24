import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class PersonalFinanceManagement extends JFrame {
    // ===================== DATA CLASSES =====================
    static class User implements Serializable {
        String username, password;
        User(String u, String p) { username = u; password = p; }
    }

    static class Transaction implements Serializable {
        String username, type, category, description, date;
        double amount;
        Transaction(String username, String type, String category, String description,
                    double amount, String date) {
            this.username = username;
            this.type = type;
            this.category = category;
            this.description = description;
            this.amount = amount;
            this.date = date;
        }
    }

    static class Budget implements Serializable {
        String username, month;
        double limit;
        Budget(String username, String month, double limit) {
            this.username = username; this.month = month; this.limit = limit;
        }
    }

    static class Goal implements Serializable {
        String username, name;
        double target, saved;
        Goal(String username, String name, double target, double saved) {
            this.username = username; this.name = name;
            this.target = target; this.saved = saved;
        }
    }

    static class RecurringExpense implements Serializable {
        String username, category, description, frequency, nextDate;
        double amount;
        RecurringExpense(String username, String category, String description,
                         double amount, String frequency, String nextDate) {
            this.username = username; this.category = category; this.description = description;
            this.amount = amount; this.frequency = frequency; this.nextDate = nextDate;
        }
    }

    // ===================== FILE STORAGE =====================
    static final String DATA_DIR = "finance_data";
    static final File USERS_FILE = new File(DATA_DIR, "users.dat");
    static final File TX_FILE = new File(DATA_DIR, "transactions.dat");
    static final File BUDGET_FILE = new File(DATA_DIR, "budgets.dat");
    static final File GOAL_FILE = new File(DATA_DIR, "goals.dat");
    static final File RECURRING_FILE = new File(DATA_DIR, "recurring.dat");

    static List<User> users = new ArrayList<>();
    static List<Transaction> transactions = new ArrayList<>();
    static List<Budget> budgets = new ArrayList<>();
    static List<Goal> goals = new ArrayList<>();
    static List<RecurringExpense> recurring = new ArrayList<>();

    static String currentUser;
    static JPanel content;
    static JLabel incomeLabel, expenseLabel, balanceLabel, savingsLabel, budgetLabel, highestLabel;
    static JTable transactionTable;
    static DefaultTableModelWrapper tableModel;

    // ===================== START =====================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            loadAll();
            new LoginFrame();
        });
    }

    static void loadAll() {
        new File(DATA_DIR).mkdirs();
        users = loadList(USERS_FILE);
        transactions = loadList(TX_FILE);
        budgets = loadList(BUDGET_FILE);
        goals = loadList(GOAL_FILE);
        recurring = loadList(RECURRING_FILE);
    }

    @SuppressWarnings("unchecked")
    static <T> List<T> loadList(File file) {
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (List<T>) in.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    static void saveAll() {
        saveList(USERS_FILE, users);
        saveList(TX_FILE, transactions);
        saveList(BUDGET_FILE, budgets);
        saveList(GOAL_FILE, goals);
        saveList(RECURRING_FILE, recurring);
    }

    static void saveList(File file, Object obj) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(obj);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "File save error: " + e.getMessage());
        }
    }

    // ===================== LOGIN / REGISTER =====================
    static class LoginFrame extends JFrame {
        JTextField usernameField;
        JPasswordField passwordField;

        LoginFrame() {
            setTitle("Personal Finance Management - Login");
            setSize(430, 330);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(EXIT_ON_CLOSE);

            JPanel p = new JPanel(new GridBagLayout());
            p.setBorder(new EmptyBorder(25, 30, 25, 30));
            GridBagConstraints g = new GridBagConstraints();
            g.insets = new Insets(8,8,8,8);
            g.fill = GridBagConstraints.HORIZONTAL;

            JLabel title = new JLabel("PERSONAL FINANCE MANAGEMENT", SwingConstants.CENTER);
            title.setFont(new Font("Arial", Font.BOLD, 19));
            g.gridx=0; g.gridy=0; g.gridwidth=2; p.add(title,g);

            g.gridwidth=1;
            g.gridx=0; g.gridy=1; p.add(new JLabel("Username:"),g);
            usernameField = new JTextField(); g.gridx=1; p.add(usernameField,g);

            g.gridx=0; g.gridy=2; p.add(new JLabel("Password:"),g);
            passwordField = new JPasswordField(); g.gridx=1; p.add(passwordField,g);

            JButton login = new JButton("Login");
            JButton register = new JButton("Register");
            JPanel bp = new JPanel();
            bp.add(login); bp.add(register);
            g.gridx=0; g.gridy=3; g.gridwidth=2; p.add(bp,g);

            login.addActionListener(e -> doLogin());
            register.addActionListener(e -> doRegister());
            passwordField.addActionListener(e -> doLogin());

            add(p);
            setVisible(true);
        }

        void doLogin() {
            String u = usernameField.getText().trim();
            String pw = new String(passwordField.getPassword());
            for (User user : users) {
                if (user.username.equals(u) && user.password.equals(pw)) {
                    dispose();
                    new MainFrame(u);
                    return;
                }
            }
            JOptionPane.showMessageDialog(this, "Invalid username or password.");
        }

        void doRegister() {
            String u = usernameField.getText().trim();
            String pw = new String(passwordField.getPassword());
            if (u.isEmpty() || pw.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter username and password.");
                return;
            }
            for (User user : users) {
                if (user.username.equalsIgnoreCase(u)) {
                    JOptionPane.showMessageDialog(this, "Username already exists.");
                    return;
                }
            }
            users.add(new User(u,pw));
            saveAll();
            JOptionPane.showMessageDialog(this, "Registration successful. You can now login.");
        }
    }

    // ===================== MAIN FRAME =====================
    static class MainFrame extends JFrame {
        MainFrame(String username) {
            currentUser = username;
            setTitle("Personal Finance Management - " + username);
            setSize(1050, 700);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(EXIT_ON_CLOSE);

            content = new JPanel(new BorderLayout());
            setContentPane(content);
            buildUI();
            setVisible(true);
            updateDashboard();
            processRecurringExpenses(false);
        }

        void buildUI() {
            JPanel top = new JPanel(new BorderLayout());
            top.setBorder(new EmptyBorder(8,12,8,12));
            JLabel title = new JLabel("Personal Finance Management");
            title.setFont(new Font("Arial", Font.BOLD, 22));
            top.add(title, BorderLayout.WEST);

            JButton logout = new JButton("Logout");
            logout.addActionListener(e -> {
                dispose();
                new LoginFrame();
            });
            top.add(logout, BorderLayout.EAST);
            content.add(top, BorderLayout.NORTH);

            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Dashboard", dashboardPanel());
            tabs.addTab("Income", incomeExpensePanel("Income"));
            tabs.addTab("Expense", incomeExpensePanel("Expense"));
            tabs.addTab("Budget + Alert", budgetPanel());
            tabs.addTab("Savings Goal", goalPanel());
            tabs.addTab("Transactions", transactionPanel());
            tabs.addTab("Spending Analysis", analysisPanel());
            tabs.addTab("Monthly Comparison", comparisonPanel());
            tabs.addTab("Recurring Expenses", recurringPanel());
            tabs.addTab("Reports", reportPanel());

            content.add(tabs, BorderLayout.CENTER);
        }

        // ===================== DASHBOARD =====================
        JPanel dashboardPanel() {
            JPanel p = new JPanel(new BorderLayout(10,10));
            p.setBorder(new EmptyBorder(15,15,15,15));

            JPanel cards = new JPanel(new GridLayout(2,3,12,12));
            incomeLabel = card(cards, "Total Income");
            expenseLabel = card(cards, "Total Expense");
            balanceLabel = card(cards, "Remaining Balance");
            savingsLabel = card(cards, "Savings Goal");
            budgetLabel = card(cards, "Budget Status");
            highestLabel = card(cards, "Highest Expense Category");

            p.add(cards, BorderLayout.NORTH);

            JTextArea info = new JTextArea();
            info.setEditable(false);
            info.setFont(new Font("Arial", Font.PLAIN, 15));
            info.setBorder(new EmptyBorder(15,15,15,15));
            p.add(new JScrollPane(info), BorderLayout.CENTER);

            JButton refresh = new JButton("Refresh Dashboard");
            refresh.addActionListener(e -> {
                updateDashboard();
                info.setText(dashboardSuggestion());
            });
            p.add(refresh, BorderLayout.SOUTH);
            info.setText(dashboardSuggestion());
            return p;
        }

        JLabel card(JPanel parent, String name) {
            JPanel box = new JPanel(new BorderLayout());
            box.setBorder(BorderFactory.createTitledBorder(name));
            JLabel value = new JLabel("₹0.00", SwingConstants.CENTER);
            value.setFont(new Font("Arial", Font.BOLD, 18));
            box.add(value, BorderLayout.CENTER);
            parent.add(box);
            return value;
        }

        void updateDashboard() {
            if (incomeLabel == null) return;
            double income = total("Income");
            double expense = total("Expense");
            double balance = income - expense;
            Goal g = getGoal();
            Budget b = getCurrentBudget();
            incomeLabel.setText("₹" + money(income));
            expenseLabel.setText("₹" + money(expense));
            balanceLabel.setText("₹" + money(balance));
            savingsLabel.setText(g == null ? "Not Set" : "₹" + money(g.saved) + " / ₹" + money(g.target));
            if (b == null) budgetLabel.setText("Not Set");
            else {
                double used = monthExpense(currentMonth());
                budgetLabel.setText("₹" + money(used) + " / ₹" + money(b.limit));
            }
            String high = highestCategory();
            highestLabel.setText(high.isEmpty() ? "No expenses" : high);
        }

        String dashboardSuggestion() {
            double income = total("Income");
            double expense = total("Expense");
            double balance = income - expense;
            StringBuilder s = new StringBuilder();
            s.append("Financial Summary\n\n");
            s.append("• Income: ₹").append(money(income)).append("\n");
            s.append("• Expense: ₹").append(money(expense)).append("\n");
            s.append("• Balance: ₹").append(money(balance)).append("\n\n");
            if (balance < 0) s.append("Suggestion: Expenses are higher than income. Review your spending categories.\n");
            else if (balance == 0) s.append("Suggestion: Your balance is zero. Consider setting a savings goal.\n");
            else s.append("Suggestion: You have a positive balance. Consider allocating part of it toward your savings goal.\n");

            Budget b = getCurrentBudget();
            if (b != null) {
                double used = monthExpense(currentMonth());
                double percent = b.limit == 0 ? 0 : used * 100 / b.limit;
                if (percent >= 100) s.append("⚠ Budget exceeded for ").append(currentMonth()).append(".\n");
                else if (percent >= 80) s.append("⚠ Budget alert: more than 80% of the budget has been used.\n");
            }
            Goal g = getGoal();
            if (g != null) {
                double remain = Math.max(0, g.target - g.saved);
                s.append("Savings Goal: ").append(g.name).append(" | Remaining: ₹").append(money(remain)).append("\n");
            }
            return s.toString();
        }

        // ===================== INCOME / EXPENSE =====================
        JPanel incomeExpensePanel(String type) {
            JPanel p = new JPanel(new BorderLayout(8,8));
            p.setBorder(new EmptyBorder(10,10,10,10));

            String[] cols = {"Date","Category","Description","Amount"};
            javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(cols,0) {
                public boolean isCellEditable(int r,int c){return false;}
            };
            JTable table = new JTable(model);
            refreshTypeTable(model,type);
            p.add(new JScrollPane(table),BorderLayout.CENTER);

            JPanel form = new JPanel(new GridLayout(2,5,7,7));
            JTextField date = new JTextField(today());
            JTextField category = new JTextField(type.equals("Income") ? "Salary" : "Food");
            JTextField desc = new JTextField();
            JTextField amount = new JTextField();

            form.add(new JLabel("Date (yyyy-MM-dd)"));
            form.add(new JLabel("Category"));
            form.add(new JLabel("Description"));
            form.add(new JLabel("Amount"));
            form.add(new JLabel(""));
            form.add(date); form.add(category); form.add(desc); form.add(amount);

            JButton add = new JButton("Add " + type);
            form.add(add);
            p.add(form,BorderLayout.SOUTH);

            add.addActionListener(e -> {
                try {
                    double a = Double.parseDouble(amount.getText().trim());
                    if (a <= 0) throw new NumberFormatException();
                    transactions.add(new Transaction(currentUser,type,category.getText().trim(),
                            desc.getText().trim(),a,date.getText().trim()));
                    saveAll();
                    refreshTypeTable(model,type);
                    amount.setText(""); desc.setText("");
                    updateDashboard();
                    if (type.equals("Expense")) checkBudgetAlert();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,"Enter a valid positive amount.");
                }
            });
            return p;
        }

        void refreshTypeTable(javax.swing.table.DefaultTableModel model, String type) {
            model.setRowCount(0);
            for (Transaction t : transactions) if (t.username.equals(currentUser) && t.type.equals(type))
                model.addRow(new Object[]{t.date,t.category,t.description,"₹"+money(t.amount)});
        }

        // ===================== BUDGET =====================
        JPanel budgetPanel() {
            JPanel p = new JPanel(new BorderLayout(10,10));
            p.setBorder(new EmptyBorder(15,15,15,15));
            JTextArea status = new JTextArea();
            status.setEditable(false);
            status.setFont(new Font("Arial",Font.PLAIN,16));
            p.add(new JScrollPane(status),BorderLayout.CENTER);

            JPanel form = new JPanel(new GridLayout(2,4,8,8));
            JTextField month = new JTextField(currentMonth());
            JTextField limit = new JTextField();
            JButton set = new JButton("Set / Update Budget");
            JButton check = new JButton("Check Alert");
            form.add(new JLabel("Month (yyyy-MM)"));
            form.add(new JLabel("Budget Limit"));
            form.add(new JLabel(""));
            form.add(new JLabel(""));
            form.add(month); form.add(limit); form.add(set); form.add(check);
            p.add(form,BorderLayout.SOUTH);

            Runnable refresh = () -> {
                Budget b = findBudget(month.getText().trim());
                if (b == null) status.setText("No budget set for " + month.getText().trim());
                else {
                    double used = monthExpense(b.month);
                    double remaining = b.limit - used;
                    double percent = b.limit == 0 ? 0 : used*100/b.limit;
                    status.setText("Budget Month: " + b.month +
                            "\nBudget Limit: ₹" + money(b.limit) +
                            "\nExpense Used: ₹" + money(used) +
                            "\nRemaining: ₹" + money(remaining) +
                            "\nUsed: " + String.format("%.1f",percent) + "%");
                    if (percent >= 100) status.append("\n\nALERT: Budget exceeded!");
                    else if (percent >= 80) status.append("\n\nALERT: You are close to the budget limit!");
                    else status.append("\n\nStatus: Budget is within limit.");
                }
            };

            set.addActionListener(e -> {
                try {
                    double lim = Double.parseDouble(limit.getText().trim());
                    if(lim<=0) throw new NumberFormatException();
                    String m = month.getText().trim();
                    Budget old = findBudget(m);
                    if(old==null) budgets.add(new Budget(currentUser,m,lim));
                    else old.limit=lim;
                    saveAll(); refresh.run(); updateDashboard();
                } catch(Exception ex) { JOptionPane.showMessageDialog(this,"Enter a valid budget.");}
            });
            check.addActionListener(e -> { refresh.run(); checkBudgetAlert(); });
            refresh.run();
            return p;
        }

        void checkBudgetAlert() {
            Budget b = getCurrentBudget();
            if (b == null) return;
            double used = monthExpense(b.month);
            double pct = b.limit == 0 ? 0 : used*100/b.limit;
            if (pct >= 100)
                JOptionPane.showMessageDialog(this,"Budget exceeded!\nUsed: ₹"+money(used)+" / ₹"+money(b.limit),
                        "Budget Alert",JOptionPane.WARNING_MESSAGE);
            else if (pct >= 80)
                JOptionPane.showMessageDialog(this,"Budget Alert!\nYou have used "+String.format("%.1f",pct)+"% of your budget.",
                        "Budget Alert",JOptionPane.WARNING_MESSAGE);
        }

        // ===================== SAVINGS GOAL =====================
        JPanel goalPanel() {
            JPanel p = new JPanel(new BorderLayout(10,10));
            p.setBorder(new EmptyBorder(15,15,15,15));
            JTextArea result = new JTextArea();
            result.setEditable(false);
            result.setFont(new Font("Arial",Font.PLAIN,16));
            p.add(new JScrollPane(result),BorderLayout.CENTER);

            JPanel form = new JPanel(new GridLayout(2,5,8,8));
            JTextField name = new JTextField("Laptop");
            JTextField target = new JTextField("60000");
            JTextField saved = new JTextField();
            JTextField monthlySaving = new JTextField("5000");
            JButton save = new JButton("Save Goal");
            JButton add = new JButton("Add to Saved");
            form.add(new JLabel("Goal Name"));
            form.add(new JLabel("Target Amount"));
            form.add(new JLabel("Saved Amount"));
            form.add(new JLabel("Monthly Saving"));
            form.add(new JLabel(""));
            form.add(name);form.add(target);form.add(saved);form.add(monthlySaving);form.add(save);
            p.add(form,BorderLayout.SOUTH);

            JPanel suggestionPanel = new JPanel(new BorderLayout(8,8));
            JButton suggestion = new JButton("Calculate Goal Suggestion");
            suggestionPanel.add(suggestion, BorderLayout.SOUTH);
            p.add(suggestionPanel, BorderLayout.NORTH);

            Runnable refresh = () -> {
                Goal g=getGoal();
                if(g==null) result.setText("No savings goal set.");
                else {
                    double remaining=Math.max(0,g.target-g.saved);
                    double percent=g.target==0?0:g.saved*100/g.target;
                    result.setText("Goal: "+g.name+
                            "\nTarget: ₹"+money(g.target)+
                            "\nSaved: ₹"+money(g.saved)+
                            "\nRemaining: ₹"+money(remaining)+
                            "\nProgress: "+String.format("%.1f",percent)+"%\n\n"+
                            progressBar(percent));
                }
                updateDashboard();
            };

            save.addActionListener(e -> {
                try {
                    double tar=Double.parseDouble(target.getText().trim());
                    double sav=saved.getText().trim().isEmpty()?0:Double.parseDouble(saved.getText().trim());
                    if(tar<=0||sav<0) throw new NumberFormatException();
                    Goal g=getGoal();
                    if(g==null) goals.add(new Goal(currentUser,name.getText().trim(),tar,sav));
                    else {g.name=name.getText().trim();g.target=tar;g.saved=sav;}
                    saveAll();refresh.run();
                } catch(Exception ex){JOptionPane.showMessageDialog(this,"Enter valid goal values.");}
            });
            add.addActionListener(e -> {
                Goal g=getGoal();
                if(g==null){JOptionPane.showMessageDialog(this,"Set a goal first.");return;}
                String x=JOptionPane.showInputDialog(this,"Amount to add to savings:");
                try{
                    double a=Double.parseDouble(x);
                    if(a<=0) throw new Exception();
                    g.saved+=a; saveAll(); refresh.run();
                }catch(Exception ex){JOptionPane.showMessageDialog(this,"Enter a valid amount.");}
            });

            suggestion.addActionListener(e -> {
                Goal g=getGoal();
                try {
                    double monthly = Double.parseDouble(monthlySaving.getText().trim());
                    if (g == null) {
                        JOptionPane.showMessageDialog(this,"Save a goal first.");
                        return;
                    }
                    if (monthly <= 0) throw new NumberFormatException();

                    double remaining = Math.max(0, g.target - g.saved);
                    if (remaining == 0) {
                        result.setText("GOAL ACHIEVED!\n\n"
                                + "Goal: " + g.name
                                + "\nTarget: ₹" + money(g.target)
                                + "\nSaved: ₹" + money(g.saved)
                                + "\n\nSuggestion: Your goal has already been achieved!");
                        return;
                    }

                    int months = (int)Math.ceil(remaining / monthly);
                    double balance = total("Income") - total("Expense");

                    StringBuilder msg = new StringBuilder();
                    msg.append("GOAL-BASED SAVING SUGGESTION\n\n");
                    msg.append("Goal: ").append(g.name).append("\n");
                    msg.append("Target Amount: ₹").append(money(g.target)).append("\n");
                    msg.append("Current Savings: ₹").append(money(g.saved)).append("\n");
                    msg.append("Remaining Amount: ₹").append(money(remaining)).append("\n");
                    msg.append("Current Balance: ₹").append(money(balance)).append("\n");
                    msg.append("Planned Monthly Saving: ₹").append(money(monthly)).append("\n\n");

                    if (balance < monthly) {
                        msg.append("Suggestion: Your current balance is lower than the planned monthly saving. ");
                        msg.append("Consider reducing the monthly saving amount or expenses.\n");
                    } else {
                        msg.append("Suggestion: If you save ₹").append(money(monthly));
                        msg.append(" every month, you can reach your goal in approximately ");
                        msg.append(months).append(months == 1 ? " month." : " months.").append("\n");
                    }

                    msg.append("\nEstimated Goal Timeline: ").append(months);
                    msg.append(months == 1 ? " month" : " months");
                    result.setText(msg.toString());
                } catch(Exception ex) {
                    JOptionPane.showMessageDialog(this,"Enter a valid monthly saving amount.");
                }
            });

            refresh.run();
            return p;
        }

        String progressBar(double percent) {
            int n=Math.max(0,Math.min(20,(int)(percent/5)));
            return "[" + "#".repeat(n) + "-".repeat(20-n) + "]";
        }

        // ===================== TRANSACTIONS =====================
        JPanel transactionPanel() {
            JPanel p=new JPanel(new BorderLayout(8,8));
            p.setBorder(new EmptyBorder(10,10,10,10));
            String[] cols={"Date","Type","Category","Description","Amount"};
            tableModel=new DefaultTableModelWrapper(cols);
            transactionTable=new JTable(tableModel.model);
            refreshAllTransactions();
            p.add(new JScrollPane(transactionTable),BorderLayout.CENTER);

            JButton delete=new JButton("Delete Selected Transaction");
            JButton refresh=new JButton("Refresh");
            JPanel bottom=new JPanel();
            bottom.add(delete);bottom.add(refresh);
            p.add(bottom,BorderLayout.SOUTH);

            delete.addActionListener(e -> {
                int row=transactionTable.getSelectedRow();
                if(row<0){JOptionPane.showMessageDialog(this,"Select a transaction.");return;}
                String date=String.valueOf(tableModel.model.getValueAt(row,0));
                String type=String.valueOf(tableModel.model.getValueAt(row,1));
                String desc=String.valueOf(tableModel.model.getValueAt(row,3));
                for(int i=transactions.size()-1;i>=0;i--){
                    Transaction t=transactions.get(i);
                    if(t.username.equals(currentUser)&&t.date.equals(date)&&t.type.equals(type)&&t.description.equals(desc)){
                        transactions.remove(i);break;
                    }
                }
                saveAll();refreshAllTransactions();updateDashboard();
            });
            refresh.addActionListener(e -> refreshAllTransactions());
            return p;
        }

        void refreshAllTransactions() {
            if(tableModel==null)return;
            tableModel.model.setRowCount(0);
            for(Transaction t:transactions)if(t.username.equals(currentUser))
                tableModel.model.addRow(new Object[]{t.date,t.type,t.category,t.description,"₹"+money(t.amount)});
        }

        // ===================== SPENDING ANALYSIS =====================
        JPanel analysisPanel() {
            JPanel p=new JPanel(new BorderLayout(10,10));
            p.setBorder(new EmptyBorder(15,15,15,15));
            JTextArea area=new JTextArea();
            area.setEditable(false);
            area.setFont(new Font("Monospaced",Font.PLAIN,15));
            p.add(new JScrollPane(area),BorderLayout.CENTER);
            JButton analyze=new JButton("Analyze Spending");
            p.add(analyze,BorderLayout.SOUTH);
            analyze.addActionListener(e->area.setText(spendingAnalysis()));
            area.setText(spendingAnalysis());
            return p;
        }

        String spendingAnalysis() {
            Map<String,Double> map=new TreeMap<>();
            for(Transaction t:transactions)if(t.username.equals(currentUser)&&t.type.equals("Expense"))
                map.put(t.category,map.getOrDefault(t.category,0.0)+t.amount);
            if(map.isEmpty())return"No expense data available.";
            StringBuilder s=new StringBuilder("SPENDING ANALYSIS\n\n");
            String highest="";double max=-1,total=0;
            for(Map.Entry<String,Double> e:map.entrySet()){
                total+=e.getValue();
                if(e.getValue()>max){max=e.getValue();highest=e.getKey();}
            }
            for(Map.Entry<String,Double> e:map.entrySet()){
                double pct=total==0?0:e.getValue()*100/total;
                s.append(String.format("%-18s ₹%10.2f   %5.1f%%   %s%n",
                        e.getKey(),e.getValue(),pct,bar(pct)));
            }
            s.append("\nHighest Spending Category: ").append(highest);
            s.append("\nTotal Expenses: ₹").append(money(total));
            return s.toString();
        }

        String bar(double pct){
            int n=Math.max(1,Math.min(25,(int)(pct/4)));
            return "#".repeat(n);
        }

        // ===================== MONTHLY COMPARISON =====================
        JPanel comparisonPanel() {
            JPanel p=new JPanel(new BorderLayout(10,10));
            p.setBorder(new EmptyBorder(10,10,10,10));
            JTextArea area=new JTextArea();
            area.setEditable(false);
            area.setFont(new Font("Monospaced",Font.PLAIN,15));
            p.add(new JScrollPane(area),BorderLayout.CENTER);
            JButton compare=new JButton("Compare Current Month vs Previous Month");
            p.add(compare,BorderLayout.SOUTH);
            compare.addActionListener(e->area.setText(monthlyComparison()));
            area.setText(monthlyComparison());
            return p;
        }

        String monthlyComparison(){
            String cur=currentMonth();
            String prev=previousMonth(cur);
            double a=monthExpense(cur), b=monthExpense(prev);
            double diff=a-b;
            double pct=b==0?0:Math.abs(diff)*100/b;
            String trend=diff>0?"Expense increased":"Expense decreased";
            if(diff==0)trend="No change in expense";
            return "MONTHLY EXPENSE COMPARISON\n\n"+
                    "Current Month  ("+cur+"): ₹"+money(a)+"\n"+
                    "Previous Month ("+prev+"): ₹"+money(b)+"\n"+
                    "Difference: ₹"+money(Math.abs(diff))+"\n"+
                    "Change: "+String.format("%.1f",pct)+"%\n"+
                    "Result: "+trend+"\n\n"+
                    cur+"  "+barScaled(a)+"\n"+
                    prev+"  "+barScaled(b);
        }

        String barScaled(double value){
            double max=Math.max(monthExpense(currentMonth()),monthExpense(previousMonth(currentMonth())));
            int n=max==0?0:(int)(value/max*30);
            return "#".repeat(Math.max(0,n));
        }

        // ===================== RECURRING =====================
        JPanel recurringPanel(){
            JPanel p=new JPanel(new BorderLayout(8,8));
            p.setBorder(new EmptyBorder(10,10,10,10));
            String[] cols={"Category","Description","Amount","Frequency","Next Date"};
            javax.swing.table.DefaultTableModel model=new javax.swing.table.DefaultTableModel(cols,0){
                public boolean isCellEditable(int r,int c){return false;}
            };
            JTable table=new JTable(model);
            refreshRecurring(model);
            p.add(new JScrollPane(table),BorderLayout.CENTER);

            JPanel form=new JPanel(new GridLayout(2,6,6,6));
            JTextField cat=new JTextField("Bills");
            JTextField desc=new JTextField("Internet");
            JTextField amount=new JTextField();
            JComboBox<String> freq=new JComboBox<>(new String[]{"Monthly","Weekly"});
            JTextField next=new JTextField(today());
            JButton add=new JButton("Add Recurring");
            form.add(new JLabel("Category"));form.add(new JLabel("Description"));form.add(new JLabel("Amount"));
            form.add(new JLabel("Frequency"));form.add(new JLabel("Next Date"));form.add(new JLabel(""));
            form.add(cat);form.add(desc);form.add(amount);form.add(freq);form.add(next);form.add(add);
            p.add(form,BorderLayout.SOUTH);

            add.addActionListener(e->{
                try{
                    double a=Double.parseDouble(amount.getText().trim());
                    if(a<=0)throw new Exception();
                    recurring.add(new RecurringExpense(currentUser,cat.getText().trim(),desc.getText().trim(),
                            a,String.valueOf(freq.getSelectedItem()),next.getText().trim()));
                    saveAll();refreshRecurring(model);amount.setText("");
                }catch(Exception ex){JOptionPane.showMessageDialog(this,"Enter a valid amount.");}
            });
            return p;
        }

        void refreshRecurring(javax.swing.table.DefaultTableModel model){
            model.setRowCount(0);
            for(RecurringExpense r:recurring)if(r.username.equals(currentUser))
                model.addRow(new Object[]{r.category,r.description,"₹"+money(r.amount),r.frequency,r.nextDate});
        }

        void processRecurringExpenses(boolean showMessage){
            // This demo manages recurring entries and can add them manually through the data list.
            // It intentionally does not silently create duplicate transactions every time the app starts.
            if(showMessage) JOptionPane.showMessageDialog(this,"Recurring expenses are listed in the Recurring Expenses tab.");
        }

        // ===================== REPORTS =====================
        JPanel reportPanel(){
            JPanel p=new JPanel(new BorderLayout(8,8));
            p.setBorder(new EmptyBorder(10,10,10,10));
            JTextArea report=new JTextArea();
            report.setEditable(false);
            report.setFont(new Font("Monospaced",Font.PLAIN,14));
            p.add(new JScrollPane(report),BorderLayout.CENTER);

            JButton generate=new JButton("Generate Report");
            JButton saveReport=new JButton("Save Report to File");
            JPanel bp=new JPanel();bp.add(generate);bp.add(saveReport);
            p.add(bp,BorderLayout.SOUTH);

            generate.addActionListener(e->report.setText(generateReport()));
            saveReport.addActionListener(e->{
                JFileChooser fc=new JFileChooser();
                fc.setSelectedFile(new File("finance_report.txt"));
                if(fc.showSaveDialog(this)==JFileChooser.APPROVE_OPTION){
                    try(FileWriter w=new FileWriter(fc.getSelectedFile())){
                        w.write(report.getText().isEmpty()?generateReport():report.getText());
                        JOptionPane.showMessageDialog(this,"Report saved.");
                    }catch(IOException ex){JOptionPane.showMessageDialog(this,"Could not save report.");}
                }
            });
            report.setText(generateReport());
            return p;
        }

        String generateReport(){
            double income=total("Income"),expense=total("Expense");
            StringBuilder s=new StringBuilder();
            s.append("PERSONAL FINANCE MANAGEMENT REPORT\n");
            s.append("User: ").append(currentUser).append("\n");
            s.append("Generated: ").append(today()).append("\n");
            s.append("========================================\n\n");
            s.append("Total Income       : ₹").append(money(income)).append("\n");
            s.append("Total Expense      : ₹").append(money(expense)).append("\n");
            s.append("Remaining Balance  : ₹").append(money(income-expense)).append("\n\n");
            s.append("HIGHEST EXPENSE CATEGORY\n");
            s.append(highestCategory()).append("\n\n");
            s.append("SPENDING BY CATEGORY\n");
            Map<String,Double> map=new TreeMap<>();
            for(Transaction t:transactions)if(t.username.equals(currentUser)&&t.type.equals("Expense"))
                map.put(t.category,map.getOrDefault(t.category,0.0)+t.amount);
            for(Map.Entry<String,Double> e:map.entrySet())
                s.append(String.format("%-20s ₹%.2f%n",e.getKey(),e.getValue()));
            Goal g=getGoal();
            if(g!=null){
                s.append("\nSAVINGS GOAL\n");
                s.append(g.name).append(" : ₹").append(money(g.saved)).append(" / ₹").append(money(g.target)).append("\n");
            }
            Budget b=getCurrentBudget();
            if(b!=null){
                s.append("\nCURRENT BUDGET\n");
                s.append(b.month).append(" : ₹").append(money(b.limit)).append("\n");
                s.append("Used : ₹").append(money(monthExpense(b.month))).append("\n");
            }
            return s.toString();
        }

        // ===================== HELPERS =====================
        double total(String type){
            double sum=0;
            for(Transaction t:transactions)
                if(t.username.equals(currentUser)&&t.type.equals(type))sum+=t.amount;
            return sum;
        }

        double monthExpense(String month){
            double sum=0;
            for(Transaction t:transactions)
                if(t.username.equals(currentUser)&&t.type.equals("Expense")&&t.date.startsWith(month))sum+=t.amount;
            return sum;
        }

        String highestCategory(){
            Map<String,Double> map=new HashMap<>();
            for(Transaction t:transactions)if(t.username.equals(currentUser)&&t.type.equals("Expense"))
                map.put(t.category,map.getOrDefault(t.category,0.0)+t.amount);
            String best="";double max=-1;
            for(Map.Entry<String,Double> e:map.entrySet())if(e.getValue()>max){max=e.getValue();best=e.getKey();}
            return best;
        }

        Goal getGoal(){
            for(Goal g:goals)if(g.username.equals(currentUser))return g;
            return null;
        }

        Budget getCurrentBudget(){return findBudget(currentMonth());}

        Budget findBudget(String month){
            for(Budget b:budgets)if(b.username.equals(currentUser)&&b.month.equals(month))return b;
            return null;
        }

        String currentMonth(){return new SimpleDateFormat("yyyy-MM").format(new Date());}

        String previousMonth(String ym){
            try{
                Calendar c=Calendar.getInstance();
                c.setTime(new SimpleDateFormat("yyyy-MM").parse(ym));
                c.add(Calendar.MONTH,-1);
                return new SimpleDateFormat("yyyy-MM").format(c.getTime());
            }catch(Exception e){return ym;}
        }

        String today(){return new SimpleDateFormat("yyyy-MM-dd").format(new Date());}

        String money(double n){return String.format(Locale.US,"%.2f",n);}
    }

    static class DefaultTableModelWrapper {
        javax.swing.table.DefaultTableModel model;
        DefaultTableModelWrapper(String[] cols){model=new javax.swing.table.DefaultTableModel(cols,0){
            public boolean isCellEditable(int r,int c){return false;}
        };}
    }
}
