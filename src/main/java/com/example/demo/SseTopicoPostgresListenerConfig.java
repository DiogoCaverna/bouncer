package com.example.demo;

import org.postgresql.PGConnection;
import org.postgresql.PGNotification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import com.zaxxer.hikari.util.DriverDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.Executors;

@Configuration
public class SseTopicoPostgresListenerConfig {

	private static final String PREFIXO_CANAL = "sse_topico_";

	@Autowired
	private SseTopicoNotificacaoService notificacaoService;

	// Inicia a classe Listener que roda em background
	@Bean(destroyMethod = "shutdown")
	public SseTopicoPostgresListener postgresListener(DataSourceProperties props) {
		DriverDataSource ds = new DriverDataSource(props.determineUrl(), props.determineDriverClassName(),
				new Properties(), props.determineUsername(), props.determinePassword());

		return new SseTopicoPostgresListener(ds, PREFIXO_CANAL, notificacaoService);
	}

	public static class SseTopicoPostgresListener {

		private final DataSource dataSource;
		private final JdbcTemplate jdbcTemplate;
		private final String prefixoCanal;
		private final SseTopicoNotificacaoService notificacaoService;

		private Connection connection;
		private boolean executando = false;

		public SseTopicoPostgresListener(DataSource dataSource, String prefixoCanal,
				SseTopicoNotificacaoService notificacaoService) {
			this.dataSource = dataSource;
			this.prefixoCanal = prefixoCanal;
			this.notificacaoService = notificacaoService;
			this.jdbcTemplate = new JdbcTemplate(dataSource);
			iniciar();
		}

		private void iniciar() {
			if (executando) {
				return;
			}
			executando = true;

			Executors.newSingleThreadExecutor().submit(() -> {

				jdbcTemplate.execute((Connection c) -> {

					Arrays.stream(SseTopicoEnum.values()).forEach(topico -> {
						String canal = prefixoCanal + topico.name();
						try {
							c.createStatement().execute("LISTEN " + canal);
							System.out.println("Ouvindo canal: " + canal);
						} catch (SQLException e) {
							e.printStackTrace();
						}
					});

					PGConnection pgconn = c.unwrap(PGConnection.class);

					while (!Thread.currentThread().isInterrupted()) {
						PGNotification[] nts = pgconn.getNotifications();
						if (nts == null || nts.length == 0) {
							continue;
						}

						for (PGNotification notification : nts) {
							String payload = notification.getParameter();
							String canalNotification = notification.getName();

							System.out.println("Recebido no canal " + canalNotification + ": " + payload);
							// Entrega ao serviço para processar e distribuir
							notificacaoService.processarNotificacao(payload);
						}
					}

					return 0;
				});
			});
		}

		public void shutdown() {
			executando = false;
			if (connection != null) {
				try {
					connection.close();
				} catch (SQLException e) {
					System.err.println("Erro ao fechar conexão: " + e.getMessage());
				}
			}
		}
	}
}