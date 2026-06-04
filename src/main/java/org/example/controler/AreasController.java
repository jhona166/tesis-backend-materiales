package org.example.controler;

import jakarta.servlet.http.HttpServletRequest;
import org.example.dto.AreaEspecificaDto;
import org.example.dto.AreaEstudioDto;
import org.example.dto.CrearAreaEspecificaRequest;
import org.example.dto.CrearAreaRequest;
import org.example.security.AuthContext;
import org.example.security.AuthUser;
import org.example.service.IAreaService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/areas")
public class AreasController {

    private final IAreaService service;

    public AreasController(IAreaService service) {
        this.service = service;
    }

    private AuthUser auth(HttpServletRequest req) {
        return (AuthUser) req.getAttribute(AuthContext.REQ_ATTR_USER);
    }

    private ResponseEntity<String> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No autorizado");
    }

    private ResponseEntity<String> forbid() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("No permitido");
    }

    private boolean autenticado(AuthUser au) {
        return au != null;
    }

    private boolean puedeAdministrar(AuthUser au) {
        return au != null && au.esProfesorOAdmin();
    }

    @GetMapping
    public ResponseEntity<?> listar(HttpServletRequest req) {
        AuthUser au = auth(req);
        if (!autenticado(au)) return unauthorized();
        return ResponseEntity.ok(service.listarAreas());
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody CrearAreaRequest body, HttpServletRequest req) {
        AuthUser au = auth(req);
        if (!autenticado(au)) return unauthorized();
        if (!puedeAdministrar(au)) return forbid();

        try {
            AreaEstudioDto saved = service.crearArea(body != null ? body.getNombre() : null);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Área ya existe o no se pudo crear");
        }
    }

    @PutMapping("/{areaId}")
    public ResponseEntity<?> actualizar(@PathVariable Integer areaId,
                                        @RequestBody CrearAreaRequest body,
                                        HttpServletRequest req) {
        AuthUser au = auth(req);
        if (!autenticado(au)) return unauthorized();
        if (!puedeAdministrar(au)) return forbid();

        try {
            AreaEstudioDto updated = service.actualizarArea(areaId, body != null ? body.getNombre() : null);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Ya existe un área con ese nombre");
        }
    }

    @DeleteMapping("/{areaId}")
    public ResponseEntity<?> eliminar(@PathVariable Integer areaId, HttpServletRequest req) {
        AuthUser au = auth(req);
        if (!autenticado(au)) return unauthorized();
        if (!puedeAdministrar(au)) return forbid();

        try {
            service.eliminarArea(areaId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    "No se pudo eliminar el área. Revise relaciones en base de datos."
            );
        }
    }

    @GetMapping("/{areaId}/especificas")
    public ResponseEntity<?> listarEspecificas(@PathVariable Integer areaId, HttpServletRequest req) {
        AuthUser au = auth(req);
        if (!autenticado(au)) return unauthorized();

        try {
            List<AreaEspecificaDto> list = service.listarEspecificas(areaId);
            return ResponseEntity.ok(list);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/especifica")
    public ResponseEntity<?> crearEspecifica(@RequestBody CrearAreaEspecificaRequest body, HttpServletRequest req) {
        AuthUser au = auth(req);
        if (!autenticado(au)) return unauthorized();
        if (!puedeAdministrar(au)) return forbid();

        try {
            Integer areaId = body != null ? body.getAreaId() : null;
            String nombre = body != null ? body.getNombre() : null;
            AreaEspecificaDto saved = service.crearEspecifica(areaId, nombre);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Área específica ya existe o área inválida");
        }
    }

    @PutMapping("/especifica/{espId}")
    public ResponseEntity<?> actualizarEspecifica(@PathVariable Integer espId,
                                                  @RequestBody CrearAreaEspecificaRequest body,
                                                  HttpServletRequest req) {
        AuthUser au = auth(req);
        if (!autenticado(au)) return unauthorized();
        if (!puedeAdministrar(au)) return forbid();

        try {
            String nombre = body != null ? body.getNombre() : null;
            AreaEspecificaDto updated = service.actualizarEspecifica(espId, nombre);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Ya existe un área específica con ese nombre");
        }
    }

    @DeleteMapping("/especifica/{espId}")
    public ResponseEntity<?> eliminarEspecifica(@PathVariable Integer espId, HttpServletRequest req) {
        AuthUser au = auth(req);
        if (!autenticado(au)) return unauthorized();
        if (!puedeAdministrar(au)) return forbid();

        try {
            service.eliminarEspecifica(espId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    "No se pudo eliminar el área específica. Revise relaciones en base de datos."
            );
        }
    }
}
