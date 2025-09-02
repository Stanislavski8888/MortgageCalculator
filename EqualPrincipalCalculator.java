import java.util.List;
import java.util.Scanner;
import java.util.ArrayList;
import java.text.DecimalFormat;

public class EqualPrincipalCalculator {
    private static double loanAmount;
    private static double annualRate;
    private static int months;

    private static DecimalFormat df = new DecimalFormat("#,##0.00");

    /**
     * 计算每月还款计划(等额本金)
     * @param loanAmount 贷款总额
     * @param annualRate 年利率(如5%输入0.05)
     * @param months 贷款期限(月数)
     * @return 包含每月还款明细的列表
     */
    public static List<RepaymentDetail> calculate(double loanAmount, double annualRate, int months) {
        List<RepaymentDetail> details = new ArrayList<>();
        double monthlyRate = annualRate / 12;
        double remainingPrincipal = loanAmount;

        for (int i = 1; i <= months; i++) {
            // 每月固定本金
            double principal = loanAmount / months;
            // 当月利息 = 剩余本金 × 月利率
            double interest = remainingPrincipal * monthlyRate;
            // 当月还款总额
            double totalPayment = principal + interest;

            details.add(new RepaymentDetail(
                i,
                principal,
                interest,
                totalPayment,
                remainingPrincipal
            ));

            remainingPrincipal -= principal;
        }
        return details;
    }

    // 还款明细数据类
    static class RepaymentDetail {
        int month;
        double principal;
        double interest;
        double totalPayment;
        double remainingPrincipal;

        RepaymentDetail(int month, double principal, double interest,
                       double totalPayment, double remainingPrincipal) {
            this.month = month;
            this.principal = principal;
            this.interest = interest;
            this.totalPayment = totalPayment;
            this.remainingPrincipal = remainingPrincipal;
        }
    }

    private static void printRepaymentPlan(List<RepaymentDetail> plan) {
        System.out.println("\n还款计划表（等额本金）");
        System.out.println("----------------------------------------------------------------");
        System.out.printf("%4s%10s%10s%10s%12s%n",
            "期数", "月供总额", "偿还本金", "偿还利息", "剩余本金");

        for (RepaymentDetail detail : plan) {
            System.out.printf("%6s%14s%14s%14s%16s%n",
                detail.month,
                df.format(detail.totalPayment),
                df.format(detail.principal),
                df.format(detail.interest),
                df.format(detail.remainingPrincipal));
        }

        double totalInterest = plan.stream().mapToDouble(d -> d.interest).sum();
        System.out.println("----------------------------------------------------------------");
        System.out.printf("总利息: %s元%n", df.format(totalInterest));
        System.out.printf("本息合计: %s元%n", df.format(loanAmount + totalInterest));
    }


     /**
     * 计算每月还款额(等额本息)
     * @param principal 贷款本金
     * @param annualRate 年利率(如5%输入0.05)
     * @param years 贷款年限
     * @return 每月还款额(保留两位小数)
     */
    public static double calculateMonthlyPayment(double principal, double annualRate, int months) {
        // 转换为月利率和还款月数
        double monthlyRate = annualRate / 12;

        // 计算分子部分
        double numerator = principal * monthlyRate * Math.pow(1 + monthlyRate, months);

        // 计算分母部分
        double denominator = Math.pow(1 + monthlyRate, months) - 1;

        // 计算每月还款额
        return numerator / denominator;
    }

    /**
     * 生成还款计划表
     * @param principal 贷款本金
     * @param annualRate 年利率
     * @param years 贷款年限
     * @return 包含每月还款明细的字符串
     */
    public static String generateRepaymentSchedule(double principal, double annualRate, int months) {
        double monthlyPayment = calculateMonthlyPayment(principal, annualRate, months);
        double remainingPrincipal = principal;
        double totalInterest = 0;


        StringBuilder schedule = new StringBuilder();
        // schedule.append("月份\t本金\t利息\t月供\t剩余本金\n");
        schedule.append(String.format("%4s%12s%12s%12s%12s%n","月份", "本金", "利息", "月供", "剩余本金"));
        // System.out.printf("%4s%10s%10s%10s%10s%n","月份", "本金", "利息", "月供", "剩余本金");

        for (int month = 1; month <= months; month++) {
            // 计算当月利息
            double monthlyInterest = remainingPrincipal * (annualRate / 12);

            // 计算当月本金
            double monthlyPrincipal = monthlyPayment - monthlyInterest;

            // 更新剩余本金
            remainingPrincipal -= monthlyPrincipal;

            // 累计总利息
            totalInterest += monthlyInterest;

            // 格式化输出
            // schedule.append(String.format("%d\t%.2f\t%.2f\t%.2f\t%.2f\n",
            //     month, monthlyPrincipal, monthlyInterest, monthlyPayment, remainingPrincipal));
            schedule.append(String.format("%6s%14s%14s%14s%16s%n",
                                                 month,
                                                 df.format(monthlyPrincipal),
                                                 df.format(monthlyInterest),
                                                 df.format(monthlyPayment),
                                                 df.format(remainingPrincipal)));
            // System.out.printf("%6s%14s%14s%14s%14s%n", month, monthlyPrincipal, monthlyInterest, monthlyPayment, remainingPrincipal);
        }

        // 添加总计信息
        schedule.append(String.format("\n本金:\t%.2f\t总利息:\t%.2f\t总计:\t%.2f",
            principal, totalInterest, principal + totalInterest));
        // System.out.print("总计\t%.2f\t%.2f\t%.2f",  principal, totalInterest, principal + totalInterest);
        return schedule.toString();
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("房贷计算器");
        System.out.print("请输入贷款总额(元): ");
        loanAmount = scanner.nextDouble();
        System.out.print("请输入年利率(%): ");
        annualRate = scanner.nextDouble() / 100;
        System.out.print("请输入贷款期数(月): ");
        months = scanner.nextInt();
        List<RepaymentDetail> plan = calculate(loanAmount, annualRate, months);

        printRepaymentPlan(plan);

        // 计算每月还款额
        double monthlyPayment = calculateMonthlyPayment(loanAmount, annualRate, months);
        System.out.println("/***************************************************************/");
        System.out.printf("（等额本息）每月还款额: %s元\n", df.format(monthlyPayment));
        // 生成还款计划表
        System.out.println("\n还款计划表:");
        System.out.println("----------------------------------------------------------------");
        System.out.println(generateRepaymentSchedule(loanAmount, annualRate, months));
        System.out.println("----------------------------------------------------------------");

        scanner.close();
    }
}