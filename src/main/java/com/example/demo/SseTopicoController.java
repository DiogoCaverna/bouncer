package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/publico/sse-topicos")
@CrossOrigin(origins = "*")
public class SseTopicoController {

	@Autowired
	private SseTopicoService sseTopicoService;

	@Autowired
	private SseTopicoNotificacaoService notificacaoService;

	/**
	 * Registra/atualiza um evento em um tópico (topico, chave) e envia notificação.
	 */
	@PostMapping("/registrar")
	public SseTopicoDTO registrarEvento(@RequestParam String topico, @RequestParam String chave,
			@RequestBody String payload) {

		SseTopico sseTopico = sseTopicoService.registrarEvento(topico, chave, payload);

		if (sseTopico != null) {
			return new SseTopicoDTO(sseTopico.getTopico(), sseTopico.getChave(), sseTopico.getDataRegistro(),
					sseTopico.getPayload());
		} else {
			return null;
		}
	}

	/**
	 * Retorna o registro (caso exista) de um par específico (topico, chave).
	 */
	@GetMapping("/obter")
	public SseTopicoDTO obterRegistro(@RequestParam String topico, @RequestParam String chave) {
		Optional<SseTopico> opt = sseTopicoService.buscarTopico(topico, chave);
		return opt.map(t -> new SseTopicoDTO(t.getTopico(), t.getChave(), t.getDataRegistro(), t.getPayload()))
				.orElse(null);
	}

	/**
	 * Endpoint SSE para receber notificações de um determinado (topico, chave).
	 */
	@GetMapping(path = "/notificacoes", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public SseEmitter receberNotificacoes(@RequestParam String topico, @RequestParam String chave) {
		SseEmitter emitter = notificacaoService.adicionarEmitter(topico, chave);

		// enviar último evento, caso exista
		sseTopicoService.buscarTopico(topico, chave).ifPresent(sseTopico -> {
			try {
				emitter.send(notificacaoService.getSseEvent(new SseTopicoDTO(sseTopico.getTopico(),
						sseTopico.getChave(), sseTopico.getDataRegistro(), sseTopico.getPayload())));
			} catch (IOException e) {
				e.printStackTrace();
			}
		});

		return emitter;
	}
}