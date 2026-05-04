package com.resumeforge.config;

import io.netty.channel.ChannelOption;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

@Configuration
@RequiredArgsConstructor
public class WebClientConfig {

  private final AppProperties appProperties;

  @Bean
  public WebClient llmWebClient(WebClient.Builder builder) {
    int seconds = appProperties.getLlm().getTimeoutSeconds();
    HttpClient httpClient =
        HttpClient.create()
            .responseTimeout(Duration.ofSeconds(seconds))
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, seconds * 1000);

    return builder.clientConnector(new ReactorClientHttpConnector(httpClient)).build();
  }
}
