package com.goti.produto.controller;
import com.goti.produto.dto.NovaLiveDTO;
import com.goti.produto.model.LiveStream;
import com.goti.produto.security.JwtUtil;
import com.goti.produto.service.LiveStreamService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import java.net.URI;

@RestController
@RequestMapping("/lives")
public class LiveStreamController {
    private final LiveStreamService service;
    private final JwtUtil jwt;
    public LiveStreamController(LiveStreamService service, JwtUtil jwt) { this.service=service; this.jwt=jwt; }
    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody NovaLiveDTO dto, @CookieValue(name="jwt_token",required=false) String token) {
        var usuario = jwt.validar(token);
        if (dto.titulo()==null || dto.titulo().isBlank() || dto.titulo().length()>120 || dto.descricao()==null || dto.descricao().length()>1000 || dto.precoIngresso()==null || dto.precoIngresso().signum()<0 || dto.precoIngresso().compareTo(new BigDecimal("999999"))>0 || dto.precoIngresso().scale()>2 || dto.capacidadeMaxima()==null || dto.capacidadeMaxima()<1 || dto.capacidadeMaxima()>100000 || dto.categoria()==null || dto.categoria().isBlank() || dto.categoria().length()>60)
            return ResponseEntity.badRequest().body(Map.of("erro","Dados da live inválidos."));
        if (dto.capaUrl()!=null && !dto.capaUrl().isBlank()) {
            try { URI uri=URI.create(dto.capaUrl()); if (dto.capaUrl().length()>1000 || !"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost()==null) throw new IllegalArgumentException(); }
            catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("erro","A capa deve usar uma URL HTTPS válida.")); }
        }
        var live=new LiveStream(dto.titulo().trim(),dto.descricao().trim(),dto.precoIngresso(),dto.capacidadeMaxima());
        live.setCriadorId(usuario.getSubject()); live.setCriadorNome(String.valueOf(usuario.getClaim("nome")));
        live.setCategoria(dto.categoria()); live.setCapaUrl(dto.capaUrl());
        return ResponseEntity.status(201).body(service.salvar(live));
    }
    @GetMapping public List<LiveStream> listar() { return service.listarTodas(); }
    @GetMapping("/{id}") public ResponseEntity<LiveStream> buscarPorId(@PathVariable String id) { return service.buscarPorId(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build()); }
}
