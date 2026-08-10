package gt.edu.uvg.compiscript.api;

import gt.edu.uvg.compiscript.api.dto.RespuestaAnalisis;
import gt.edu.uvg.compiscript.api.dto.SolicitudAnalisis;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class AnalisisController {

    private final AnalisisService analisisService;

    public AnalisisController(AnalisisService analisisService) {
        this.analisisService = analisisService;
    }

    @GetMapping("/health")
    public String health() {
        return "Compiscript Analyzer funcionando";
    }

    @PostMapping("/analizar")
    public RespuestaAnalisis analizar(
            @RequestBody SolicitudAnalisis solicitud
    ) {
        return analisisService.analizar(solicitud.codigo());
    }
}