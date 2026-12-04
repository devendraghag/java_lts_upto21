package com.example.example.spliterator;
// JDK history: Spliterator was introduced in JDK 8.

import java.util.List;
import java.util.Spliterator;
import java.util.stream.StreamSupport;

/**
 * Level 11: Calculate a department's gross payroll from approved timesheets.
 */
public class Spliterator11EmployeePayroll {
    // This example uses whole hours and whole rupees.
    record Timesheet(String employee, String department, int hours, long hourlyRateRupees) {
        long grossPayRupees() {
            return hours * hourlyRateRupees;
        }
    }

    public static void main(String[] args) {
        List<Timesheet> approved = List.of(
                new Timesheet("Asha", "Support", 8, 500),
                new Timesheet("Ravi", "Sales", 6, 600),
                new Timesheet("Meera", "Support", 5, 400));
        Spliterator<Timesheet> timesheets = approved.spliterator();

        // true lets the stream split the source and sum independent subtotals.
        long supportPayroll = StreamSupport.stream(timesheets, true)
                .filter(sheet -> sheet.department().equals("Support"))
                .mapToLong(Timesheet::grossPayRupees)
                .sum();

        // Asha earns 4,000 rupees and Meera earns 2,000 rupees.
        System.out.println("Support gross payroll (INR): " + supportPayroll);
    }
}
