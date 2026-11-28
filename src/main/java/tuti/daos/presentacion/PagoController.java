package tuti.daos.presentacion;

import java.net.URI;
import java.util.List;

import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.validation.Valid;
import tuti.daos.servicios.PagoService;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/pagos")
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    // POST /pagos -> registra un pago (201 + Location + links)
    @PostMapping
    public ResponseEntity<PagoResponse> registrar(@Valid @RequestBody PagoRequest req) {
        PagoResponse creado = pagoService.registrar(req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.getId())
                .toUri();
        return ResponseEntity.created(location).body(conLinks(creado));
    }

    // GET /pagos/{id}
    @GetMapping("/{id}")
    public PagoResponse obtener(@PathVariable Long id) {
        return conLinks(pagoService.obtener(id));
    }

    // GET /pagos?facturaId=
    @GetMapping
    public List<PagoResponse> listar(@RequestParam(required = false) Long facturaId) {
        return pagoService.listar(facturaId).stream().map(this::conLinks).toList();
    }

    // Agrega los enlaces HATEOAS: self (el propio pago) y factura (la factura que pagó)
    private PagoResponse conLinks(PagoResponse r) {
        r.add(linkTo(methodOn(PagoController.class).obtener(r.getId())).withSelfRel());
        String urlFactura = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/facturas/{id}")
                .buildAndExpand(r.getFacturaId())
                .toUriString();
        r.add(Link.of(urlFactura, "factura"));
        return r;
    }
}
