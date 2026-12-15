package lab.mw;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.naming.InitialContext;
import javax.sql.DataSource;

/**
 * Prueba el DataSource del servidor. Busca el mismo recurso con el nombre JNDI
 * que usa cada servidor: Tomcat, WildFly/JBoss EAP y WebLogic.
 */
@WebServlet("/db")
public class DbServlet extends HttpServlet {
    private static final String[] JNDI = {
        "java:comp/env/jdbc/LabDS",      // Tomcat
        "java:jboss/datasources/LabDS",  // WildFly / JBoss EAP
        "jdbc/LabDS"                     // WebLogic
    };

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        DataSource ds = null;
        String used = null;
        for (String name : JNDI) {
            try {
                ds = (DataSource) new InitialContext().lookup(name);
                used = name;
                break;
            } catch (Exception ignored) { }
        }
        if (ds == null) {
            resp.setStatus(503);
            resp.getWriter().write("{\"db\":\"DOWN\",\"error\":\"DataSource LabDS no encontrado\"}");
            return;
        }
        try (Connection c = ds.getConnection(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("select version()")) {
            rs.next();
            resp.getWriter().write("{\"db\":\"UP\",\"jndi\":\"" + InfoServlet.esc(used)
                + "\",\"version\":\"" + InfoServlet.esc(rs.getString(1)) + "\"}");
        } catch (Exception e) {
            resp.setStatus(503);
            resp.getWriter().write("{\"db\":\"DOWN\",\"jndi\":\"" + InfoServlet.esc(used)
                + "\",\"error\":\"" + InfoServlet.esc(e.getMessage()) + "\"}");
        }
    }
}
