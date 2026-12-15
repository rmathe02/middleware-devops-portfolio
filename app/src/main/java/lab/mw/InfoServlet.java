package lab.mw;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.InetAddress;
import java.time.Instant;

/** Devuelve que servidor de aplicaciones atendio la peticion. */
@WebServlet(urlPatterns = {"/", "/info"})
public class InfoServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String host;
        try { host = InetAddress.getLocalHost().getHostName(); } catch (Exception e) { host = "desconocido"; }
        String json = "{"
            + "\"app\":\"mw-demo\","
            + "\"version\":\"" + esc(System.getenv().getOrDefault("APP_VERSION", "1.0.0")) + "\","
            + "\"server\":\"" + esc(getServletContext().getServerInfo()) + "\","
            + "\"java\":\"" + esc(System.getProperty("java.version")) + "\","
            + "\"host\":\"" + esc(host) + "\","
            + "\"time\":\"" + Instant.now() + "\""
            + "}";
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(json);
    }

    static String esc(String s) { return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\""); }
}
