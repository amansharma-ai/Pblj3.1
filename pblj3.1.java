import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class MainServlet extends HttpServlet {

    Connection con;

    public void init() throws ServletException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/schooldb", "root", "password");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        String action = req.getParameter("action");

        // ✅ LOGIN HANDLING
        if ("login".equals(action)) {
            String user = req.getParameter("username");
            String pass = req.getParameter("password");

            if (user.equals("admin") && pass.equals("12345")) {
                showHomePage(out);
            } else {
                out.println("<h3>Invalid Login!</h3>");
                showLoginForm(out);
            }
        }

        // ✅ SEARCH / DISPLAY EMPLOYEE
        else if ("searchEmployee".equals(action)) {
            String id = req.getParameter("emp_id");
            displayEmployees(out, id);
        }

        // ✅ SAVE STUDENT ATTENDANCE
        else if ("attendance".equals(action)) {
            String sid = req.getParameter("sid");
            String status = req.getParameter("status");
            saveAttendance(out, sid, status);
            showHomePage(out);
        }

        out.close();
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setContentType("text/html");
        PrintWriter out = res.getWriter();
        showLoginForm(out);
    }


    // ✅ UI METHODS
    private void showLoginForm(PrintWriter out) {
        out.println("<h2>Login</h2>"
                + "<form method='post'>"
                + "Username:<input type='text' name='username'><br><br>"
                + "Password:<input type='password' name='password'><br><br>"
                + "<button type='submit' name='action' value='login'>Login</button>"
                + "</form>");
    }

    private void showHomePage(PrintWriter out) {
        out.println("<h2>Welcome Admin</h2>"
                + "<h3>Employee Search</h3>"
                + "<form method='post'>"
                + "Enter Employee ID: <input type='text' name='emp_id'>"
                + "<button type='submit' name='action' value='searchEmployee'>Search</button>"
                + "</form><br>");

        out.println("<h3>Show All Employees</h3>"
                + "<form method='post'>"
                + "<button type='submit' name='action' value='searchEmployee'>Show All</button>"
                + "</form><hr>");

        out.println("<h3>Attendance Form</h3>"
                + "<form method='post'>"
                + "Student ID: <input type='text' name='sid'><br><br>"
                + "Present<input type='radio' name='status' value='Present'>"
                + "Absent<input type='radio' name='status' value='Absent'><br><br>"
                + "<button type='submit' name='action' value='attendance'>Submit</button>"
                + "</form>");
    }


    // ✅ DATABASE OPERATIONS
    private void displayEmployees(PrintWriter out, String id) {
        try {
            PreparedStatement ps;
            if (id != null && !id.isEmpty()) {
                ps = con.prepareStatement("SELECT * FROM employees WHERE emp_id=?");
                ps.setInt(1, Integer.parseInt(id));
            } else {
                ps = con.prepareStatement("SELECT * FROM employees");
            }

            ResultSet rs = ps.executeQuery();

            out.println("<h3>Employee Records</h3>"
                    + "<table border='1'><tr><th>ID</th><th>Name</th><th>Department</th><th>Salary</th></tr>");

            while (rs.next()) {
                out.println("<tr><td>" + rs.getInt(1) + "</td>"
                        + "<td>" + rs.getString(2) + "</td>"
                        + "<td>" + rs.getString(3) + "</td>"
                        + "<td>" + rs.getDouble(4) + "</td></tr>");
            }
            out.println("</table><br><br>");

            showHomePage(out);
        } catch (Exception e) {
            out.println(e);
        }
    }

    private void saveAttendance(PrintWriter out, String sid, String status) {
        try {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO attendance(student_id, status) VALUES (?,?)");
            ps.setString(1, sid);
            ps.setString(2, status);
            ps.executeUpdate();
            out.println("<p>Attendance Saved Successfully!</p>");
        } catch (Exception e) {
            out.println(e);
        }
    }
}
