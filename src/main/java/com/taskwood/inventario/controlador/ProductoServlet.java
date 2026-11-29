package com.taskwood.inventario.controlador;

import com.taskwood.inventario.dao.ProductoDAO;
import com.taskwood.inventario.modelo.Producto;
import com.taskwood.inventario.util.ValidadorProducto;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Controlador del modulo de inventario (CU03).
 *
 * GET  /productos                       -> lista (con ?buscar=texto opcional)
 * GET  /productos?accion=nuevo          -> formulario de registro
 * GET  /productos?accion=editar&id=N    -> formulario de edicion
 * GET  /productos?accion=confirmar&id=N -> pantalla de confirmacion de eliminacion
 * POST /productos  accion=registrar     -> inserta
 * POST /productos  accion=actualizar    -> modifica
 * POST /productos  accion=eliminar      -> borra (los cambios de datos nunca van por GET)
 */
@WebServlet(name = "ProductoServlet", urlPatterns = "/productos")
public class ProductoServlet extends HttpServlet {
    private static final String VISTAS = "/WEB-INF/vistas/";
    private final ProductoDAO dao = new ProductoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String accion = req.getParameter("accion");
        try {
            if ("nuevo".equals(accion)) {
                req.setAttribute("producto", new Producto());
                ir(req, resp, "registrar.jsp");
            } else if ("editar".equals(accion) || "confirmar".equals(accion)) {
                Producto p = buscar(req);
                if (p == null) {
                    flash(req, "El producto solicitado no existe.");
                    resp.sendRedirect(req.getContextPath() + "/productos");
                    return;
                }
                req.setAttribute("producto", p);
                ir(req, resp, "editar".equals(accion) ? "editar.jsp" : "eliminar.jsp");
            } else {
                listar(req, resp);
            }
        } catch (SQLException e) {
            errorBD(req, resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String accion = req.getParameter("accion");
        try {
            if ("registrar".equals(accion)) {
                guardar(req, resp, false);
            } else if ("actualizar".equals(accion)) {
                guardar(req, resp, true);
            } else if ("eliminar".equals(accion)) {
                int id = ValidadorProducto.id(req.getParameter("id"));
                boolean ok = id > 0 && dao.eliminar(id);
                flash(req, ok ? "Producto eliminado correctamente." : "No se pudo eliminar: el producto no existe.");
                resp.sendRedirect(req.getContextPath() + "/productos");
            } else {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Accion no valida");
            }
        } catch (SQLException e) {
            errorBD(req, resp, e);
        }
    }

    private void listar(HttpServletRequest req, HttpServletResponse resp) throws SQLException, ServletException, IOException {
        String buscar = req.getParameter("buscar");
        req.setAttribute("productos", dao.listar(buscar));
        req.setAttribute("buscar", buscar == null ? "" : buscar);
        HttpSession sesion = req.getSession(false);
        if (sesion != null && sesion.getAttribute("mensaje") != null) {
            req.setAttribute("mensaje", sesion.getAttribute("mensaje"));
            sesion.removeAttribute("mensaje");
        }
        ir(req, resp, "productos.jsp");
    }

    private void guardar(HttpServletRequest req, HttpServletResponse resp, boolean esActualizacion)
            throws SQLException, ServletException, IOException {
        ValidadorProducto v = new ValidadorProducto(req.getParameter("nombre"), req.getParameter("categoria"),
                req.getParameter("stock"), req.getParameter("minimo"));
        Producto p = v.getProducto();
        if (esActualizacion) {
            int id = ValidadorProducto.id(req.getParameter("id"));
            if (id < 0) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Id no valido");
                return;
            }
            p.setId(id);
        }
        if (!v.esValido()) {   // vuelve al formulario con los errores y lo que el usuario escribio
            req.setAttribute("errores", v.getErrores());
            req.setAttribute("producto", p);
            req.setAttribute("stockTexto", req.getParameter("stock"));
            req.setAttribute("minimoTexto", req.getParameter("minimo"));
            ir(req, resp, esActualizacion ? "editar.jsp" : "registrar.jsp");
            return;
        }
        if (esActualizacion) {
            flash(req, dao.actualizar(p) ? "Producto actualizado correctamente." : "El producto ya no existe.");
        } else {
            dao.insertar(p);
            flash(req, "Producto registrado correctamente.");
        }
        resp.sendRedirect(req.getContextPath() + "/productos");   // patron Post-Redirect-Get
    }

    private Producto buscar(HttpServletRequest req) throws SQLException {
        int id = ValidadorProducto.id(req.getParameter("id"));
        return id < 0 ? null : dao.obtener(id);
    }

    private void flash(HttpServletRequest req, String mensaje) {
        req.getSession().setAttribute("mensaje", mensaje);
    }

    private void ir(HttpServletRequest req, HttpServletResponse resp, String vista) throws ServletException, IOException {
        req.getRequestDispatcher(VISTAS + vista).forward(req, resp);
    }

    private void errorBD(HttpServletRequest req, HttpServletResponse resp, SQLException e) throws ServletException, IOException {
        log("Error de base de datos", e);
        req.setAttribute("mensajeError", "No fue posible completar la operacion con la base de datos.");
        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        ir(req, resp, "error.jsp");
    }
}
